package com.finora.identity;

public final class PasswordRules {

    static final int MIN_LENGTH = 8;
    static final int MAX_LENGTH = 20;

    private PasswordRules() {}

    public static boolean isValid(String password) {
        if (password == null || password.length() < MIN_LENGTH || password.length() > MAX_LENGTH) {
            return false;
        }
        boolean letter = false;
        boolean digit = false;
        boolean special = false;
        for (int i = 0; i < password.length(); i++) {
            char character = password.charAt(i);
            if (Character.isLetter(character)) {
                letter = true;
            } else if (Character.isDigit(character)) {
                digit = true;
            } else {
                special = true;
            }
        }
        return letter && digit && special;
    }
}