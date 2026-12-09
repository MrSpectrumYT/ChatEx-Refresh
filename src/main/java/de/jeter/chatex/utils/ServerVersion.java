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

import org.bukkit.Bukkit;

import java.util.logging.Logger;

public final class ServerVersion {

    public static final int MIN_MINOR = 18;
    public static final int MIN_PATCH = 2;
    public static final int TESTED_MAX_MAJOR = 26;
    public static final int TESTED_MAX_MINOR = 4;

    private static int major = 1;
    private static int minor = 0;
    private static int patch = 0;
    private static boolean parsed;
    private static boolean paper;

    private ServerVersion() {
    }

    private static void parse() {
        if (parsed) return;
        parsed = true;
        try {
            String v = Bukkit.getBukkitVersion();
            int dash = v.indexOf('-');
            if (dash > 0) v = v.substring(0, dash);
            String[] parts = v.split("\\.");
            major = Integer.parseInt(parts[0].trim());
            minor = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : 0;
            patch = parts.length > 2 ? Integer.parseInt(parts[2].trim()) : 0;
        } catch (RuntimeException ex) {
            major = 99;
            minor = 0;
        }
        paper = detectPaper();
    }

    private static boolean detectPaper() {
        try {
            Class.forName("io.papermc.paper.configuration.Configuration");
            return true;
        } catch (ClassNotFoundException ignored) {
        }
        try {
            Class.forName("com.destroystokyo.paper.PaperConfig");
            return true;
        } catch (ClassNotFoundException ignored) {
        }
        try {
            Class.forName("io.papermc.paper.event.player.AsyncChatEvent");
            return true;
        } catch (ClassNotFoundException ignored) {
        }
        String name = Bukkit.getName();
        return name != null && (name.equalsIgnoreCase("Paper")
                || name.contains("Paper")
                || name.contains("Purpur")
                || name.contains("Folia")
                || name.contains("Pufferfish"));
    }

    private static boolean atLeast(int reqMinor, int reqPatch) {
        parse();
        if (major > 1) return true;
        return minor > reqMinor || (minor == reqMinor && patch >= reqPatch);
    }

    public static boolean isSupported() {
        parse();
        if (!paper) return false;
        return atLeast(MIN_MINOR, MIN_PATCH);
    }

    public static boolean isUntestedNewer() {
        parse();
        if (major == 99) return false;
        return major > TESTED_MAX_MAJOR || (major == TESTED_MAX_MAJOR && minor > TESTED_MAX_MINOR);
    }

    public static boolean isPaper() {
        parse();
        return paper;
    }

    public static boolean isFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static boolean supportsLangFallback() {
        return atLeast(19, 4);
    }

    public static boolean supportsShadow() {
        return atLeast(21, 4);
    }

    public static boolean supportsDialogs() {
        return atLeast(21, 7);
    }

    public static boolean supportsObjects() {
        return atLeast(21, 9);
    }

    public static String getVersion() {
        try {
            return Bukkit.getBukkitVersion() + " (" + Bukkit.getVersion() + ")";
        } catch (RuntimeException ex) {
            return "unknown";
        }
    }

    public static void logUntestedWarning(Logger log, String pluginName) {
        if (!isUntestedNewer()) return;
        String line = "============================================================";
        log.warning(line);
        log.warning(" " + pluginName + " has not been officially tested on " + major + "." + minor + " yet!");
        log.warning(" ");
        log.warning(" Detected version: " + getVersion());
        log.warning(" Latest tested version: 1." + MIN_MINOR + "." + MIN_PATCH + " - " + TESTED_MAX_MAJOR + "." + TESTED_MAX_MINOR);
        log.warning(" ");
        log.warning(" The plugin will still attempt to run, but if you encounter");
        log.warning(" any issues, please check for updates on Modrinth/GitHub.");
        log.warning(line);
    }

    public static void logUnsupported(Logger log, String pluginName) {
        String line = "============================================================";
        log.severe(line);
        log.severe(" " + pluginName + " cannot start on this server!");
        log.severe(" ");
        log.severe(" Detected version: " + getVersion());
        log.severe(" Server brand: " + Bukkit.getName());
        log.severe(" Required Folia/Paper or Paper forks, Minecraft 1.18.2+");
        log.severe(" ");
        if (!isPaper()) {
            log.severe(" Spigot is not supported!");
            log.severe(" Please switch to Paper: https://papermc.io");
        } else {
            log.severe(" Minecraft version is too old!");
            log.severe(" Minimum required — 1.18.2");
        }
        log.severe(" ");
        log.severe(" Plugin will be disabled!");
        log.severe(line);
    }
}
