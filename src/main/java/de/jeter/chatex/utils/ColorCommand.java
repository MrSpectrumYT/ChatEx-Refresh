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

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ColorCommand implements CommandExecutor {

    private static final List<String> LEGACY_COLORS = Arrays.asList(
            "&0", "&1", "&2", "&3", "&4", "&5", "&6", "&7",
            "&8", "&9", "&a", "&b", "&c", "&d", "&e", "&f"
    );

    private static final List<String> LEGACY_FORMATS = Arrays.asList(
            "&l", "&m", "&n", "&o"
    );

    private static final String MAGIC_FORMAT = "&k";

    private static final String PERM_BASE = "chatex.color";
    private static final String PERM_LEGACY = "chatex.chat.colorlegacy";
    private static final String PERM_MODIFIER = "chatex.chat.colormodifier";
    private static final String PERM_MAGIC = "chatex.chat.colormagic";
    private static final String PERM_HEX = "chatex.chat.colorhex";
    private static final String PERM_GRADIENT = "chatex.chat.colorgradient";

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            Locales.COLOR_ONLY_PLAYERS.send(sender);
            return true;
        }

        if (!player.hasPermission(PERM_BASE)) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("%perm%", PERM_BASE);
            Locales.COMMAND_RESULT_NO_PERM.send(player, placeholders);
            return true;
        }

        if (args.length == 0) {
            Locales.COLOR_USAGE.send(player);
            return true;
        }

        String input = String.join(" ", args).trim();

        if (input.equalsIgnoreCase("reset")) {
            ColorManager.removePersonalColor(player);
            Locales.COLOR_RESET.send(player);
            return true;
        }

        Locales error = validateColorInput(input, player);
        if (error != null) {
            error.send(player);
            return true;
        }

        ColorManager.setPersonalColor(player, input);
        Locales.COLOR_SET_SUCCESS.send(player);
        return true;
    }

    private Locales validateColorInput(String input, Player player) {
        if (input.isEmpty()) {
            return Locales.COLOR_INVALID;
        }

        if (input.contains(",")) {
            if (!player.hasPermission(PERM_GRADIENT)) {
                return Locales.NO_GRADIENT_PERMISSION;
            }

            String[] parts = input.split(",");
            if (parts.length < 2) {
                return Locales.COLOR_GRADIENT_MIN_TWO;
            }

            for (int i = 0; i < parts.length; i++) {
                String part = parts[i].trim();
                String colorPart;
                String mods;

                if (i == parts.length - 1) {
                    String[] split = Utils.splitColorAndModifiers(part);
                    colorPart = split[0];
                    mods = split[1];
                } else {
                    if (part.contains("&") && !part.startsWith("&#")) {
                        String[] check = Utils.splitColorAndModifiers(part);
                        if (!check[1].isEmpty()) {
                            return Locales.COLOR_INVALID;
                        }
                        colorPart = check[0];
                    } else {
                        colorPart = part;
                    }
                    mods = "";
                }

                String hexColor;
                if (colorPart.startsWith("&#")) {
                    hexColor = "#" + colorPart.substring(2);
                } else if (colorPart.startsWith("#")) {
                    hexColor = colorPart;
                } else if (colorPart.startsWith("&") && colorPart.length() >= 2) {
                    String hex = Utils.legacyToHex(colorPart);
                    if (hex == null) {
                        return Locales.COLOR_INVALID;
                    }
                    hexColor = hex;
                } else {
                    return Locales.COLOR_INVALID;
                }

                if (!hexColor.matches("^#[a-fA-F0-9]{6}$")) {
                    return Locales.COLOR_INVALID;
                }

                if (i == parts.length - 1 && !mods.isEmpty()) {
                    if (!mods.matches("^(&[lmnok])+$")) {
                        return Locales.COLOR_INVALID;
                    }
                    if (mods.contains("&k") && !player.hasPermission(PERM_MAGIC)) {
                        return Locales.MAGIC_BLOCKED;
                    }
                    if ((mods.contains("&l") || mods.contains("&m") || mods.contains("&n") || mods.contains("&o"))
                            && !player.hasPermission(PERM_MODIFIER)) {
                        return Locales.NO_MODIFIER_PERMISSION;
                    }
                }
            }
            return null;
        }

        if (input.matches("^(#|&#)[a-fA-F0-9]{6}(&[lmnok])*$")) {
            if (!player.hasPermission(PERM_HEX)) {
                return Locales.NO_HEX_PERMISSION;
            }
            if (input.contains("&k") && !player.hasPermission(PERM_MAGIC)) {
                return Locales.MAGIC_BLOCKED;
            }
            if (input.matches(".*&[l-o].*") && !player.hasPermission(PERM_MODIFIER)) {
                return Locales.NO_MODIFIER_PERMISSION;
            }
            return null;
        }

        String[] parts = input.split("(?=&)");
        if (parts.length == 0) {
            return Locales.COLOR_INVALID;
        }

        int colorCount = 0;
        for (String part : parts) {
            if (part.isEmpty()) continue;
            String lowerPart = part.toLowerCase();

            if (lowerPart.equals(MAGIC_FORMAT)) {
                if (!player.hasPermission(PERM_MAGIC)) {
                    return Locales.MAGIC_BLOCKED;
                }
                continue;
            }

            if (LEGACY_COLORS.contains(lowerPart)) {
                if (!player.hasPermission(PERM_LEGACY)) {
                    return Locales.NO_COLOR_PERMISSION;
                }
                colorCount++;
                if (colorCount > 1) {
                    return Locales.COLOR_INVALID;
                }
                continue;
            }

            if (LEGACY_FORMATS.contains(lowerPart)) {
                if (!player.hasPermission(PERM_MODIFIER)) {
                    return Locales.NO_MODIFIER_PERMISSION;
                }
                continue;
            }

            return Locales.COLOR_INVALID;
        }

        if (colorCount == 0 && !input.contains("&")) {
            return Locales.COLOR_INVALID;
        }

        return null;
    }
}