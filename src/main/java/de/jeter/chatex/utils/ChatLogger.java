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
import org.bukkit.entity.Player;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class ChatLogger {

    private static final Object LOCK = new Object();
    private static final DateTimeFormatter DAY = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter FULL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static BufferedWriter chatWriter;
    private static BufferedWriter adWriter;
    private static String chatDay;
    private static ExecutorService executor;

    private ChatLogger() {
    }

    public static void load() {
        synchronized (LOCK) {
            shutdownExecutorUnlocked();
            closeWritersUnlocked();
            try {
                if (Config.ADS_LOG.getBoolean()) {
                    File logFolder = new File(ChatEx.getInstance().getDataFolder(), "logs");
                    logFolder.mkdirs();
                    adWriter = new BufferedWriter(new FileWriter(new File(logFolder, "ads.log"), true));
                }
                openChatUnlocked();
            } catch (IOException ex) {
                ChatEx.getInstance().getLogger().warning("Could not open chat/ad log: " + ex.getMessage());
            }
            executor = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "ChatEx-LogWriter");
                t.setDaemon(true);
                t.setPriority(Thread.MIN_PRIORITY);
                return t;
            });
        }
    }

    public static void close() {
        synchronized (LOCK) {
            shutdownExecutorUnlocked();
            closeWritersUnlocked();
        }
    }

    private static void shutdownExecutorUnlocked() {
        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(3, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                executor.shutdownNow();
            }
            executor = null;
        }
    }

    private static void closeWritersUnlocked() {
        try {
            if (chatWriter != null) chatWriter.close();
        } catch (IOException ignored) {
        } finally {
            chatWriter = null;
        }
        try {
            if (adWriter != null) adWriter.close();
        } catch (IOException ignored) {
        } finally {
            adWriter = null;
        }
    }

    private static void openChatUnlocked() throws IOException {
        if (!Config.LOGCHAT.getBoolean()) return;
        File logFolder = new File(ChatEx.getInstance().getDataFolder(), "logs");
        logFolder.mkdirs();
        chatDay = LocalDate.now().format(DAY);
        chatWriter = new BufferedWriter(new FileWriter(new File(logFolder, chatDay + ".log"), true));
    }

    public static void writeToFile(Player player, String message) {
        if (!Config.LOGCHAT.getBoolean()) return;
        ExecutorService ex = executor;
        if (ex == null || ex.isShutdown()) return;
        String name = player.getName();
        String uuid = player.getUniqueId().toString();
        ex.submit(() -> writeChatLine(name, uuid, message));
    }

    public static void writeToAdFile(Player player, String message) {
        if (!Config.ADS_LOG.getBoolean()) return;
        ExecutorService ex = executor;
        if (ex == null || ex.isShutdown()) return;
        String name = player.getName();
        String uuid = player.getUniqueId().toString();
        ex.submit(() -> writeAdLine(name, uuid, message));
    }

    private static void writeChatLine(String name, String uuid, String message) {
        synchronized (LOCK) {
            try {
                String today = LocalDate.now().format(DAY);
                if (chatWriter == null || !today.equals(chatDay)) {
                    if (chatWriter != null) {
                        chatWriter.close();
                        chatWriter = null;
                    }
                    openChatUnlocked();
                }
                if (chatWriter == null) return;
                chatWriter.write('[');
                chatWriter.write(LocalDateTime.now().format(TIME));
                chatWriter.write("] ");
                chatWriter.write(name);
                chatWriter.write(" (uuid: ");
                chatWriter.write(uuid);
                chatWriter.write("): ");
                chatWriter.write(message);
                chatWriter.newLine();
                chatWriter.flush();
            } catch (IOException ex) {
                ChatEx.getInstance().getLogger().warning("Chat log write failed: " + ex.getMessage());
            }
        }
    }

    private static void writeAdLine(String name, String uuid, String message) {
        synchronized (LOCK) {
            if (adWriter == null) return;
            try {
                adWriter.write('[');
                adWriter.write(LocalDateTime.now().format(FULL));
                adWriter.write("] ");
                adWriter.write(name);
                adWriter.write(" (uuid: ");
                adWriter.write(uuid);
                adWriter.write("): ");
                adWriter.write(message);
                adWriter.newLine();
                adWriter.flush();
            } catch (IOException ex) {
                ChatEx.getInstance().getLogger().warning("Ad log write failed: " + ex.getMessage());
            }
        }
    }
}