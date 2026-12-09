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
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MentionManager {

    private static volatile String cachedName;
    private static volatile Sound cachedSound;
    private static volatile String cachedKey;

    private MentionManager() {
    }

    public static void processMentions(Player sender, String message) {
        processMentionsWithRecipients(sender, message, null);
    }

    public static void processMentionsWithRecipients(Player sender, String message, Collection<Player> recipients) {
        if (!Config.MENTION_ENABLED.getBoolean()) return;
        if (!sender.hasPermission("chatex.mention")) return;

        for (Player target : findMentioned(sender, message, recipients)) {
            ChatEx.getInstance().getTaskManager().runForEntity(target, () -> playMentionSound(target));
        }
    }

    public static String applyFormat(Player sender, String messageMM, String plain, Collection<Player> recipients) {
        return applyFormat(sender, messageMM, plain, recipients, false);
    }

    public static String applyFormat(Player sender, String messageMM, String plain, Collection<Player> recipients, boolean isGlobal) {
        if (!Config.MENTION_ENABLED.getBoolean()) return messageMM;
        if (!sender.hasPermission("chatex.mention")) return messageMM;

        Set<Player> mentioned = findMentioned(sender, plain, recipients);
        if (mentioned.isEmpty()) return messageMM;

        String format = isGlobal ? Config.MENTION_GLOBAL_FORMAT.getString() : Config.MENTION_FORMAT.getString();
        if (isGlobal && (format == null || format.isEmpty())) {
            format = Config.MENTION_FORMAT.getString();
        }

        if (format == null || format.isEmpty()) return messageMM;

        List<Player> sorted = mentioned.stream()
                .sorted((a, b) -> Integer.compare(b.getName().length(), a.getName().length()))
                .toList();

        Map<String, String> replacements = new HashMap<>();
        StringBuilder names = new StringBuilder();
        for (Player target : sorted) {
            String name = target.getName();
            String replacement = format.replace("%player%", name);
            replacement = Utils.replacePlayerPlaceholders(target, replacement);
            replacements.put(name.toLowerCase(Locale.ROOT), Fmt.toMM(replacement));
            if (names.length() > 0) names.append('|');
            names.append(Pattern.quote(name));
        }
        Pattern pat = Pattern.compile("(?i)(?<!\\w)@?(?:" + names + ")(?!\\w)");
        Matcher m = pat.matcher(messageMM);
        StringBuffer sb = new StringBuffer();
        Set<Player> actuallyMentioned = new HashSet<>();

        while (m.find()) {
            if (isInsideTag(messageMM, m.start())) {
                m.appendReplacement(sb, Matcher.quoteReplacement(m.group()));
                continue;
            }

            String found = m.group();
            if (found.startsWith("@")) found = found.substring(1);
            Player target = Bukkit.getPlayerExact(found);
            if (target != null) {
                actuallyMentioned.add(target);
            }
            String replacement = replacements.get(found.toLowerCase(Locale.ROOT));
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement != null ? replacement : m.group()));
        }
        m.appendTail(sb);

        for (Player target : actuallyMentioned) {
            ChatEx.getInstance().getTaskManager().runForEntity(target, () -> playMentionSound(target));
        }

        return sb.toString();
    }

    private static boolean isInsideTag(String text, int index) {
        for (int i = index - 1; i >= 0; i--) {
            char c = text.charAt(i);
            if (c == '>') return false;
            if (c == '<') {
                if (i > 0 && text.charAt(i - 1) == '\\') return false;
                return true;
            }
        }
        return false;
    }

    private static Set<Player> findMentioned(Player sender, String plain, Collection<Player> recipients) {
        Set<Player> mentioned = new HashSet<>();
        if (plain == null || plain.isEmpty()) return mentioned;

        for (String word : plain.split("\\s+")) {
            String clean = word.startsWith("@") ? word.substring(1) : word;
            clean = clean.replaceAll("[^\\p{L}\\p{N}_]", "");
            if (clean.isEmpty() || clean.equalsIgnoreCase(sender.getName())) continue;

            Player target = Bukkit.getPlayerExact(clean);
            if (target == null || !target.isOnline()) continue;
            if (recipients != null && !recipients.contains(target)) continue;
            mentioned.add(target);
        }
        return mentioned;
    }

    private static void resolve(String name) {
        if (name.equals(cachedName)) return;
        Sound found = null;
        String key = null;
        try {
            Object o = Sound.class.getField(name.toUpperCase(Locale.ROOT).replace('.', '_')).get(null);
            if (o instanceof Sound) found = (Sound) o;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            key = name.toLowerCase(Locale.ROOT);
        }
        if (found == null && key == null) key = "block.note_block.pling";
        cachedSound = found;
        cachedKey = key;
        cachedName = name;
    }

    private static void playMentionSound(Player player) {
        resolve(Config.MENTION_SOUND.getString());
        Sound sound = cachedSound;
        if (sound != null) {
            player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
        } else {
            player.playSound(player.getLocation(), cachedKey, 1.0f, 1.0f);
        }
    }
}
