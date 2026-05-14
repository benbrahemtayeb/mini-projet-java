package com.thinkgreen.util;

import com.thinkgreen.model.User;
public class Session {
    private static User currentUser;
    private Session() {}
    public static void setCurrentUser(User user) {
        currentUser = user;
    }
    public static User getCurrentUser() {
        return currentUser;
    }

    public static void clear() {
        currentUser = null;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
