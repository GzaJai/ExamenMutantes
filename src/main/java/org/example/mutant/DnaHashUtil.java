package org.example.mutant;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

public class DnaHashUtil {

    public static String generateHash(List<String> dnaStrings) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String joined = String.join("", dnaStrings);
            byte[] hashBytes = digest.digest(joined.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error generando dna hash", e);
        }
    }
}
