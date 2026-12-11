package uz.educenter.common.storage;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.nio.file.Path;

/**
 * Local file storage.
 *
 * @param root          folder where uploaded files are kept (created on start)
 * @param signingSecret key for the HMAC signature of time-limited download links
 */
@Validated
@ConfigurationProperties(prefix = "educenter.storage")
public record StorageProperties(Path root, @NotBlank @Size(min = 32) String signingSecret) {

    public StorageProperties {
        root = root == null ? Path.of("uploads") : root;
    }
}
