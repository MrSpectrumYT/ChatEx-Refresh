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
package de.jeter.chatex;

import de.jeter.chatex.plugins.PluginManager;
import de.jeter.chatex.text.Fmt;
import de.jeter.chatex.text.MessageGuard;
import de.jeter.chatex.utils.*;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ChatListener implements Listener {

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    public void register(ChatEx plugin) {
        EventPriority priority;
        try {
            priority = EventPriority.valueOf(Config.PRIORITY.getString().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning("Unknown EventPriority '" + Config.PRIORITY.getString() + "', using LOWEST.");
            priority = EventPriority.LOWEST;
        }

        plugin.getServer().getPluginManager().registerEvent(
                AsyncChatEvent.class, this, priority,
                (listener, event) -> {
                    if (event instanceof AsyncChatEvent chat) {
                        handle(chat);
                    }
                }, plugin, true);
    }

    public void clear() {
    }

    private void handle(AsyncChatEvent event) {
        Player player = event.getPlayer();

        if (!player.hasPermission("chatex.allowchat")) {
            Locales.COMMAND_RESULT_NO_PERM.send(player, Map.of("%perm%", "chatex.allowchat"));
            event.setCancelled(true);
            return;
        }

        String message = PLAIN.serialize(event.message());

        if (!ChatRules.check(player, message, Config.ANTISPAM_ENABLED.getBoolean(), true, true)) {
            event.setCancelled(true);
            return;
        }

        boolean ranged = Config.RANGEMODE.getBoolean();
        String prefix = Config.RANGEPREFIX.getString();
        String rawFormat;
        String cleanMessage = message;
        boolean isGlobal = ranged && !prefix.isEmpty() && message.startsWith(prefix);
        boolean noLocalListeners = false;

        if (isGlobal) {
            if (!player.hasPermission("chatex.chat.global")) {
                Locales.COMMAND_RESULT_NO_PERM.send(player, Map.of("%perm%", "chatex.chat.global"));
                event.setCancelled(true);
                return;
            }
            cleanMessage = message.substring(prefix.length()).stripLeading();
            if (cleanMessage.isEmpty()) {
                Locales.MESSAGES_EMPTY.send(player);
                event.setCancelled(true);
                return;
            }
            rawFormat = PluginManager.getInstance().getGlobalMessageFormat(player);
        } else {
            rawFormat = PluginManager.getInstance().getMessageFormat(player);
            if (ranged) {
                List<Player> local = Utils.getLocalRecipients(player);
                noLocalListeners = local.size() <= 1 && Config.SHOW_NO_RECEIVER_MSG.getBoolean();
                event.viewers().removeIf(a -> a instanceof Player p && !local.contains(p));
            }
        }

        MessageGuard.Result checked = MessageGuard.process(cleanMessage, player);
        String[] personal = ColorManager.wrap(player);
        if (personal != null && checked.usedStyle() && Config.PERSONAL_COLOR_BLOCKS_CODES.getBoolean()) {
            Locales.PERSONAL_COLOR_ACTIVE.send(player);
            event.setCancelled(true);
            return;
        }
        if (!checked.denied().isEmpty()) {
            for (MessageGuard.Check check : checked.denied()) {
                check.message().send(player);
            }
            event.setCancelled(true);
            return;
        }
        if (isBlank(Fmt.plain(checked.mm()))) {
            Locales.MESSAGES_EMPTY.send(player);
            event.setCancelled(true);
            return;
        }
        if (noLocalListeners) {
            Locales.NO_LISTENING_PLAYERS.send(player);
            if (!Config.NO_PLAYERS_KEEP_MESSAGE.getBoolean()) {
                event.setCancelled(true);
                return;
            }
        }

        String messageMM = checked.mm();

        String plain = Fmt.plain(cleanMessage);
        List<Player> mentionRecipients = null;
        if (ranged) {
            mentionRecipients = event.viewers().stream()
                    .filter(Player.class::isInstance)
                    .map(Player.class::cast)
                    .toList();
        }
        messageMM = MentionManager.applyFormat(player, messageMM, plain, mentionRecipients, isGlobal);

        if (personal != null) {
            messageMM = ColorManager.applyPersonal(messageMM, personal);
        }

        String formatMM = Fmt.toMM(Utils.replacePlayerPlaceholders(player, rawFormat));
        Component messageComponent = Fmt.component(messageMM);
        Component formatComponent = Fmt.componentRaw(formatMM.replace("%message%", "<message>"));

        Component rendered = formatComponent.replaceText(builder ->
                builder.matchLiteral("<message>").replacement(messageComponent));

        if (Config.SYSTEM_MESSAGES.getBoolean()) {
            event.setCancelled(true);

            for (Player viewer : event.viewers().stream()
                    .filter(Player.class::isInstance)
                    .map(Player.class::cast)
                    .toList()) {
                viewer.sendMessage(rendered);
            }

            Utils.sendConsole(rendered);

            ChatLogger.writeToFile(player, cleanMessage);
            return;
        }

        event.renderer((source, sourceDisplayName, msg, viewer) -> {
            Component finalMsg = msg.equals(event.message()) ? messageComponent : msg;
            return formatComponent.replaceText(builder ->
                    builder.matchLiteral("<message>").replacement(finalMsg));
        });

        ChatLogger.writeToFile(player, cleanMessage);
    }

    private static boolean isBlank(String text) {
        if (text == null) return true;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c) || Character.isSpaceChar(c)) continue;
            int type = Character.getType(c);
            if (type == Character.FORMAT || type == Character.CONTROL) continue;
            if (c == '\u3164' || c == '\u2800' || c == '\u115F' || c == '\u1160'
                    || c == '\u17B4' || c == '\u17B5') continue;
            return false;
        }
        return true;
    }
}
