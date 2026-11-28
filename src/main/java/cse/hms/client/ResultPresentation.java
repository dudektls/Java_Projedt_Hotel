package cse.hms.client;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import javax.swing.table.DefaultTableModel;

/** 조회 응답을 업무용 목록으로 보여주기 위한 모델. */
final class ResultPresentation {
    private ResultPresentation() { }

    static List<JsonNode> rows(JsonNode data) {
        if (data == null || data.isNull() || data.isMissingNode()) return List.of();
        if (data.isArray()) {
            List<JsonNode> result = new ArrayList<>();
            data.forEach(item -> { if (item.isObject()) result.add(item); });
            return List.copyOf(result);
        }
        if (!data.isObject()) return List.of();
        for (JsonNode child : data) {
            if (child.isArray() && !child.isEmpty() && child.get(0).isObject()) {
                return rows(child);
            }
        }
        return List.of(data);
    }

    static DefaultTableModel table(String path, List<JsonNode> rows) {
        LinkedHashSet<String> keys = new LinkedHashSet<>();
        rows.forEach(row -> row.fieldNames().forEachRemaining(keys::add));
        String[] headers = keys.stream().map(key -> HotelText.field(path, key)).toArray(String[]::new);
        DefaultTableModel model = new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        for (JsonNode row : rows) {
            Object[] values = keys.stream()
                    .map(key -> HotelText.value(key, row.path(key))).toArray();
            model.addRow(values);
        }
        return model;
    }

    static String summary(JsonNode data, List<JsonNode> rows) {
        if (data == null || data.isNull()) return "작업이 완료되었습니다.";
        if (data.isArray()) return rows.isEmpty() ? "조회 결과가 없습니다." : rows.size() + "건을 찾았습니다. 행을 선택하면 다음 작업을 할 수 있습니다.";
        if (!rows.isEmpty()) return "조회 결과를 확인하세요. 행을 선택하면 다음 작업을 할 수 있습니다.";
        return data.isValueNode() ? data.asText() : "작업이 완료되었습니다.";
    }
}
