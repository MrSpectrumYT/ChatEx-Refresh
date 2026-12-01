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

import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.TimeUnit;

public final class PaperSchedulerAdapter implements SchedulerAdapter {

    private final JavaPlugin plugin;
    private final GlobalRegionScheduler global;
    private final AsyncScheduler async;

    public PaperSchedulerAdapter(JavaPlugin plugin) {
        this.plugin = plugin;
        this.global = plugin.getServer().getGlobalRegionScheduler();
        this.async = plugin.getServer().getAsyncScheduler();
    }

    @Override
    public void runTask(Runnable task) {
        if (!plugin.isEnabled()) return;
        global.run(plugin, t -> task.run());
    }

    @Override
    public void runTaskLater(Runnable task, long delayTicks) {
        if (!plugin.isEnabled()) return;
        global.runDelayed(plugin, t -> task.run(), Math.max(1L, delayTicks));
    }

    @Override
    public void runTaskAsynchronously(Runnable task) {
        if (!plugin.isEnabled()) return;
        async.runNow(plugin, t -> task.run());
    }

    @Override
    public void runTaskLaterAsynchronously(Runnable task, long delayTicks) {
        if (!plugin.isEnabled()) return;
        async.runDelayed(plugin, t -> task.run(), Math.max(1L, delayTicks) * 50L, TimeUnit.MILLISECONDS);
    }

    @Override
    public void runForEntity(Entity entity, Runnable task) {
        if (entity == null || !plugin.isEnabled()) return;
        try {
            entity.getScheduler().run(plugin, t -> task.run(), null);
        } catch (NoSuchMethodError e) {
            global.run(plugin, t -> task.run());
        }
    }

    @Override
    public void cancelAll() {
        global.cancelTasks(plugin);
        async.cancelTasks(plugin);
    }
}