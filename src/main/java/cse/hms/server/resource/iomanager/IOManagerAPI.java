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
    private final IOManager manager;
    
    public IOManagerAPI() throws IOException{
        manager = new IOManager();
    }

    public IOManagerAPI(Path directory, Path keyDirectory, Path envPath) throws IOException{
        manager = new IOManager(directory, keyDirectory, envPath);
    }
    
    public <T> ResultCode save(Class<T> type, Object data)throws IOException {
        return manager.save(type, data);
    }
    
    public <T> List<T> load(Class<T> type) throws IOException{
        return manager.load(type);
    }
    
    public <T> T loadOne(Class<T> type) throws IOException{
        return manager.loadOne(type);
    }

    public ResultCode savePasswordKey(byte[] key){
        return manager.savePasswordKey(key);
    }

    public byte[] loadPasswordKey() throws IOException{
        return manager.loadPasswordKey();
    }
}
