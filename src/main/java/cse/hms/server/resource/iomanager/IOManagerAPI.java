/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.iomanager;

import cse.hms.server.ResultCode;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class IOManagerAPI {
    private final InputManager inputManager = new InputManager();
    private final OutputManager outputManager = new OutputManager();
    private final EncryptionManager encryption;
    
    public IOManagerAPI(){
        encryption = new EncryptionManager(inputManager, outputManager);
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
}
