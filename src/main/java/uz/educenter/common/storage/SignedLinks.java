package uz.educenter.common.storage;

import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;

/**
 * Time-limited download links: {@code /files?key=..&expires=..&signature=..}, where the signature is
 * HMAC-SHA256 of key and expiry. Only the server knows the secret, so a link can not be forged or extended.
 */
@Component
public class SignedLinks implements PresignedUrlProvider {

    public static final String PATH = "/files";
    private static final String ALGORITHM = "HmacSHA256";

    private final byte[] secret;
    private final Clock clock;

    public SignedLinks(StorageProperties properties, Clock clock) {
        this.secret = properties.signingSecret().getBytes(StandardCharsets.UTF_8);
        this.clock = clock;
    }

    @Override
    public String presignedGetUrl(String key, Duration expiry) {
        long expires = Instant.now(clock).plus(expiry).getEpochSecond();
        return UriComponentsBuilder.fromPath(PATH)
                .queryParam("key", key)
                .queryParam("expires", expires)
                .queryParam("signature", sign(key, expires))
                .encode()
                .build()
                .toUriString();
    }

    public boolean isValid(String key, long expires, String signature) {
        if (key == null || signature == null || Instant.now(clock).getEpochSecond() > expires) {
            return false;
        }
        return MessageDigest.isEqual(sign(key, expires).getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8));
    }

    private String sign(String key, long expires) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(secret, ALGORITHM));
            return HexFormat.of().formatHex(mac.doFinal((key + '\n' + expires).getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
