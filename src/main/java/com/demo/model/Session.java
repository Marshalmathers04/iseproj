package com.demo.model;

public class Session {
    private static String currentUserType; // "PARENT" or "CHILD"
    private static String currentUsername;

    public static String getCurrentUserType() {
        return currentUserType;
    }

    public static void setCurrentUserType(String currentUserType) {
        Session.currentUserType = currentUserType;
    }

    public static String getCurrentUsername() {
        return currentUsername;
    }

    public static void setCurrentUsername(String currentUsername) {
        Session.currentUsername = currentUsername;
    }

    public static void clear() {
        currentUserType = null;
        currentUsername = null;
    }
}
