package com.minimarket.kasir.util;

import com.minimarket.kasir.model.User;

public final class Session {
    private static User currentUser;
    private Session() { }

    public static void start(User user) { currentUser = user; }
    public static User getCurrentUser() { return currentUser; }
    public static boolean isAdmin() {
        return currentUser != null && "admin".equals(currentUser.getRole());
    }
    public static void end() { currentUser = null; }
}
