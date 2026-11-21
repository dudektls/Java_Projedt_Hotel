/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.iomanager;

import cse.hms.server.ResultCode;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class IOManagerAPI {
    private final InputManager inputManager;
    private final OutputManager outputManager;
    private final EncryptionManager encryption;
    
    public IOManagerAPI() throws IOException{
        this(Path.of("datas"), Path.of(System.getProperty("user.home"), ".hms_project"),
                Path.of(".env"));
    }

    public IOManagerAPI(Path directory, Path keyDirectory, Path envPath) throws IOException{
        inputManager = new InputManager(directory, keyDirectory);
        outputManager = new OutputManager(directory, keyDirectory);
        encryption = new EncryptionManager(inputManager, outputManager, envPath);
    }
    
    public <T> ResultCode save(Class<T> type, Object data)throws IOException {
        return encryption.output(type, data);
    }
    
    public <T> List<T> load(Class<T> type) throws IOException{
        return encryption.inputList(type);
    }
    
    public <T> T loadOne(Class<T> type) throws IOException{
        return encryption.input(type);
    }

    public ResultCode savePasswordKey(byte[] key){
        return outputManager.savePasswordKey(key);
    }

    public byte[] loadPasswordKey() throws IOException{
        return inputManager.readPasswordKey();
    }
}
