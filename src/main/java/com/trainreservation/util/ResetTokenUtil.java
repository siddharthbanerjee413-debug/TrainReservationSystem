package com.trainreservation.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ResetTokenUtil {

    private static final String DEFAULT_SECRET = "ChangeThisSecretInProd_TrainReservation";

    private static String getSecret() {
        String fromEnv = System.getProperty("RESET_TOKEN_SECRET");
        if (fromEnv == null || fromEnv.isBlank()) {
            fromEnv = System.getenv("RESET_TOKEN_SECRET");
        }
        return (fromEnv == null || fromEnv.isBlank()) ? DEFAULT_SECRET : fromEnv;
    }

    // Token format: base64url(payloadJson) + "." + base64url(hmacSha256)
    public static String generateToken(String email, String role, Duration validFor) {
        long expEpochSeconds = Instant.now().plus(validFor).getEpochSecond();
        String nonce = UUID.randomUUID().toString();

        String payloadJson =
                "{\"email\":\"" + escape(email) + "\"," +
                        "\"role\":\"" + escape(role) + "\"," +
                        "\"exp\":" + expEpochSeconds + "," +
                        "\"nonce\":\"" + escape(nonce) + "\"" +
                        "}";

        String payloadB64 = base64UrlEncode(payloadJson.getBytes(StandardCharsets.UTF_8));
        String signature = hmacSha256(payloadB64, getSecret());
        return payloadB64 + "." + base64UrlEncode(signature.getBytes(StandardCharsets.UTF_8));
    }

    public static TokenPayload verifyToken(String token) {
        if (token == null || !token.contains(".")) return null;

        String[] parts = token.split("\\.");
        if (parts.length != 2) return null;

        String payloadB64 = parts[0];
        String providedSigB64 = parts[1];

        String expectedSig = hmacSha256(payloadB64, getSecret());
        String providedSig = new String(Base64.getUrlDecoder().decode(providedSigB64), StandardCharsets.UTF_8);

        if (!expectedSig.equals(providedSig)) return null;

        String payloadJson = new String(Base64.getUrlDecoder().decode(payloadB64), StandardCharsets.UTF_8);
        Map<String, String> fields = parseJsonLoose(payloadJson);

        String expStr = fields.get("exp");
        if (expStr == null) return null;

        long exp = Long.parseLong(expStr);
        if (Instant.now().getEpochSecond() > exp) return null;

        TokenPayload payload = new TokenPayload();
        payload.email = fields.get("email");
        payload.role = fields.get("role");
        payload.nonce = fields.get("nonce");
        payload.expEpochSeconds = exp;
        return payload;
    }

    private static String hmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(raw);
        } catch (Exception e) {
            throw new RuntimeException("Unable to generate token signature", e);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // Minimal JSON parsing for known keys (no external libs).
    private static Map<String, String> parseJsonLoose(String json) {
        Map<String, String> out = new HashMap<>();
        if (json == null) return out;

        // expected keys: email, role, exp, nonce
        out.put("email", extractString(json, "email"));
        out.put("role", extractString(json, "role"));
        out.put("nonce", extractString(json, "nonce"));
        out.put("exp", extractNumberAsString(json, "exp"));
        return out;
    }

    private static String extractString(String json, String key) {
        String pattern = "\"" + key + "\":\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) return null;
        int start = idx + pattern.length();
        int end = json.indexOf("\"", start);
        if (end < 0) return null;
        return unescape(json.substring(start, end));
    }

    private static String extractNumberAsString(String json, String key) {
        String pattern = "\"" + key + "\":";
        int idx = json.indexOf(pattern);
        if (idx < 0) return null;
        int start = idx + pattern.length();
        int end = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '-')) {
            end++;
        }
        return json.substring(start, end);
    }

    private static String unescape(String s) {
        if (s == null) return null;
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    public static class TokenPayload {
        public String email;
        public String role;
        public String nonce;
        public long expEpochSeconds;
    }
}

