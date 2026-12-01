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

import de.jeter.chatex.plugins.PluginManager;
import de.jeter.chatex.text.Fmt;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Utils {

    private static final Pattern TRAILING_MODIFIERS = Pattern.compile("(&[lmnok])+$", Pattern.CASE_INSENSITIVE);

    public static List<Player> getLocalRecipients(Player sender) {
        int range = Config.RANGE.getInt();
        World world = sender.getWorld();
        List<Player> recipients = new ArrayList<>();

        if (range <= 0) {
            recipients.addAll(world.getPlayers());
            return recipients;
        }

        double squared = (double) range * range;
        Location origin = sender.getLocation();
        for (Player other : world.getPlayers()) {
            if (other == sender) {
                recipients.add(other);
                continue;
            }
            Location loc = other.getLocation();
            if (loc.getWorld() == origin.getWorld() && origin.distanceSquared(loc) <= squared) {
                recipients.add(other);
            }
        }
        return recipients;
    }

    public static String replacePlayerPlaceholders(Player player, String format) {
        if (player == null || format == null) return format;

        String result = format
                .replace("%displayname%", player.getDisplayName())
                .replace("%prefix%", PluginManager.getInstance().getPrefix(player))
                .replace("%suffix%", PluginManager.getInstance().getSuffix(player))
                .replace("%player%", player.getName())
                .replace("%world%", player.getWorld().getName());

        String[] groups = PluginManager.getInstance().getGroupNames(player);
        result = result.replace("%group%", groups.length > 0 ? groups[0] : "none");

        if (HookManager.checkPlaceholderAPI()) {
            result = PlaceholderAPI.setPlaceholders(player, result);
        }
        return result;
    }

    public static String tablistName(Player player) {
        return Fmt.legacy(replacePlayerPlaceholders(player, Config.TABLIST_FORMAT.getString()));
    }

    public static Component tablistNameComponent(Player player) {
        return Fmt.component(replacePlayerPlaceholders(player, Config.TABLIST_FORMAT.getString()));
    }

    public static boolean checkForBypassString(String message) {
        String lower = message.toLowerCase(Locale.ROOT);
        for (String bypass : Config.ADS_BYPASS.getStringList()) {
            if (lower.contains(bypass.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    public static void notifyOps(String message) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.hasPermission("chatex.notifyad")) {
                Fmt.send(player, message);
            }
        }
    }

    public static String[] splitColorAndModifiers(String part) {
        if (part == null || part.isEmpty()) return new String[]{part, ""};
        Matcher m = TRAILING_MODIFIERS.matcher(part);
        if (m.find()) {
            String mods = m.group();
            return new String[]{part.substring(0, part.length() - mods.length()), mods};
        }
        return new String[]{part, ""};
    }

    private static final String[] LEGACY_HEX = {
            "#000000", "#0000AA", "#00AA00", "#00AAAA", "#AA0000", "#AA00AA", "#FFAA00", "#AAAAAA",
            "#555555", "#5555FF", "#55FF55", "#55FFFF", "#FF5555", "#FF55FF", "#FFFF55", "#FFFFFF"
    };

    public static String legacyToHex(String token) {
        if (token == null || token.length() < 2 || token.charAt(0) != '&') return null;
        int idx = Character.digit(token.charAt(1), 16);
        return idx >= 0 ? LEGACY_HEX[idx] : null;
    }
    
    public static void sendConsole(Component component) {
        if (component == null) return;
        try {
            Class<?> ansiClass = Class.forName("net.kyori.adventure.text.serializer.ansi.ANSIComponentSerializer");
            Object ansiSerializer = ansiClass.getMethod("ansi").invoke(null);
            String ansiText = (String) ansiClass.getMethod("serialize", Component.class).invoke(ansiSerializer, component);
            Bukkit.getConsoleSender().sendMessage(ansiText);
        } catch (Exception e) {
            Bukkit.getConsoleSender().sendMessage(Fmt.toLegacySafe(component));
        }
    }
}