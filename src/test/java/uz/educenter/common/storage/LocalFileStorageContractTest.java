package uz.educenter.common.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

/**
 * The real disk storage passes the same contract as the in-memory test double.
 */
class LocalFileStorageContractTest extends FileStorageContractTest {

    @TempDir
    Path root;

    private FileStorage storage;

    @BeforeEach
    void setUp() {
        storage = new LocalFileStorage(new StorageProperties(root, "x".repeat(32)));
    }

    @Override
    protected FileStorage storage() {
        return storage;
    }
}
