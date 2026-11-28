package cse.hms.server.protocol;

import com.fasterxml.jackson.databind.JsonNode;
import cse.hms.server.ResultRecord;
import java.util.Map;

/** 외부 패키지가 사용하는 프로토콜 진입점. */
public class ProtocolAPI {
    private final ProtocolManager manager;

    public ProtocolAPI() {
        manager = new ProtocolManager();
    }

    public ResultRecord<ProtocolRequest> parse(String json) {
        return manager.parse(json);
    }

    public ResultRecord<String> build(ProtocolResponse response) {
        return manager.build(response);
    }

    public <T> ResultRecord<T> readData(JsonNode data, Class<T> type) {
        return manager.readData(data, type);
    }

    public Map<String, Object> wrap(String key, Object value) {
        return manager.wrap(key, value);
    }
}
