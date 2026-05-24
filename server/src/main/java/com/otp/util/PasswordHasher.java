package com.otp.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordHasher {
    private static final int BCRYPT_ROUNDS = 12;

    private PasswordHasher() {
    }

    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_ROUNDS));
    }

    public static boolean verify(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }
}
