/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.policy;

import cse.hms.server.ResultCode;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 7.
 */
class PolicyPackageTest {

    @Test
    void defaultValuesAndType() {
        PolicyAPI api = new PolicyAPI();
        assertEquals(new PolicyRead(LocalTime.of(18, 0), LocalTime.of(11, 0),
                LocalTime.of(18, 0), 1, null), api.read());
        assertEquals(PolicyRead.class, api.type());
    }

    @Test
    void updateRecordsSeoulModificationTime() {
        PolicyAPI api = new PolicyAPI();
        PolicyRead requested = new PolicyRead(LocalTime.of(19, 0),
                LocalTime.of(12, 0), LocalTime.of(20, 0), 2,
                LocalDateTime.of(2020, 1, 1, 0, 0));
        LocalDateTime before = LocalDateTime.now(ZoneId.of("Asia/Seoul"));

        assertEquals(ResultCode.SUCCESS, api.update(requested));

        LocalDateTime after = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
        PolicyRead actual = api.read();
        assertEquals(requested.autoCancelTime(), actual.autoCancelTime());
        assertEquals(requested.lateCheckOutTime(), actual.lateCheckOutTime());
        assertEquals(requested.guaranteedPaymentTime(), actual.guaranteedPaymentTime());
        assertEquals(2, actual.lateCheckOutExtraNights());
        assertTrue(!actual.modifiedAt().isBefore(before));
        assertTrue(!actual.modifiedAt().isAfter(after));
    }

    @Test
    void loadPreservesSavedValuesAndTimestamp() {
        PolicyAPI api = new PolicyAPI();
        PolicyRead saved = new PolicyRead(LocalTime.of(20, 0),
                LocalTime.of(10, 30), LocalTime.of(17, 0), 3,
                LocalDateTime.of(2025, 5, 1, 14, 30));

        assertEquals(ResultCode.SUCCESS, api.load(saved));
        assertEquals(saved, api.read());
    }

    @Test
    void nullTimesAreAllowed() {
        PolicyAPI api = new PolicyAPI();
        PolicyRead disabled = new PolicyRead(null, null, null, 0, null);

        assertEquals(ResultCode.SUCCESS, api.load(disabled));
        assertEquals(disabled, api.read());
        assertEquals(ResultCode.SUCCESS,
                api.update(new PolicyRead(null, LocalTime.NOON, null, 1, null)));
        assertNull(api.read().autoCancelTime());
        assertEquals(LocalTime.NOON, api.read().lateCheckOutTime());
        assertNull(api.read().guaranteedPaymentTime());
        assertTrue(api.read().modifiedAt() != null);
    }

    @Test
    void negativeExtraNightsDoNotChangePolicy() {
        PolicyAPI api = new PolicyAPI();
        PolicyRead original = api.read();
        PolicyRead invalid = new PolicyRead(LocalTime.NOON, LocalTime.NOON,
                LocalTime.NOON, -1, LocalDateTime.of(2025, 1, 1, 0, 0));

        assertEquals(ResultCode.INVALID_RANGE, api.update(invalid));
        assertEquals(original, api.read());
        assertEquals(ResultCode.INVALID_RANGE, api.load(invalid));
        assertEquals(original, api.read());
    }
}