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
package de.jeter.chatex.text;

import de.jeter.chatex.utils.ServerVersion;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.CommandSender;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Fmt {

    private static final char SECTION = '\u00A7';
    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    public static final String RESET_DECO = "<!b><!i><!u><!st><!obf>";

    public static final String[] LEGACY_NAMES = {
            "black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple", "gold", "gray",
            "dark_gray", "blue", "green", "aqua", "red", "light_purple", "yellow", "white"
    };

    private static final Pattern BUNGEE_HEX = Pattern.compile(
            "[&\u00A7][xX](?:[&\u00A7]?[0-9a-fA-F]){6}");
    private static final Pattern BUNGEE_HASH = Pattern.compile(
            "[&\u00A7][xX]#([0-9a-fA-F]{6})");
    private static final Pattern AMP_HEX = Pattern.compile("[&\u00A7]#([0-9a-fA-F]{6})");
    private static final Pattern BARE_HEX = Pattern.compile("#([0-9a-fA-F]{6})");
    private static final Pattern CODE = Pattern.compile("[&\u00A7]([0-9a-fA-FklmnorKLMNOR])");

    private static final Pattern SHADOW_TAG = Pattern.compile("(?i)</?shadow(?::[^>]*)?>");
    private static final Pattern LANG_OR_TAG = Pattern.compile("(?i)</?(?:lang_or|tr_or|translate_or)(?::[^>]*)?>");

    private Fmt() {
    }

    public static String stripUnsupportedTags(String s) {
        if (s == null || s.isEmpty()) return s;
        if (!ServerVersion.supportsShadow()) {
            s = SHADOW_TAG.matcher(s).replaceAll("");
        }
        return s;
    }

    public static String codeToMM(char code) {
        char c = Character.toLowerCase(code);
        int idx = Character.digit(c, 16);
        if (idx >= 0) {
            return RESET_DECO + "<" + LEGACY_NAMES[idx] + ">";
        }
        return switch (c) {
            case 'k' -> "<obfuscated>";
            case 'l' -> "<bold>";
            case 'm' -> "<strikethrough>";
            case 'n' -> "<underlined>";
            case 'o' -> "<italic>";
            case 'r' -> "<reset>";
            default -> "";
        };
    }

    public static String hexToMM(String hex6) {
        return RESET_DECO + "<#" + hex6.toUpperCase() + ">";
    }

    public static String bungeeHexDigits(String match) {
        StringBuilder sb = new StringBuilder(6);
        for (int i = 2; i < match.length() && sb.length() < 6; i++) {
            char c = match.charAt(i);
            if (c == '&' || c == SECTION) continue;
            if ((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F')) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String toMM(String s) {
        if (s == null || s.isEmpty()) return s == null ? "" : s;
        s = stripUnsupportedTags(s);
        return convertRegion(s, 0, s.length());
    }
    private static String convertRegion(String s, int from, int to) {
        StringBuilder out = new StringBuilder(to - from + 16);
        Matcher bungee = BUNGEE_HEX.matcher(s);
        Matcher bungeeHash = BUNGEE_HASH.matcher(s);
        Matcher ampHex = AMP_HEX.matcher(s);
        Matcher bare = BARE_HEX.matcher(s);
        Matcher code = CODE.matcher(s);

        int i = from;
        while (i < to) {
            char c = s.charAt(i);

            if (c == '\\') {
                if (i + 1 < to) {
                    char next = s.charAt(i + 1);
                    if (next == '<' || next == '\\' || next == '&' || next == SECTION || next == '#') {
                        out.append(c).append(next);
                        i += 2;
                        continue;
                    }
                }
                out.append("\\\\");
                i++;
                continue;
            }

            if (c == '<') {
                int end = findTagEnd(s, i, to);
                if (end > i) {
                    int colon = indexOfUnquoted(s, ':', i + 1, end - 1);
                    if (colon > i) {
                        String tagName = s.substring(i + 1, colon).trim().toLowerCase();
                        if (tagName.startsWith("/")) tagName = tagName.substring(1);
                        out.append(s, i, colon + 1);

                        if (isStructuralColorTag(tagName)) {
                            out.append(s, colon + 1, end - 1);
                        } else {
                            out.append(convertRegion(s, colon + 1, end - 1));
                        }
                        out.append('>');
                    } else {
                        out.append(s, i, end);
                    }
                    i = end;
                    continue;
                }
            }

            if (c == '&' || c == SECTION) {
                if (bungeeHash.region(i, to).lookingAt()) {
                    out.append(hexToMM(bungeeHash.group(1)));
                    i = bungeeHash.end();
                    continue;
                }
                if (bungee.region(i, to).lookingAt()) {
                    out.append(hexToMM(bungeeHexDigits(bungee.group())));
                    i = bungee.end();
                    continue;
                }
                if (ampHex.region(i, to).lookingAt()) {
                    out.append(hexToMM(ampHex.group(1)));
                    i = ampHex.end();
                    continue;
                }
                if (code.region(i, to).lookingAt()) {
                    out.append(codeToMM(code.group(1).charAt(0)));
                    i = code.end();
                    continue;
                }
            } else if (c == '#') {
                if (bare.region(i, to).lookingAt()) {
                    out.append(hexToMM(bare.group(1)));
                    i = bare.end();
                    continue;
                }
            }

            out.append(c);
            i++;
        }
        return out.toString();
    }

    private static int indexOfUnquoted(String s, char target, int from, int to) {
        char quote = 0;
        for (int i = from; i < to; i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < to) {
                i++;
                continue;
            }
            if (quote == 0 && (c == '\'' || c == '"')) {
                quote = c;
            } else if (quote != 0 && c == quote) {
                quote = 0;
            } else if (c == target && quote == 0) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isStructuralColorTag(String name) {
        return name.equals("color") || name.equals("colour") || name.equals("c")
                || name.equals("gradient") || name.equals("transition")
                || name.equals("shadow") || name.equals("rainbow");
    }

    private static int findTagEnd(String s, int start, int limit) {
        int n = Math.min(s.length(), limit);
        if (start + 1 >= n || s.charAt(start) != '<') return -1;
        int i = start + 1;
        if (i < n && s.charAt(i) == '/') i++;
        if (i < n && s.charAt(i) == '!') i++;
        if (i >= n || !isTagNameStart(s.charAt(i))) return -1;
        char quote = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < n) {
                i += 2;
                continue;
            }
            if (quote == 0 && (c == '\'' || c == '"')) {
                quote = c;
            } else if (quote != 0 && c == quote) {
                quote = 0;
            } else if (c == '>' && quote == 0) {
                return i + 1;
            } else if ((c == '<' || c == '\n' || c == '\r') && quote == 0) {
                return -1;
            }
            i++;
        }
        return -1;
    }
    private static boolean isTagNameStart(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                || (c >= '0' && c <= '9') || c == '_' || c == '-' || c == '#' || c == '!';
    }

    public static String escape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' || c == '<' || c == '&' || c == SECTION || c == '#') sb.append('\\');
            sb.append(c);
        }
        return sb.toString();
    }

    public static Component component(String trusted) {
        if (trusted == null || trusted.isEmpty()) return Component.empty();
        try {
            return MM.deserialize(toMM(trusted));
        } catch (Exception e) {
            return Component.text(trusted);
        }
    }

    public static Component componentRaw(String mm) {
        if (mm == null || mm.isEmpty()) return Component.empty();
        mm = stripUnsupportedTags(mm);
        try {
            return MM.deserialize(mm);
        } catch (Exception e) {
            return Component.text(mm);
        }
    }

    public static Component componentRaw(String mm, TagResolver... resolvers) {
        if (mm == null || mm.isEmpty()) return Component.empty();
        mm = stripUnsupportedTags(mm);
        try {
            return MM.deserialize(mm, resolvers);
        } catch (Exception e) {
            return Component.text(mm);
        }
    }

    public static String legacy(String trusted) {
        return LEGACY.serialize(component(trusted));
    }

    public static String plain(String trusted) {
        return PLAIN.serialize(component(trusted));
    }

    public static void send(CommandSender to, Component component) {
        if (to == null || component == null) return;
        to.sendMessage(component);
    }

    public static void send(CommandSender to, String trusted) {
        send(to, component(trusted));
    }

    public static String toLegacySafe(Component component) {
        if (component == null) return "";
        String legacy = LEGACY.serialize(component);

        Pattern hexPattern = Pattern.compile("(?i)[§&]x([§&][0-9a-f]){6}");
        Matcher matcher = hexPattern.matcher(legacy);
        StringBuilder sb = new StringBuilder();

        while (matcher.find()) {
            String hex = matcher.group().replaceAll("(?i)[§&]", "").replace("x", "");
            String nearest = getNearestLegacyColor(hex);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(nearest));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static String getNearestLegacyColor(String hex) {
        if (hex.length() < 6) return "§f";
        try {
            int r = Integer.parseInt(hex.substring(0, 2), 16);
            int g = Integer.parseInt(hex.substring(2, 4), 16);
            int b = Integer.parseInt(hex.substring(4, 6), 16);

            int[][] palette = {
                {0,0,0, 0}, {0,0,170, 1}, {0,170,0, 2}, {0,170,170, 3},
                {170,0,0, 4}, {170,0,170, 5}, {255,170,0, 6}, {170,170,170, 7},
                {85,85,85, 8}, {85,85,255, 9}, {85,255,85, 10}, {85,255,255, 11},
                {255,85,85, 12}, {255,85,255, 13}, {255,255,85, 14}, {255,255,255, 15}
            };

            int bestDist = Integer.MAX_VALUE;
            int bestCode = 15;

            for (int[] p : palette) {
                int dist = (r - p[0])*(r - p[0]) + (g - p[1])*(g - p[1]) + (b - p[2])*(b - p[2]);
                if (dist < bestDist) {
                    bestDist = dist;
                    bestCode = p[3];
                }
            }
            return "§" + Integer.toHexString(bestCode);
        } catch (Exception e) {
            return "§f";
        }
    }
}
