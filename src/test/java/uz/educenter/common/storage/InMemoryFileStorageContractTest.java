package uz.educenter.common.storage;

class InMemoryFileStorageContractTest extends FileStorageContractTest {

    private final InMemoryFileStorage storage = new InMemoryFileStorage();

    @Override
    protected FileStorage storage() {
        return storage;
    }
}
