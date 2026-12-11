package uz.educenter.common.storage;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Keeps uploaded files on the local disk with Java NIO ({@link Files}). The key becomes a relative path under
 * {@link StorageProperties#root()}; keys that try to leave that folder are refused.
 */
@Component
public class LocalFileStorage implements FileStorage {

    private final Path root;

    public LocalFileStorage(StorageProperties properties) {
        this.root = properties.root().toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException ex) {
            throw new FileStorageException("Cannot create storage folder " + root, ex);
        }
    }

    @Override
    public void upload(String key, InputStream content, long size, String contentType) {
        Path target = resolve(key);
        try {
            Files.createDirectories(target.getParent());
            Files.copy(content, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new FileStorageException("Cannot store " + key, ex);
        }
    }

    @Override
    public InputStream download(String key) {
        try {
            return Files.newInputStream(resolve(key));
        } catch (NoSuchFileException ex) {
            throw new FileNotFoundInStorageException(key);
        } catch (IOException ex) {
            throw new FileStorageException("Cannot read " + key, ex);
        }
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(resolve(key));
        } catch (IOException ex) {
            throw new FileStorageException("Cannot delete " + key, ex);
        }
    }

    /** The file of a key, for streaming with HTTP range requests. */
    public Path pathOf(String key) {
        Path path = resolve(key);
        if (!Files.isRegularFile(path)) {
            throw new FileNotFoundInStorageException(key);
        }
        return path;
    }

    private Path resolve(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Storage key is required");
        }
        Path path = root.resolve(key).normalize();
        if (!path.startsWith(root)) {
            throw new IllegalArgumentException("Storage key leaves the storage folder: " + key);
        }
        return path;
    }
}
