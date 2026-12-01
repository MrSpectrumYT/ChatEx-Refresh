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

import de.jeter.chatex.plugins.PermissionsPlugin;
import de.jeter.chatex.plugins.PluginManager;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;

public class CustomCharts {

    public static void addUpdateCheckerChart(Metrics metrics) {
        metrics.addCustomChart(new SimplePie("updatechecker_enabled",
                () -> String.valueOf(Config.CHECK_UPDATE.getBoolean())));
    }

    public static void addPermissionsPluginChart(Metrics metrics) {
        metrics.addCustomChart(new SimplePie("used_permissions_plugin",
                () -> {
                    PermissionsPlugin pm = PluginManager.getInstance();
                    String name = pm != null ? pm.getName() : null;
                    return name != null ? name : "unknown";
                }));
    }

    public static void registerAll(Metrics metrics) {
        addUpdateCheckerChart(metrics);
        addPermissionsPluginChart(metrics);
    }
}