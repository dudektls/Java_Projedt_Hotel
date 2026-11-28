package cse.hms.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.NumberFormatter;

/** 명세서의 필드 타입에 따라 Swing 입력기를 만든다. */
final class FormEditors {
    private FormEditors() { }

    record Editor(JComponent component, Supplier<String> reader) {
        String value() { return reader.get(); }
    }

    record Choice(String code, String label) {
        @Override public String toString() { return label; }
    }

    static Editor create(String path, String key, JsonNode sample, boolean optional) {
        String leaf = key.substring(key.lastIndexOf('.') + 1);
        if (sample.isArray()) return arrayEditor(leaf, sample);
        if (sample.isBoolean()) return booleanEditor(leaf, sample.asBoolean());
        List<Choice> choices = choices(path, leaf);
        if (!choices.isEmpty()) return choiceEditor(choices, optional ? "" : sample.asText());
        if (sample.isNumber()) return numberEditor(leaf, optional, sample);
        String datePattern = datePattern(leaf);
        if (datePattern != null) return dateEditor(leaf, sample, datePattern);
        JTextField text = leaf.toLowerCase(Locale.ROOT).contains("password")
                ? new JPasswordField(28) : new JTextField(28);
        text.setToolTipText("예시: " + sample.asText());
        return new Editor(text, () -> text.getText());
    }

    static List<Choice> choices(String path, String field) {
        return switch (field) {
            case "reservationStatus" -> List.of(
                    new Choice("RESERVED", "예약 완료"),
                    new Choice("CHECKED_IN", "체크인 완료"),
                    new Choice("CHECKED_OUT", "체크아웃 완료"),
                    new Choice("CANCELED", "예약 취소"));
            case "paymentStatus" -> List.of(
                    new Choice("UNPAID", "미결제"),
                    new Choice("PAID", "결제 완료"),
                    new Choice("REFUNDED", "환불 완료"));
            case "status" -> path.startsWith("food.order.") ? List.of(
                    new Choice("RESERVED", "주문 예약"),
                    new Choice("SERVED", "제공 완료"),
                    new Choice("CANCELED", "주문 취소")) : List.of();
            case "paymentType" -> path.startsWith("food.order.") ? List.of(
                    new Choice("UNDECIDED", "미정"),
                    new Choice("ROOM_CHARGE", "객실 청구"),
                    new Choice("CASH", "현금"),
                    new Choice("CREDIT", "카드"),
                    new Choice("CHECK", "수표")) : List.of(
                    new Choice("UNPAID", "미결제"),
                    new Choice("ROOM_CHARGE", "객실 청구"),
                    new Choice("PREPAID", "선결제"),
                    new Choice("CASH", "현금"),
                    new Choice("CREDIT", "카드"),
                    new Choice("CHECK", "수표"));
            case "serviceType" -> List.of(
                    new Choice("RESTAURANT", "식당"),
                    new Choice("ROOM_SERVICE", "룸서비스"));
            case "billType" -> List.of(
                    new Choice("CHECKOUT", "체크아웃 청구"),
                    new Choice("MEAL", "식사 청구"));
            default -> List.of();
        };
    }

    private static Editor choiceEditor(List<Choice> choices, String initialCode) {
        JComboBox<Choice> select = new JComboBox<>();
        select.addItem(new Choice("", "선택하세요"));
        choices.forEach(select::addItem);
        for (int index = 0; index < select.getItemCount(); index++) {
            if (select.getItemAt(index).code().equals(initialCode)) {
                select.setSelectedIndex(index);
                break;
            }
        }
        return new Editor(select, () -> ((Choice) select.getSelectedItem()).code());
    }

    private static Editor booleanEditor(String field, boolean initial) {
        List<Choice> choices = switch (field) {
            case "role" -> List.of(new Choice("true", "관리자"), new Choice("false", "직원"));
            case "occupied" -> List.of(new Choice("true", "사용 중"), new Choice("false", "비어 있음"));
            case "available" -> List.of(new Choice("true", "판매 가능"), new Choice("false", "판매 중지"));
            default -> List.of(new Choice("true", "예"), new Choice("false", "아니요"));
        };
        return choiceEditor(choices, Boolean.toString(initial));
    }

    private static boolean integerField(String field) {
        return field.equals("id") || field.endsWith("Id") || field.equals("roomNumber")
                || field.equals("guestsNumber") || field.equals("lateCheckOutExtraNights");
    }

    private static Editor numberEditor(String field, boolean optional, JsonNode sample) {
        if (integerField(field)) {
            int start = field.equals("guestsNumber")
                    || field.equals("lateCheckOutExtraNights") ? Math.max(0, sample.asInt()) : 0;
            JSpinner spinner = new JSpinner(new SpinnerNumberModel(start, 0, Integer.MAX_VALUE, 1));
            if (!optional) return new Editor(spinner, () -> spinner.getValue().toString());
            JCheckBox absent = new JCheckBox("없음", true);
            spinner.setEnabled(false);
            absent.addActionListener(e -> spinner.setEnabled(!absent.isSelected()));
            JPanel panel = new JPanel(new BorderLayout(8, 0));
            panel.add(spinner, BorderLayout.CENTER);
            panel.add(absent, BorderLayout.EAST);
            return new Editor(panel, () -> absent.isSelected() ? "" : spinner.getValue().toString());
        }
        JFormattedTextField number = decimalField();
        number.setColumns(20);
        number.setToolTipText("숫자를 입력하세요. 예: 1500.50");
        return new Editor(number, () -> {
            String text = number.getText().trim();
            if (text.isEmpty()) return "";
            try { number.commitEdit(); }
            catch (ParseException e) { throw new IllegalArgumentException("숫자 형식을 확인하세요.", e); }
            return text;
        });
    }

