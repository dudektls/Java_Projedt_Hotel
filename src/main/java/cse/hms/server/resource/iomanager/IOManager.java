package cse.hms.server.resource.iomanager;

import cse.hms.server.ResultCode;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** 파일 입출력과 암호화 구성 요소를 조정한다. */
class IOManager {
    private final InputManager inputManager;
    private final OutputManager outputManager;
    private final EncryptionManager encryption;

    IOManager() throws IOException {
        this(Path.of("datas"), Path.of(System.getProperty("user.home"), ".hms_project"),
                Path.of(".env"));
    }

    IOManager(Path directory, Path keyDirectory, Path envPath) throws IOException {
        inputManager = new InputManager(directory, keyDirectory);
        outputManager = new OutputManager(directory, keyDirectory);
        encryption = new EncryptionManager(inputManager, outputManager, envPath);
    }

    <T> ResultCode save(Class<T> type, Object data) throws IOException {
        return encryption.output(type, data);
    }

    <T> List<T> load(Class<T> type) throws IOException {
        return encryption.inputList(type);
    }

    <T> T loadOne(Class<T> type) throws IOException {
        return encryption.input(type);
    }

    ResultCode savePasswordKey(byte[] key) {
        return outputManager.savePasswordKey(key);
    }

    byte[] loadPasswordKey() throws IOException {
        return inputManager.readPasswordKey();
    }
}
