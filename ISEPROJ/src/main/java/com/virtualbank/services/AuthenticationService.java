package com.virtualbank.services;

import com.virtualbank.model.BankData;
import com.virtualbank.model.Child;
import com.virtualbank.model.Parent;
import com.virtualbank.repository.DataStore;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class AuthenticationService {
    
    private static Parent loggedInParent = null;
    private static Child loggedInChild = null;

    public static boolean verifyParentPin(String pin) {
        BankData data = DataStore.get();
        if (data.getParent() == null) {
            return false; // Or throw error, but false is safer initially.
        }
        String hashedPin = hashPin(pin);
        return data.getParent().getPinHash().equals(hashedPin);
    }

    public static void loginParent(String pin) {
        if (verifyParentPin(pin)) {
            loggedInParent = DataStore.get().getParent();
            loggedInChild = null;
        } else {
            throw new IllegalArgumentException("Invalid PIN");
        }
    }

    public static void loginChild(String childId) {
        Child child = DataStore.get().getChildren().stream()
                .filter(c -> c.getId().equals(childId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Child not found"));
        loggedInChild = child;
        loggedInParent = null;
    }

    public static void logout() {
        loggedInParent = null;
        loggedInChild = null;
    }

    public static boolean isParentLoggedIn() {
        return loggedInParent != null;
    }

    public static Child getLoggedInChild() {
        return loggedInChild;
    }

    public static String hashPin(String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(pin.getBytes());
            StringBuilder hexString = new StringBuilder(2 * encodedhash.length);
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if(hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
