package com.liteclient.command;

import com.liteclient.config.ConfigManager;
import com.liteclient.config.FriendManager;
import com.liteclient.config.WaypointManager;
import com.liteclient.opt.FpsOptimizer;
import com.liteclient.opt.VisualTweaks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.List;

public class ChatCommandHandler {
    public static boolean onSendChat(String message) {
        if (message == null || !message.startsWith(".")) return true;

        MinecraftClient mc = MinecraftClient.getInstance();
        String[] parts = message.trim().split("\\s+");
        String root = parts[0].toLowerCase();

        switch (root) {
            case ".cfg" -> {
                handleCfg(mc, parts);
                return false;
            }
            case ".friend", ".f" -> {
                handleFriend(mc, parts);
                return false;
            }
            case ".wp", ".waypoint" -> {
                handleWaypoint(mc, parts);
                return false;
            }
            default -> {
                return true;
            }
        }
    }

    private static void handleCfg(MinecraftClient mc, String[] parts) {
        if (parts.length < 2) {
            chat(mc, "§7Використання: §b.cfg save [name] §7| §b.cfg load [name] §7| §b.cfg dir");
            return;
        }
        String sub = parts[1].toLowerCase();
        String name = parts.length >= 3 ? parts[2] : "default";

        switch (sub) {
            case "save" -> {
                if (ConfigManager.saveConfig(name)) {
                    chat(mc, "§aКонфіг збережено: §f" + ConfigManager.getConfigFile(name).getFileName());
                } else {
                    chat(mc, "§cНе вдалося зберегти конфіг.");
                }
            }
            case "load" -> {
                if (ConfigManager.loadConfig(name)) {
                    FpsOptimizer.apply(mc);
                    VisualTweaks.applyFullbright(mc);
                    chat(mc, "§aКонфіг завантажено: §f" + ConfigManager.getConfigFile(name).getFileName());
                } else {
                    chat(mc, "§cКонфіг не знайдено: §f" + name + ".json");
                }
            }
            case "dir" -> {
                ConfigManager.openConfigDir();
                chat(mc, "§bВідкрито папку конфігів: §f" + ConfigManager.getConfigDir());
            }
            default -> chat(mc, "§7Використання: §b.cfg save [name] §7| §b.cfg load [name] §7| §b.cfg dir");
        }
    }

    private static void handleFriend(MinecraftClient mc, String[] parts) {
        if (parts.length < 2) {
            chat(mc, "§7Використання: §b.friend add <nick> §7| §b.friend remove <nick> §7| §b.friend list");
            return;
        }
        String sub = parts[1].toLowerCase();
        switch (sub) {
            case "add" -> {
                if (parts.length < 3) {
                    chat(mc, "§7Вкажіть нік: §b.friend add <nick>");
                    return;
                }
                String nick = parts[2];
                if (FriendManager.add(nick)) {
                    ConfigManager.saveConfig("default");
                    chat(mc, "§aДодано в друзі: §f" + nick);
                } else {
                    chat(mc, "§eГравець уже в списку друзів: §f" + nick);
                }
            }
            case "remove", "del" -> {
                if (parts.length < 3) {
                    chat(mc, "§7Вкажіть нік: §b.friend remove <nick>");
                    return;
                }
                String nick = parts[2];
                if (FriendManager.remove(nick)) {
                    ConfigManager.saveConfig("default");
                    chat(mc, "§cВидалено з друзів: §f" + nick);
                } else {
                    chat(mc, "§eГравця не знайдено в друзях: §f" + nick);
                }
            }
            case "list" -> {
                List<String> list = FriendManager.getFriends();
                if (list.isEmpty()) {
                    chat(mc, "§7Список друзів порожній.");
                } else {
                    chat(mc, "§aДрузі (" + list.size() + "): §f" + String.join(", ", list));
                }
            }
            default -> chat(mc, "§7Використання: §b.friend add <nick> §7| §b.friend remove <nick> §7| §b.friend list");
        }
    }

    private static void handleWaypoint(MinecraftClient mc, String[] parts) {
        if (parts.length < 2) {
            chat(mc, "§7Мітки: натисніть §b[V]§7 або §b.wp list §7| §b.wp del <name> §7| §b.wp clear");
            return;
        }
        String sub = parts[1].toLowerCase();
        switch (sub) {
            case "list" -> {
                List<WaypointManager.Waypoint> list = WaypointManager.getWaypoints();
                if (list.isEmpty()) {
                    chat(mc, "§7Збережених міток немає.");
                } else {
                    chat(mc, "§bМітки (" + list.size() + "):");
                    for (WaypointManager.Waypoint wp : list) {
                        chat(mc, "§f- " + wp.name + " §7[" + wp.x + ", " + wp.y + ", " + wp.z + "]");
                    }
                }
            }
            case "del", "remove" -> {
                if (parts.length < 3) {
                    chat(mc, "§7Вкажіть назву: §b.wp del <name>");
                    return;
                }
                String name = String.join(" ", Arrays.copyOfRange(parts, 2, parts.length));
                if (WaypointManager.remove(name)) {
                    ConfigManager.saveConfig("default");
                    chat(mc, "§cМітку видалено: §f" + name);
                } else {
                    chat(mc, "§eМітку не знайдено: §f" + name);
                }
            }
            case "clear" -> {
                WaypointManager.clear();
                ConfigManager.saveConfig("default");
                chat(mc, "§cУсі локальні мітки очищено.");
            }
            default -> chat(mc, "§7Мітки: §b.wp list §7| §b.wp del <name> §7| §b.wp clear");
        }
    }

    private static void chat(MinecraftClient mc, String text) {
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("§dLite Client §7» " + text), false);
        }
    }
}