    private static JFormattedTextField decimalField() {
        DecimalFormat format = new DecimalFormat("0.################",
                DecimalFormatSymbols.getInstance(Locale.ROOT));
        format.setParseBigDecimal(true);
        format.setGroupingUsed(false);
        NumberFormatter formatter = new NumberFormatter(format);
        formatter.setValueClass(BigDecimal.class);
        JFormattedTextField field = new JFormattedTextField(formatter);
        field.setFocusLostBehavior(JFormattedTextField.COMMIT_OR_REVERT);
        return field;
    }

    private static String datePattern(String field) {
        if (field.equals("from") || field.equals("to")) return "yyyy-MM-dd";
        if (field.endsWith("Time") && !field.equals("modifiedAt")) return "HH:mm";
        if (field.equals("checkIn") || field.equals("checkOut")
                || field.equals("expectedCheckIn") || field.equals("expectedCheckOut")
                || field.equals("serviceAt") || field.equals("modifiedAt")) {
            return "yyyy-MM-dd'T'HH:mm";
        }
        return null;
    }

    private static Editor dateEditor(String field, JsonNode sample, String pattern) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime initial;
        if (field.equals("from")) initial = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        else if (field.equals("to")) initial = LocalDate.now().atStartOfDay();
        else if (field.equals("checkOut") || field.equals("expectedCheckOut")) {
            initial = now.plusDays(1);
        } else if (pattern.equals("HH:mm")) {
            LocalTime time = LocalTime.parse(sample.asText());
            initial = LocalDate.now().atTime(time);
        } else initial = now;
        Date date = Date.from(initial.atZone(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(date, null, null,
                pattern.equals("yyyy-MM-dd")
                        ? java.util.Calendar.DAY_OF_MONTH : java.util.Calendar.MINUTE));
        spinner.setEditor(new JSpinner.DateEditor(spinner, pattern));
        return new Editor(spinner, () -> {
            try { spinner.commitEdit(); }
            catch (ParseException e) { throw new IllegalArgumentException("날짜와 시간을 확인하세요.", e); }
            return new SimpleDateFormat(pattern, Locale.ROOT).format((Date) spinner.getValue());
        });
    }

    private static Editor arrayEditor(String field, JsonNode sample) {
        JsonNode element = sample.isEmpty() ? null : sample.get(0);
        if (element == null) throw new IllegalArgumentException(field + " 배열 예시가 없습니다.");
        List<String> keys = new ArrayList<>();
        List<JsonNode> types = new ArrayList<>();
        if (element.isObject()) {
            element.fields().forEachRemaining(entry -> {
                keys.add(entry.getKey());
                types.add(entry.getValue());
            });
        } else {
            keys.add(field.equals("foodOrderIds") ? "주문 번호" : "값");
            types.add(element);
        }
        String[] headers = keys.stream().map(FormEditors::columnLabel).toArray(String[]::new);
        DefaultTableModel model = new DefaultTableModel(headers, 0);
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        for (int column = 0; column < types.size(); column++) {
            if (types.get(column).isNumber()) {
                table.getColumnModel().getColumn(column)
                        .setCellEditor(new DefaultCellEditor(decimalField()));
            }
        }
        JButton add = new JButton("항목 추가");
        add.addActionListener(e -> model.addRow(new Object[keys.size()]));
        JButton remove = new JButton("선택 삭제");
        remove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) model.removeRow(table.convertRowIndexToModel(row));
        });
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        controls.add(add);
        controls.add(remove);
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(390, 100));
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(controls, BorderLayout.SOUTH);
        return new Editor(panel, () -> {
            if (table.isEditing() && !table.getCellEditor().stopCellEditing()) {
                throw new IllegalArgumentException("배열 항목을 확인하세요.");
            }
            ArrayNode array = ApiClient.JSON.createArrayNode();
            for (int row = 0; row < model.getRowCount(); row++) {
                if (element.isObject()) {
                    ObjectNode item = array.addObject();
                    for (int column = 0; column < keys.size(); column++) {
                        item.set(keys.get(column), arrayValue(model.getValueAt(row, column),
                                types.get(column), row, headers[column]));
                    }
                } else {
                    array.add(arrayValue(model.getValueAt(row, 0), element, row, headers[0]));
                }
            }
            return array.toString();
        });
    }

    private static JsonNode arrayValue(Object raw, JsonNode sample, int row, String header) {
        String text = raw == null ? "" : raw.toString().trim();
        if (text.isEmpty()) throw new IllegalArgumentException((row + 1) + "행 " + header + "을(를) 입력하세요.");
        if (sample.isNumber()) {
            try {
                return sample.isIntegralNumber() && !header.equals("금액")
                        ? ApiClient.JSON.getNodeFactory().numberNode(Integer.parseInt(text))
                        : ApiClient.JSON.getNodeFactory().numberNode(new BigDecimal(text));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException((row + 1) + "행 " + header + "은 숫자여야 합니다.", e);
            }
        }
        return ApiClient.JSON.getNodeFactory().textNode(text);
    }

    private static String columnLabel(String key) {
        return switch (key) {
            case "foodId" -> "메뉴 번호";
            case "quantity" -> "수량";
            case "description" -> "설명";
            case "amount" -> "금액";
            default -> key;
        };
    }
}
