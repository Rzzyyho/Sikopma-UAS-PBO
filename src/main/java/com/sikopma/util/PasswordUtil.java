
package com.sikopma.util;

import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static boolean verifikasi(
            String password,
            String passwordHash) {

        if (password == null || passwordHash == null) {
            return false;
        }

        try {
            String[] bagian = passwordHash.split("\\$");

            if (bagian.length != 4 ||
                    !"pbkdf2_sha256".equals(bagian[0])) {
                return false;
            }

            int iterasi = Integer.parseInt(bagian[1]);

            if (iterasi < 1000 || iterasi > 2000000) {
                return false;
            }

            byte[] salt = Base64.getDecoder()
                    .decode(bagian[2]);

            byte[] hashAsli = Base64.getDecoder()
                    .decode(bagian[3]);

            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    iterasi,
                    hashAsli.length * 8
            );

            try {
                SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                        "PBKDF2WithHmacSHA256"
                    );

                byte[] hashInput =
                    factory.generateSecret(spec).getEncoded();

                return MessageDigest.isEqual(
                    hashAsli, hashInput
                );

            } finally {
                spec.clearPassword();
            }

        } catch (Exception e) {
            return false;
        }
    }
}
