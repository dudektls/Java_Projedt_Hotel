/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.bills;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class BillsPackageTest {

    @Test
    void billsRejectDuplicateSourcesAndKeepPaidRecords(){
        BillsAPI api = new BillsAPI(4);
        List<BillLine> lines = List.of(new BillLine("Meal", new BigDecimal("20"), 1));
        BillCreateRecord unpaid = new BillCreateRecord(BillType.MEAL, null, null, null,
                List.of(8), lines, PaymentType.UNPAID, BigDecimal.ZERO);
        assertEquals(ResultCode.SUCCESS, api.create(unpaid));
        assertEquals(ResultCode.DUPLICATE, api.create(unpaid));
        assertEquals(ResultCode.SUCCESS, api.delete(4));
        assertEquals(ResultCode.SUCCESS, api.create(unpaid));
        assertEquals(5, success(api.read(5)).id());
        assertEquals(ResultCode.SUCCESS, api.update(5, new BillCreateRecord(BillType.MEAL,
                null, null, null, List.of(8), lines,
                PaymentType.CASH, new BigDecimal("20"))));
        assertEquals(ResultCode.FORBIDDEN, api.delete(5));
        BillRead bill = success(api.read(5));
        assertEquals(0, bill.dueAmount().signum());
        BillsAPI loaded = new BillsAPI();
        assertEquals(ResultCode.SUCCESS, loaded.load(bill));
        assertEquals(6, loaded.getNextId());
        assertTrue(success(loaded.saves()).contains(bill));
    }

    @Test
    void billsRejectOverpaymentAndChangedPaidSource(){
        BillsAPI api = new BillsAPI();
        List<BillLine> lines = List.of(new BillLine("Meal", BigDecimal.TEN, 1));
        BillCreateRecord unpaid = new BillCreateRecord(BillType.MEAL, null, null,
                null, List.of(2), lines, PaymentType.UNPAID, BigDecimal.ZERO);
        assertEquals(ResultCode.INVALID_RANGE, api.create(new BillCreateRecord(BillType.MEAL,
                null, null, null, List.of(2), lines,
                PaymentType.CASH, new BigDecimal("11"))));
        assertEquals(ResultCode.DUPLICATE, api.create(new BillCreateRecord(BillType.MEAL,
                null, null, null, List.of(2, 2), lines,
                PaymentType.UNPAID, BigDecimal.ZERO)));
        assertEquals(ResultCode.SUCCESS, api.create(unpaid));
        assertEquals(ResultCode.SUCCESS, api.update(0, new BillCreateRecord(BillType.MEAL,
                null, null, null, List.of(2), lines,
                PaymentType.CASH, BigDecimal.TEN)));
        assertEquals(ResultCode.CONFLICT, api.update(0, unpaid));
        assertEquals(ResultCode.CONFLICT, api.update(0, new BillCreateRecord(BillType.MEAL,
                null, null, null, List.of(3), lines,
                PaymentType.CASH, BigDecimal.TEN)));
        assertEquals(0, success(api.read(0)).dueAmount().signum());
        assertEquals(ResultCode.FORBIDDEN, api.delete(0));
        assertEquals(ResultCode.DUPLICATE, api.create(unpaid));
    }

    private static <T> T success(ResultRecord<T> result){
        assertEquals(ResultCode.SUCCESS, result.code());
        return result.object();
    }
}
