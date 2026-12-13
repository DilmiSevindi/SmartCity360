package com.smartcity360.decorator;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Set;

/**
 * Concrete decorator: only authorised senders may transmit, and every message
 * carries an HMAC-SHA256 signature so the receiver can verify it.
 *
 * Wire format: token=&lt;token&gt;|sig=&lt;base64 hmac&gt;|&lt;payload&gt;
 */
public class AuthenticationDecorator extends StreamDecorator {

    private final String token;
    private final Set<String> authorisedTokens;
    private final String signingSecret;

    public AuthenticationDecorator(DataStream wrapped, String token,
                                   Set<String> authorisedTokens, String signingSecret) {
        super(wrapped);
        this.token = token;
        this.authorisedTokens = authorisedTokens;
        this.signingSecret = signingSecret;
    }

    @Override
    public String transmit(String data) {
        if (!authorisedTokens.contains(token)) {
            throw new SecurityException("Unauthorised token - transmission blocked");
        }
        String signature = hmac(signingSecret, data);
        return wrapped.transmit("token=" + token + "|sig=" + signature + "|" + data);
    }

    @Override
    protected String layerName() {
        return "Authentication(HMAC-SHA256)";
    }

    /** Receiver side: checks the signature of a message built by this decorator. */
    public static boolean verify(String message, String signingSecret) {
        String[] parts = message.split("\\|", 3);
        if (parts.length < 3 || !parts[1].startsWith("sig=")) {
            return false;
        }
        String expected = hmac(signingSecret, parts[2]);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                parts[1].substring(4).getBytes(StandardCharsets.UTF_8));
    }

    /** Receiver side: extracts the original payload from a signed message. */
    public static String payloadOf(String message) {
        return message.split("\\|", 3)[2];
    }

    private static String hmac(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC unavailable", e);
        }
    }
}
