package com.trainreservation.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    public static String hashPassword(String rawPassword) {
        // BCrypt automatically salts and includes cost.
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(10));
    }

    public static boolean verifyPassword(String rawPassword, String storedPasswordHash) {
        if (rawPassword == null || storedPasswordHash == null) return false;

        // BCrypt hashes typically start with $2a$ / $2b$ / $2y$ / $2x$
        if (storedPasswordHash.startsWith("$2")) {
            return BCrypt.checkpw(rawPassword, storedPasswordHash);
        }

        // Seed-data compatibility fallback (schema.sql may contain plaintext hashes initially).
        return rawPassword.equals(storedPasswordHash);
    }
}

