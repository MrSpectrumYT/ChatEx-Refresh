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

import de.jeter.chatex.utils.Locales;
import org.bukkit.entity.Player;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MessageGuard {

    public enum Check {
        L_COLOR("chatex.chat.colorlegacy", Locales.NO_COLOR_PERMISSION),
        L_MODIFIER("chatex.chat.colormodifier", Locales.NO_MODIFIER_PERMISSION),
        L_HEX("chatex.chat.colorhex", Locales.NO_HEX_PERMISSION),
        L_MAGIC("chatex.chat.colormagic", Locales.MAGIC_BLOCKED),
        M_COLOR("chatex.chat.minimessagelegacy", Locales.MM_NO_COLOR),
        M_MODIFIER("chatex.chat.minimessagemodifier", Locales.MM_NO_MODIFIER),
        M_HEX("chatex.chat.minimessagehex", Locales.MM_NO_HEX),
        M_MAGIC("chatex.chat.minimessagemagic", Locales.MM_NO_MAGIC),
        M_GRADIENT("chatex.chat.minimessagegradient", Locales.MM_NO_GRADIENT),
        M_RAINBOW("chatex.chat.minimessagerainbow", Locales.MM_NO_RAINBOW),
        M_TRANSITION("chatex.chat.minimessagetransition", Locales.MM_NO_TRANSITION),
        M_SHADOW("chatex.chat.minimessageshadow", Locales.MM_NO_SHADOW),
        M_URL("chatex.chat.minimessageurl", Locales.MM_NO_URL),
        M_SUGGEST("chatex.chat.minimessagesuggest", Locales.MM_NO_SUGGEST),
        M_COMMAND("chatex.chat.minimessagecommand", Locales.MM_NO_COMMAND),
        M_COPY("chatex.chat.minimessagecopy", Locales.MM_NO_COPY),
        M_HOVER("chatex.chat.minimessagehover", Locales.MM_NO_HOVER),
        M_INSERTION("chatex.chat.minimessageinsertion", Locales.MM_NO_INSERTION),
        M_KEYBIND("chatex.chat.minimessagekeybind", Locales.MM_NO_KEYBIND),
        M_FONT("chatex.chat.minimessagefont", Locales.MM_NO_FONT),
        M_LANG("chatex.chat.minimessagelang", Locales.MM_NO_LANG),
        M_NEWLINE("chatex.chat.minimessagenewline", Locales.MM_NO_NEWLINE),
        M_PRIDE("chatex.chat.minimessagepride", Locales.MM_NO_PRIDE),
        M_SPRITE("chatex.chat.minimessagesprite", Locales.MM_NO_SPRITE),
        M_HEAD("chatex.chat.minimessagehead", Locales.MM_NO_HEAD),
        M_NBT("chatex.chat.minimessagenbt", Locales.MM_NO_NBT),
        M_SELECTOR("chatex.chat.minimessageselector", Locales.MM_NO_SELECTOR),
        M_SCORE("chatex.chat.minimessagescore", Locales.MM_NO_SCORE),
        M_UNKNOWN("chatex.chat.minimessage", Locales.MM_NO_TAG);

        private final String permission;
        private final Locales message;

        Check(String permission, Locales message) {
            this.permission = permission;
            this.message = message;
        }

        public String permission() { return permission; }
        public Locales message() { return message; }
    }

    public static final class Result {
        private final String mm;
        private final Set<Check> denied;
        private final boolean usedStyle;

        Result(String mm, Set<Check> denied, boolean usedStyle) {
            this.mm = mm;
            this.denied = denied;
            this.usedStyle = usedStyle;
        }

        public String mm() { return mm; }
        public Set<Check> denied() { return denied; }
        public boolean usedStyle() { return usedStyle; }
    }

    private static final char SECTION = '\u00A7';
    private static final Pattern BUNGEE_HEX = Pattern.compile("[&\u00A7][xX](?:[&\u00A7][0-9a-fA-F]){6}");
    private static final Pattern AMP_HEX = Pattern.compile("[&\u00A7]#([0-9a-fA-F]{6})");
    private static final Pattern BARE_HEX = Pattern.compile("#([0-9a-fA-F]{6})");
    private static final Pattern CODE = Pattern.compile("[&\u00A7]([0-9a-fA-FklmnorKLMNOR])");

    private static final Set<String> COLOR_NAMES = Set.of(
            "black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple", "gold", "gray",
            "dark_gray", "blue", "green", "aqua", "red", "light_purple", "yellow", "white",
            "grey", "dark_grey"
    );

    private static final Set<String> MODIFIER_NAMES = Set.of(
            "bold", "b", "italic", "i", "em", "underlined", "u", "strikethrough", "st", "reset"
    );

    private MessageGuard() {
    }
    public static Result process(String input, Player player) {
        if (input == null) input = "";
        input = Fmt.stripUnsupportedTags(input);
        Set<Check> denied = EnumSet.noneOf(Check.class);
        boolean usedStyle = false;
        StringBuilder out = new StringBuilder(input.length() + 16);

        Matcher bungee = BUNGEE_HEX.matcher(input);
        Matcher ampHex = AMP_HEX.matcher(input);
        Matcher bare = BARE_HEX.matcher(input);
        Matcher code = CODE.matcher(input);

        int n = input.length();
        int i = 0;
        while (i < n) {
            char c = input.charAt(i);

            if (c == '\\') {
                if (i + 1 < n) {
                    char next = input.charAt(i + 1);
                    if (next == '<' || next == '\\' || next == '&' || next == SECTION || next == '#') {
                        out.append('\\').append(next);
                        i += 2;
                        continue;
                    }
                }
                out.append("\\\\");
                i++;
                continue;
            }

            if (c == '<') {
                TagInfo tag = parseTag(input, i);
                if (tag != null) {
                    Check check = tagToCheck(tag);
                    if (check != null) {
                        if (isStyle(check)) usedStyle = true;
                        if (!player.hasPermission(check.permission())) {
                            denied.add(check);
                        }
                    } else if (!tag.closing && !isKnownTag(tag.name)) {
                        if (!player.hasPermission(Check.M_UNKNOWN.permission())) {
                            denied.add(Check.M_UNKNOWN);
                        }
                    }

                    if (isStructuralColorTag(tag.name)) {
                        out.append(input, i, tag.end);
                    } else {
                        int colon = indexOfUnquoted(input, ':', i + 1, tag.end - 1);
                        if (colon > i) {
                            out.append(input, i, colon + 1);
                            Result nested = process(input.substring(colon + 1, tag.end - 1), player);
                            out.append(nested.mm());
                            denied.addAll(nested.denied());
                            if (nested.usedStyle()) usedStyle = true;
                            out.append('>');
                        } else {
                            out.append(input, i, tag.end);
                        }
                    }
                    i = tag.end;
                    continue;
                }
            }

            if (c == '&' || c == SECTION) {
                if (bungee.region(i, n).lookingAt()) {
                    usedStyle = true;
                    if (!player.hasPermission(Check.L_HEX.permission())) {
                        denied.add(Check.L_HEX);
                    } else {
                        out.append(Fmt.hexToMM(Fmt.bungeeHexDigits(bungee.group())));
                    }
                    i = bungee.end();
                    continue;
                }
                if (ampHex.region(i, n).lookingAt()) {
                    usedStyle = true;
                    if (!player.hasPermission(Check.L_HEX.permission())) {
                        denied.add(Check.L_HEX);
                    } else {
                        out.append(Fmt.hexToMM(ampHex.group(1)));
                    }
                    i = ampHex.end();
                    continue;
                }
                if (code.region(i, n).lookingAt()) {
                    char ch = Character.toLowerCase(code.group(1).charAt(0));
                    Check check;
                    if (ch == 'k') {
                        check = Check.L_MAGIC;
                        usedStyle = true;
                    } else if (ch >= '0' && ch <= '9' || ch >= 'a' && ch <= 'f') {
                        check = Check.L_COLOR;
                        usedStyle = true;
                    } else {
                        check = Check.L_MODIFIER;
                        usedStyle = true;
                    }
                    if (!player.hasPermission(check.permission())) {
                        denied.add(check);
                    } else {
                        out.append(Fmt.codeToMM(ch));
                    }
                    i = code.end();
                    continue;
                }
            }

            if (c == '#') {
                if (bare.region(i, n).lookingAt()) {
                    usedStyle = true;
                    if (!player.hasPermission(Check.L_HEX.permission())) {
                        denied.add(Check.L_HEX);
                    } else {
                        out.append(Fmt.hexToMM(bare.group(1)));
                    }
                    i = bare.end();
                    continue;
                }
            }

            out.append(c);
            i++;
        }

        return new Result(out.toString(), denied.isEmpty() ? Set.of() : Set.copyOf(denied), usedStyle);
    }
    private static boolean isKnownTag(String name) {
        return COLOR_NAMES.contains(name) || MODIFIER_NAMES.contains(name) || isStructuralColorTag(name)
                || name.equals("obfuscated") || name.equals("obf") || name.equals("click")
                || name.equals("hover") || name.equals("insert") || name.equals("key")
                || name.equals("keybind") || name.equals("font") || name.equals("lang")
                || name.equals("tr") || name.equals("translate") || name.equals("lang_or")
                || name.equals("tr_or") || name.equals("translate_or") || name.equals("newline")
                || name.equals("br") || name.equals("pride") || name.equals("sprite")
                || name.equals("head") || name.equals("nbt") || name.equals("data")
                || name.equals("selector") || name.equals("sel") || name.equals("score")
                || name.startsWith("#");
    }

    private static boolean isStructuralColorTag(String name) {
        return name.equals("color") || name.equals("colour") || name.equals("c")
                || name.equals("gradient") || name.equals("transition")
                || name.equals("shadow") || name.equals("rainbow");
    }

    private static boolean isStyle(Check c) {
        return c == Check.L_COLOR || c == Check.L_MODIFIER || c == Check.L_HEX || c == Check.L_MAGIC
                || c == Check.M_COLOR || c == Check.M_MODIFIER || c == Check.M_HEX || c == Check.M_MAGIC
                || c == Check.M_GRADIENT || c == Check.M_RAINBOW || c == Check.M_SHADOW
                || c == Check.M_TRANSITION || c == Check.M_PRIDE;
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

    private static final class TagInfo {
        final int end;
        final String name;
        final String arg;
        final boolean closing;
        final boolean negated;

        TagInfo(int end, String name, String arg, boolean closing, boolean negated) {
            this.end = end;
            this.name = name;
            this.arg = arg;
            this.closing = closing;
            this.negated = negated;
        }
    }

    private static TagInfo parseTag(String s, int start) {
        int n = s.length();
        if (start + 1 >= n || s.charAt(start) != '<') return null;
        int i = start + 1;
        boolean closing = false;
        boolean negated = false;
        if (i < n && s.charAt(i) == '/') {
            closing = true;
            i++;
        }
        if (i < n && s.charAt(i) == '!') {
            negated = true;
            i++;
        }
        int nameStart = i;
        while (i < n) {
            char c = s.charAt(i);
            if (c == ':' || c == '>' || c == ' ' || c == '\t' || c == '/') break;
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')
                    || c == '_' || c == '-' || c == '#')) {
                return null;
            }
            i++;
        }
        if (i == nameStart) return null;
        String name = s.substring(nameStart, i).toLowerCase(Locale.ROOT);
        String arg = null;
        if (i < n && s.charAt(i) == ':') {
            i++;
            int argStart = i;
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
                    break;
                }
                i++;
            }
            arg = s.substring(argStart, i);
        }
        if (arg == null) {
            while (i < n && (s.charAt(i) == ' ' || s.charAt(i) == '\t')) i++;
            if (i < n && s.charAt(i) == '/') {
                i++;
                while (i < n && (s.charAt(i) == ' ' || s.charAt(i) == '\t')) i++;
            }
        }
        if (i >= n || s.charAt(i) != '>') return null;
        return new TagInfo(i + 1, name, arg, closing, negated);
    }

    private static Check tagToCheck(TagInfo tag) {
        String name = tag.name;
        if (name.startsWith("#")) return Check.M_HEX;

        if (name.equals("color") || name.equals("colour") || name.equals("c")) {
            if (tag.arg != null && tag.arg.startsWith("#")) return Check.M_HEX;
            return Check.M_COLOR;
        }
        if (COLOR_NAMES.contains(name)) return Check.M_COLOR;
        if (MODIFIER_NAMES.contains(name)) return Check.M_MODIFIER;
        if (name.equals("obfuscated") || name.equals("obf")) return Check.M_MAGIC;
        if (name.equals("gradient")) return Check.M_GRADIENT;
        if (name.equals("rainbow")) return Check.M_RAINBOW;
        if (name.equals("transition")) return Check.M_TRANSITION;
        if (name.equals("shadow")) return Check.M_SHADOW;
        if (name.equals("click")) {
            if (tag.arg == null) return Check.M_URL;
            String a = tag.arg.toLowerCase(Locale.ROOT).replace("'", "").replace("\"", "").trim();
            if (a.startsWith("open_url") || a.startsWith("open_file")
                    || a.startsWith("change_page") || a.startsWith("show_dialog")) return Check.M_URL;
            if (a.startsWith("suggest_command")) return Check.M_SUGGEST;
            if (a.startsWith("run_command")) return Check.M_COMMAND;
            if (a.startsWith("copy_to_clipboard")) return Check.M_COPY;
            return Check.M_URL;
        }
        if (name.equals("hover")) return Check.M_HOVER;
        if (name.equals("insert")) return Check.M_INSERTION;
        if (name.equals("key") || name.equals("keybind")) return Check.M_KEYBIND;
        if (name.equals("font")) return Check.M_FONT;
        if (name.equals("lang") || name.equals("tr") || name.equals("translate")
                || name.equals("lang_or") || name.equals("tr_or") || name.equals("translate_or")) return Check.M_LANG;
        if (name.equals("newline") || name.equals("br")) return Check.M_NEWLINE;
        if (name.equals("pride")) return Check.M_PRIDE;
        if (name.equals("sprite")) return Check.M_SPRITE;
        if (name.equals("head")) return Check.M_HEAD;
        if (name.equals("nbt") || name.equals("data")) return Check.M_NBT;
        if (name.equals("selector") || name.equals("sel")) return Check.M_SELECTOR;
        if (name.equals("score")) return Check.M_SCORE;

        return Check.M_UNKNOWN;
    }
}
