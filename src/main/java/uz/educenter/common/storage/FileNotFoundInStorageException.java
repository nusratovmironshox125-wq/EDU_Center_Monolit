package uz.educenter.common.storage;

import uz.educenter.common.exception.ResourceNotFoundException;

/**
 * No object exists under the requested key.
 */
public class FileNotFoundInStorageException extends ResourceNotFoundException {

    public FileNotFoundInStorageException(String key) {
        super("File", key);
    }
}
