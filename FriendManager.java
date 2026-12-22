package com.liteclient.config;

import com.liteclient.ClientConfig;

import java.util.Collections;
import java.util.List;

public class FriendManager {
    public static boolean add(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty() || contains(clean)) return false;
        ClientConfig.friends.add(clean);
        return true;
    }

    public static boolean remove(String name) {
        if (name == null) return false;
        String clean = name.trim();
        return ClientConfig.friends.removeIf(f -> f.equalsIgnoreCase(clean));
    }

    public static boolean contains(String name) {
        if (name == null) return false;
        String clean = name.trim();
        for (String f : ClientConfig.friends) {
            if (f.equalsIgnoreCase(clean)) return true;
        }
        return false;
    }

    public static List<String> getFriends() {
        return Collections.unmodifiableList(ClientConfig.friends);
    }

    public static void clear() {
        ClientConfig.friends.clear();
    }
}
