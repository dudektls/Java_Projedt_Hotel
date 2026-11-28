package cse.hms.client;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FormEditorsTest {
    @Test
    void koreanStatusSelectionSendsTheEnumCode() throws Exception {
        // 준비
        AtomicReference<String> selected = new AtomicReference<>();

        // 실행
        SwingUtilities.invokeAndWait(() -> {
            FormEditors.Editor editor = FormEditors.create("reservation.create",
                    "reservationStatus", ApiClient.JSON.getNodeFactory().textNode("RESERVED"), false);
            JComboBox<?> box = assertInstanceOf(JComboBox.class, editor.component());
            assertEquals("예약 취소", box.getItemAt(4).toString());
            assertEquals("RESERVED", editor.value());
            box.setSelectedIndex(4);
            selected.set(editor.value());
        });

        // 검증
        assertEquals("CANCELED", selected.get());
        assertTrue(FormEditors.choices("food.order.create", "paymentType").stream()
                .noneMatch(choice -> choice.code().equals("PREPAID")));
        assertTrue(FormEditors.choices("bill.create", "paymentType").stream()
                .anyMatch(choice -> choice.code().equals("PREPAID")
                        && choice.label().equals("선결제")));
    }

    @Test
    void arrayRowsBecomeTypedJson() throws Exception {
        // 준비
        JsonNode sample = ApiClient.JSON.readTree("[{\"foodId\":901,\"quantity\":2}]");
        AtomicReference<String> result = new AtomicReference<>();

        // 실행
        SwingUtilities.invokeAndWait(() -> {
            FormEditors.Editor editor = FormEditors.create("food.order.create", "items", sample, false);
            JPanel panel = assertInstanceOf(JPanel.class, editor.component());
            JTable table = assertInstanceOf(JTable.class,
                    assertInstanceOf(JScrollPane.class, panel.getComponent(0)).getViewport().getView());
            JButton add = assertInstanceOf(JButton.class,
                    assertInstanceOf(JPanel.class, panel.getComponent(1)).getComponent(0));
            add.doClick();
            table.setValueAt("901", 0, 0);
            table.setValueAt("3", 0, 1);
            result.set(editor.value());
        });

        // 검증
        JsonNode items = ApiClient.JSON.readTree(result.get());
        assertEquals(901, items.get(0).path("foodId").asInt());
        assertEquals(3, items.get(0).path("quantity").asInt());
        assertTrue(items.get(0).path("quantity").isIntegralNumber());
    }

    @Test
    void dateAndIntegerFieldsUseTypedControls() throws Exception {
        // 준비·실행·검증
        SwingUtilities.invokeAndWait(() -> {
            FormEditors.Editor date = FormEditors.create("report.occupancy", "from",
                    ApiClient.JSON.getNodeFactory().textNode("2026-11-01"), false);
            FormEditors.Editor count = FormEditors.create("reservation.create", "guestsNumber",
                    ApiClient.JSON.getNodeFactory().numberNode(2), false);
            assertInstanceOf(JSpinner.class, date.component());
            assertInstanceOf(JSpinner.class, count.component());
            LocalDate.parse(date.value());
            assertEquals("2", count.value());
        });
    }
}
