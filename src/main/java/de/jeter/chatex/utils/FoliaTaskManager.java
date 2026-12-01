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

import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

public final class FoliaTaskManager {

    private static final String PAPER_SCHEDULER_CLASS =
            "io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler";
    private static final String PAPER_ADAPTER_FQN =
            "de.jeter.chatex.utils.PaperSchedulerAdapter";

    private final SchedulerAdapter adapter;

    public FoliaTaskManager(JavaPlugin plugin) {
        SchedulerAdapter a = null;

        if (classExists(PAPER_SCHEDULER_CLASS)) {
            try {
                Class<?> cls = Class.forName(PAPER_ADAPTER_FQN);
                a = (SchedulerAdapter) cls.getConstructor(JavaPlugin.class).newInstance(plugin);
            } catch (Throwable t) {
                plugin.getLogger().log(Level.WARNING,
                        "Paper scheduler API is present, but the adapter could not be initialized. Using Bukkit scheduler.", t);
                a = null;
            }
        }

        if (a == null) {
            a = new BukkitSchedulerAdapter(plugin);
        }
        this.adapter = a;
    }

    private static boolean classExists(String name) {
        try {
            Class.forName(name);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public void runTask(Runnable task) {
        adapter.runTask(task);
    }

    public void runTaskLater(Runnable task, long delayTicks) {
        adapter.runTaskLater(task, delayTicks);
    }

    public void runTaskAsynchronously(Runnable task) {
        adapter.runTaskAsynchronously(task);
    }

    public void runTaskLaterAsynchronously(Runnable task, long delayTicks) {
        adapter.runTaskLaterAsynchronously(task, delayTicks);
    }

    public void runForEntity(Entity entity, Runnable task) {
        adapter.runForEntity(entity, task);
    }

    public void cancelAll() {
        adapter.cancelAll();
    }
}