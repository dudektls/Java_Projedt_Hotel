package cse.hms.client;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class ResultPresentationTest {
    @Test
    void singleCustomerAndSearchListBecomeReadableRows() throws Exception {
        JsonNode customer = ApiClient.JSON.readTree("""
                {"id":7,"lastName":"Kim","name":"Tom","phoneNumber":"010-1234"}
                """);
        List<JsonNode> single = ResultPresentation.rows(customer);
        List<JsonNode> search = ResultPresentation.rows(
                ApiClient.JSON.readTree("[" + customer + "]"));
        assertEquals(1, single.size());
        assertEquals(1, search.size());

        DefaultTableModel table = ResultPresentation.table("customer.read", single);
        assertEquals("고객 번호", table.getColumnName(0));
        assertEquals("성", table.getColumnName(1));
        assertEquals("Tom", table.getValueAt(0, 2));
        assertEquals("전화번호", table.getColumnName(3));
    }

    @Test
    void statusAndBooleanValuesAreShownInKorean() throws Exception {
        JsonNode reservation = ApiClient.JSON.readTree("""
                {"reservationId":3,"reservationStatus":"CHECKED_IN","paymentStatus":"UNPAID"}
                """);
        DefaultTableModel table = ResultPresentation.table("reservation.read",
                ResultPresentation.rows(reservation));
        assertEquals("예약 번호", table.getColumnName(0));
        assertEquals("체크인 완료", table.getValueAt(0, 1));
        assertEquals("미결제", table.getValueAt(0, 2));
        assertEquals("비어 있음", HotelText.value("occupied",
                ApiClient.JSON.getNodeFactory().booleanNode(false)));
        assertEquals("TOM", HotelText.value("name",
                ApiClient.JSON.getNodeFactory().textNode("TOM")));
        assertEquals("CREDIT", HotelText.value("name",
                ApiClient.JSON.getNodeFactory().textNode("CREDIT")));
    }

    @Test
    void searchAndIdentifierLabelsDescribeTheRequestedValue() {
        assertEquals("전화번호", HotelText.field("customer.search.phone", "value"));
        assertEquals("성", HotelText.field("employee.search.lastName", "value"));
        assertEquals("객실 호수", HotelText.field("room.search.number", "id"));
        assertEquals("예약 번호", HotelText.field("bill.create.checkout", "id"));
    }
}
