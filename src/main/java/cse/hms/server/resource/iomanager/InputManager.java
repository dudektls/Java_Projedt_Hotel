/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.iomanager;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 7.
 */
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class InputManager {
    private final ObjectMapper mapper;
    private final Path directory;

    public InputManager() {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        directory = Path.of("datas");
    }
    
    <T> T readOne(Class <T> type) throws IOException{
        if(type == null){
            return null;
        }
        Path path = directory.resolve(type.getSimpleName() + ".json");
        return mapper.readValue(path.toFile(), type);
    } 
    
    <T> List<T> readList(Class <T> type) throws IOException{
        if(type == null){
            return  null;
        }
        Path path = directory.resolve(type.getSimpleName() + ".json");
        JavaType listType = mapper.getTypeFactory().constructCollectionType(List.class, type);
        return mapper.readValue(path.toFile(), listType);
    }
    
}
