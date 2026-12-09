/*
 * This file is part of ChatEx
 * Copyright (C) 2022 ChatEx Team
 * Copyright (C) 2026 MrSpectrumYT
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA.
 */
package de.jeter.chatex.utils;

import de.jeter.chatex.ChatEx;
import de.jeter.chatex.text.Fmt;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ColorManager {

    private static final Map<UUID, String> COLORS = new ConcurrentHashMap<>();
    private static final Map<String, String> LEGACY_BY_NAME = new ConcurrentHashMap<>();
    private static final Map<UUID, AutoCacheEntry> AUTO_CACHE = new ConcurrentHashMap<>();
    private static final String[] EMPTY_WRAP = new String[0];

    private static final File FILE = new File(ChatEx.getInstance().getDataFolder(), "userdata.yml");
    private static final Object IO_LOCK = new Object();
    private static final Pattern TOKEN = Pattern.compile("&?#([0-9a-fA-F]{6})|&([0-9a-fA-F])|&([klmnoKLMNO])");
    private static final Pattern MM_HEX = Pattern.compile("<(?:#|color:#|colour:#|c:#)([0-9a-fA-F]{6})>", Pattern.CASE_INSENSITIVE);
    private static final Pattern MM_GRADIENT = Pattern.compile("<(?:gradient|transition):([^>]+)>", Pattern.CASE_INSENSITIVE);
    private static final Pattern MM_NAMED_COLOR = Pattern.compile("<(?:color:|colour:|c:)?([a-z_]+)>", Pattern.CASE_INSENSITIVE);
    private static final Pattern MM_MOD = Pattern.compile("<(bold|b|italic|i|em|underlined|u|strikethrough|st|obfuscated|obf)>", Pattern.CASE_INSENSITIVE);
    private static final Pattern UUID_PATTERN = Pattern.compile(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");

    private static volatile boolean loadOk = true;
    private static volatile String loadError = "";
    private static volatile boolean dirty;

    private record AutoCacheEntry(String sourceValue, String direction, String[] wrap) {
    }

    private ColorManager() {
    }

    public static boolean isLoadOk() {
        return loadOk;
    }

    public static String getLoadError() {
        return loadError;
    }

    public static String getFileName() {
        return FILE.getName();
    }

    public static void clearAutoCache(Player player) {
        if (player != null) {
            AUTO_CACHE.remove(player.getUniqueId());
        }
    }

    public static void clearAllAutoCache() {
        AUTO_CACHE.clear();
    }

    public static boolean load() {
        synchronized (IO_LOCK) {
            ChatEx.getInstance().getDataFolder().mkdirs();
            if (!FILE.exists()) {
                try {
                    FILE.createNewFile();
                } catch (IOException e) {
                    loadOk = false;
                    loadError = Integrity.shortError(e);
                    return false;
                }
            }

            YamlConfiguration config = new YamlConfiguration();
            try {
                config.loadFromString(new String(Files.readAllBytes(FILE.toPath()), StandardCharsets.UTF_8));
            } catch (IOException | InvalidConfigurationException | RuntimeException e) {
                loadOk = false;
                loadError = Integrity.shortError(e);
                return false;
            }

            COLORS.clear();
            LEGACY_BY_NAME.clear();
            AUTO_CACHE.clear();
            dirty = false;

            List<String> namesToResolve = new ArrayList<>();
            Map<String, String> initialLegacy = new HashMap<>();

            for (String key : config.getKeys(false)) {
                String color = config.getString(key + ".color");
                if (color == null || color.isEmpty()) continue;

                if (UUID_PATTERN.matcher(key).matches()) {
                    try {
                        COLORS.put(UUID.fromString(key), color);
                    } catch (IllegalArgumentException ignored) {
                        LEGACY_BY_NAME.put(key.toLowerCase(Locale.ROOT), color);
                    }
                } else {
                    LEGACY_BY_NAME.put(key.toLowerCase(Locale.ROOT), color);
                    namesToResolve.add(key);
                    initialLegacy.put(key, color);
                }
            }

            loadOk = true;
            loadError = "";

            if (!namesToResolve.isEmpty()) {
                ChatEx.getInstance().getLogger().info("ColorManager: " + namesToResolve.size() 
                        + " legacy nickname entries queued for background migration.");
                
                ChatEx.getInstance().getTaskManager().runTaskAsynchronously(() -> {
                    boolean migratedAny = false;
                    for (String name : namesToResolve) {
                        OfflinePlayer off = Bukkit.getOfflinePlayer(name);
                        if (off.hasPlayedBefore() || off.isOnline()) {
                            UUID id = off.getUniqueId();
                            String color = initialLegacy.get(name);
                            COLORS.put(id, color);
                            LEGACY_BY_NAME.remove(name.toLowerCase(Locale.ROOT));
                            migratedAny = true;
                        }
                    }
                    if (migratedAny) {
                        synchronized (IO_LOCK) {
                            saveUnlocked();
                            ChatEx.getInstance().getLogger().info("ColorManager: background migration to UUID complete.");
                        }
                    }
                });
            } else if (dirty) {
                saveUnlocked();
            }
            
            return true;
        }
    }
    public static void save() {
        synchronized (IO_LOCK) {
            saveUnlocked();
        }
    }

    private static void saveUnlocked() {
        if (!loadOk) {
            Map<String, String> values = new HashMap<>();
            values.put("%file%", FILE.getName());
            Locales.INTEGRITY_DATABASE_SAVE_FAILED.send(
                    ChatEx.getInstance().getServer().getConsoleSender(), values);
            return;
        }
        YamlConfiguration config = new YamlConfiguration();
        for (Map.Entry<UUID, String> entry : COLORS.entrySet()) {
            String path = entry.getKey().toString();
            config.set(path + ".color", entry.getValue());
        }
        for (Map.Entry<String, String> entry : LEGACY_BY_NAME.entrySet()) {
            config.set(entry.getKey() + ".color", entry.getValue());
        }
        try {
            config.save(FILE);
            dirty = false;
        } catch (IOException e) {
            ChatEx.getInstance().getLogger().warning("Could not save userdata.yml: " + e.getMessage());
        }
    }

    private static void tryMigrate(Player player) {
        if (player == null) return;
        if (COLORS.containsKey(player.getUniqueId())) return;
        String legacy = LEGACY_BY_NAME.remove(player.getName().toLowerCase(Locale.ROOT));
        if (legacy == null) return;
        COLORS.put(player.getUniqueId(), legacy);
        dirty = true;
        save();
    }

    public static String getRawColor(Player player) {
        if (player == null) return "";
        tryMigrate(player);
        return COLORS.getOrDefault(player.getUniqueId(), "");
    }

    public static void setPersonalColor(Player player, String rawColor) {
        if (player == null) return;
        LEGACY_BY_NAME.remove(player.getName().toLowerCase(Locale.ROOT));
        COLORS.put(player.getUniqueId(), rawColor);
        save();
    }

    public static void removePersonalColor(Player player) {
        if (player == null) return;
        LEGACY_BY_NAME.remove(player.getName().toLowerCase(Locale.ROOT));
        COLORS.remove(player.getUniqueId());
        AUTO_CACHE.remove(player.getUniqueId());
        save();
    }

    public static String[] wrap(Player player) {
        if (player == null) return null;

        String raw = getRawColor(player);
        if (!raw.isEmpty()) {
            return buildManualWrap(raw);
        }

        if (!player.hasPermission("chatex.color.auto")) {
            AUTO_CACHE.remove(player.getUniqueId());
            return null;
        }

        return getAutoWrap(player);
    }

    private static String[] getAutoWrap(Player player) {
        String source = Config.COLOR_AUTO_SOURCE.getString();
        if (source == null || source.isBlank() || !HookManager.checkPlaceholderAPI()) {
            return null;
        }

        String resolved = PlaceholderAPI.setPlaceholders(player, source);
        if (resolved == null || resolved.isBlank() || resolved.equals(source)) {
            return null;
        }

        String direction = Config.COLOR_AUTO_DIRECTION.getString();
        if (direction == null) direction = "right";
        direction = direction.trim().toLowerCase(Locale.ROOT);

        AutoCacheEntry cached = AUTO_CACHE.get(player.getUniqueId());
        if (cached != null && cached.sourceValue().equals(resolved) && cached.direction().equals(direction)) {
            return cached.wrap().length == 0 ? null : cached.wrap();
        }

        String[] built = parseAutoSource(resolved, "left".equals(direction));
        AUTO_CACHE.put(player.getUniqueId(), new AutoCacheEntry(resolved, direction, built == null ? EMPTY_WRAP : built));
        return built;
    }

    private static String[] parseAutoSource(String resolved, boolean reverseLeft) {
        String mm = Fmt.toMM(resolved);
        List<String> colors = new ArrayList<>();
        Set<String> mods = new LinkedHashSet<>();

        int i = 0;
        int n = mm.length();
        while (i < n) {
            if (mm.charAt(i) == '<') {
                int end = mm.indexOf('>', i + 1);
                if (end > i) {
                    String tag = mm.substring(i, end + 1);
                    String lower = tag.toLowerCase(Locale.ROOT);

                    if (!lower.startsWith("</") && !lower.startsWith("<!")) {
                        Matcher mGrad = MM_GRADIENT.matcher(tag);
                        if (mGrad.matches()) {
                            for (String stop : mGrad.group(1).split(":")) {
                                String hex = normalizeColorStop(stop.trim());
                                if (hex != null) addColorUniqueAdjacent(colors, hex);
                            }
                            i = end + 1;
                            continue;
                        }

                        Matcher mHex = MM_HEX.matcher(tag);
                        if (mHex.matches()) {
                            addColorUniqueAdjacent(colors, "#" + mHex.group(1).toUpperCase(Locale.ROOT));
                            i = end + 1;
                            continue;
                        }

                        Matcher mMod = MM_MOD.matcher(tag);
                        if (mMod.matches()) {
                            mods.add(normalizeModName(mMod.group(1).toLowerCase(Locale.ROOT)));
                            i = end + 1;
                            continue;
                        }

                        Matcher mNamed = MM_NAMED_COLOR.matcher(tag);
                        if (mNamed.matches()) {
                            String hex = namedToHex(mNamed.group(1).toLowerCase(Locale.ROOT));
                            if (hex != null) {
                                addColorUniqueAdjacent(colors, hex);
                            }
                            i = end + 1;
                            continue;
                        }
                    }
                    i = end + 1;
                    continue;
                }
            }
            i++;
        }

        if (colors.isEmpty() && mods.isEmpty()) return null;

        if (reverseLeft && colors.size() >= 2) {
            Collections.reverse(colors);
        }

        StringBuilder open = new StringBuilder();
        StringBuilder close = new StringBuilder();

        if (colors.size() >= 2) {
            open.append("<gradient:").append(String.join(":", colors)).append('>');
            close.insert(0, "</gradient>");
        } else if (colors.size() == 1) {
            open.append("<color:").append(colors.get(0)).append('>');
            close.insert(0, "</color>");
        }

        for (String mod : mods) {
            open.append('<').append(mod).append('>');
            close.insert(0, "</" + mod + ">");
        }

        return open.length() == 0 ? null : new String[]{open.toString(), close.toString()};
    }
    private static void addColorUniqueAdjacent(List<String> colors, String hex) {
        if (colors.isEmpty() || !colors.get(colors.size() - 1).equalsIgnoreCase(hex)) {
            colors.add(hex);
        }
    }

    private static String normalizeColorStop(String stop) {
        if (stop.startsWith("#") && stop.matches("^#[0-9a-fA-F]{6}$")) {
            return stop.toUpperCase(Locale.ROOT);
        }
        return namedToHex(stop.toLowerCase(Locale.ROOT));
    }

    private static String normalizeModName(String raw) {
        return switch (raw) {
            case "b", "bold" -> "bold";
            case "i", "em", "italic" -> "italic";
            case "u", "underlined" -> "underlined";
            case "st", "strikethrough" -> "strikethrough";
            default -> "obfuscated";
        };
    }

    private static String namedToHex(String name) {
        return switch (name) {
            case "black" -> "#000000";
            case "dark_blue" -> "#0000AA";
            case "dark_green" -> "#00AA00";
            case "dark_aqua" -> "#00AAAA";
            case "dark_red" -> "#AA0000";
            case "dark_purple" -> "#AA00AA";
            case "gold" -> "#FFAA00";
            case "gray", "grey" -> "#AAAAAA";
            case "dark_gray", "dark_grey" -> "#555555";
            case "blue" -> "#5555FF";
            case "green" -> "#55FF55";
            case "aqua" -> "#55FFFF";
            case "red" -> "#FF5555";
            case "light_purple" -> "#FF55FF";
            case "yellow" -> "#FFFF55";
            case "white" -> "#FFFFFF";
            default -> null;
        };
    }

    private static String[] buildManualWrap(String raw) {
        List<String> colors = new ArrayList<>();
        Set<Character> mods = new LinkedHashSet<>();
        for (String part : raw.split(",")) {
            Matcher m = TOKEN.matcher(part);
            boolean hasColor = false;
            while (m.find()) {
                if (m.group(1) != null) {
                    if (!hasColor) colors.add("#" + m.group(1).toUpperCase(Locale.ROOT));
                    hasColor = true;
                } else if (m.group(2) != null) {
                    if (!hasColor) {
                        String hex = Utils.legacyToHex("&" + m.group(2));
                        if (hex != null) colors.add(hex);
                    }
                    hasColor = true;
                } else {
                    mods.add(Character.toLowerCase(m.group(3).charAt(0)));
                }
            }
        }

        StringBuilder open = new StringBuilder();
        StringBuilder close = new StringBuilder();
        if (colors.size() >= 2) {
            open.append("<gradient:").append(String.join(":", colors)).append('>');
            close.insert(0, "</gradient>");
        } else if (colors.size() == 1) {
            open.append("<color:").append(colors.get(0)).append('>');
            close.insert(0, "</color>");
        }
        for (char c : mods) {
            String name = switch (c) {
                case 'l' -> "bold";
                case 'm' -> "strikethrough";
                case 'n' -> "underlined";
                case 'o' -> "italic";
                default -> "obfuscated";
            };
            open.append('<').append(name).append('>');
            close.insert(0, "</" + name + ">");
        }
        if (open.length() == 0) return null;
        return new String[]{open.toString(), close.toString()};
    }

    public static String applyPersonal(String messageMM, String[] personal) {
        if (personal == null || personal[0] == null || personal[0].isEmpty()) {
            return messageMM == null ? "" : messageMM;
        }
        String open = personal[0];
        String close = personal[1] == null ? "" : personal[1];
        String body = messageMM == null ? "" : messageMM;

        body = body.replace("<reset>", "<reset>" + open);

        StringBuilder sb = new StringBuilder(body.length() + open.length() * 4);
        int i = 0;
        int n = body.length();
        while (i < n) {
            if (body.charAt(i) == '<' && i + 2 < n && body.charAt(i + 1) == '/') {
                int end = body.indexOf('>', i + 2);
                if (end > i) {
                    String name = body.substring(i + 2, end).trim().toLowerCase(Locale.ROOT);
                    sb.append(body, i, end + 1);
                    if (isColorCloseTag(name)) {
                        sb.append(open);
                    }
                    i = end + 1;
                    continue;
                }
            }
            sb.append(body.charAt(i));
            i++;
        }
        return open + sb + close;
    }

    private static boolean isColorCloseTag(String name) {
        if (name.isEmpty()) return false;
        if (name.equals("gradient") || name.equals("rainbow") || name.equals("color")
                || name.equals("colour") || name.equals("c") || name.equals("reset")) {
            return true;
        }
        if (name.charAt(0) == '#') return true;
        return name.equals("black") || name.equals("dark_blue") || name.equals("dark_green")
                || name.equals("dark_aqua") || name.equals("dark_red") || name.equals("dark_purple")
                || name.equals("gold") || name.equals("gray") || name.equals("grey")
                || name.equals("dark_gray") || name.equals("dark_grey") || name.equals("blue")
                || name.equals("green") || name.equals("aqua") || name.equals("red")
                || name.equals("light_purple") || name.equals("yellow") || name.equals("white");
    }
}
