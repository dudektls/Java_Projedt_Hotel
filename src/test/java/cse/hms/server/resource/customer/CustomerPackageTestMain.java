/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.customer;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 9.
 */
class CustomerPackageTest {

    @Test
    void createReadAndRejectDuplicatePhone() {
        CustomerAPI api = new CustomerAPI(10);
        CustomerCreateRecord mina = customer("Kim", "010-1111", "Busan", "Mina");

        assertEquals(ResultCode.SUCCESS, api.create(mina));
        assertEquals(new CustomerRead("Kim", "010-1111", "Busan", "Mina", 10),
                success(api.read(10)));
        assertEquals(ResultCode.DUPLICATE,
                api.create(customer("Lee", "010-1111", "Seoul", "Jisu")));
        assertEquals(ResultCode.SUCCESS,
                api.create(customer("Lee", "010-2222", "Seoul", "Jisu")));
        assertEquals(11, success(api.read(11)).id());
    }

    @Test
    void updateMaintainsSearchIndexesAndRejectsConflictsWithoutChangingData() {
        CustomerAPI api = new CustomerAPI(5);
        assertEquals(ResultCode.SUCCESS, api.create(customer("Kim", "010-1111", "Busan", "Mina")));
        assertEquals(ResultCode.SUCCESS, api.create(customer("Lee", "010-2222", "Seoul", "Jisu")));

        assertEquals(ResultCode.DUPLICATE,
                api.update(5, customer("Park", "010-2222", "Daegu", "Mina")));
        assertEquals("010-1111", success(api.read(5)).phoneNumber());

        CustomerRead updated = new CustomerRead("Park", "010-3333", "Daegu", "Mina", 5);
        assertEquals(ResultCode.SUCCESS,
                api.update(5, customer("Park", "010-3333", "Daegu", "Mina")));
        assertEquals(updated, success(api.read(5)));
        assertEquals(ResultCode.NOT_FOUND, api.searchLastName("Kim").code());
        assertEquals(List.of(updated), success(api.searchLastName("Park")));
        assertEquals(ResultCode.NOT_FOUND, api.searchPhoneNumber("010-1111").code());
        assertEquals(updated, success(api.searchPhoneNumber("010-3333")));
        assertEquals(ResultCode.SUCCESS,
                api.create(customer("Choi", "010-1111", "Incheon", "Ara")));
    }

    @Test
    void searchLastNameReturnsAllMatchesRegardlessOfMapOrder() {
        CustomerAPI api = new CustomerAPI();
        assertEquals(ResultCode.SUCCESS, api.create(customer("Kim", "010-1111", "Busan", "Mina")));
        assertEquals(ResultCode.SUCCESS, api.create(customer("Kim", "010-2222", "Seoul", "Jisu")));

        List<CustomerRead> matches = success(api.searchLastName("Kim"));
        assertEquals(2, matches.size());
        assertTrue(matches.contains(success(api.read(0))));
        assertTrue(matches.contains(success(api.read(1))));
        assertEquals(ResultCode.NOT_FOUND, api.searchLastName("Lee").code());
        assertEquals(ResultCode.INVALID_REQUEST, api.searchPhoneNumber(null).code());
    }

    @Test
    void deleteClearsIndexesAndAllowsPhoneReuse() {
        CustomerAPI api = new CustomerAPI(3);
        assertEquals(ResultCode.SUCCESS, api.create(customer("Kim", "010-1111", "Busan", "Mina")));

        assertEquals(ResultCode.SUCCESS, api.delete(3));
        assertEquals(ResultCode.NOT_FOUND, api.read(3).code());
        assertEquals(ResultCode.NOT_FOUND, api.searchLastName("Kim").code());
        assertEquals(ResultCode.NOT_FOUND, api.searchPhoneNumber("010-1111").code());
        assertEquals(ResultCode.NOT_FOUND, api.delete(3));
        assertEquals(ResultCode.SUCCESS, api.create(customer("Lee", "010-1111", "Seoul", "Jisu")));
        assertEquals(4, success(api.read(4)).id());
    }

    @Test
    void saveLoadAndNextId() {
        CustomerAPI original = new CustomerAPI(40);
        assertEquals(ResultCode.SUCCESS, original.create(customer("Kim", "010-1111", "Busan", "Mina")));
        CustomerRead saved = success(original.read(40));
        assertEquals(List.of(saved), success(original.saves()));
        assertEquals(CustomerRead.class, original.type());

        CustomerAPI restored = new CustomerAPI();
        assertEquals(ResultCode.SUCCESS, restored.load(saved));
        assertEquals(saved, success(restored.read(40)));
        assertEquals(ResultCode.DUPLICATE,
                restored.load(new CustomerRead("Lee", "010-2222", "Seoul", "Jisu", 40)));
        assertEquals(ResultCode.DUPLICATE,
                restored.load(new CustomerRead("Lee", "010-1111", "Seoul", "Jisu", 41)));
        assertEquals(ResultCode.SUCCESS,
                restored.create(customer("Lee", "010-2222", "Seoul", "Jisu")));
        assertEquals(41, success(restored.read(41)).id());
        assertEquals(2, success(restored.saves()).size());
    }

    @Test
    void invalidInputAndUnknownIdsReturnCodes() {
        CustomerAPI api = new CustomerAPI();
        assertEquals(ResultCode.INVALID_REQUEST, api.create(null));
        assertEquals(ResultCode.INVALID_REQUEST, api.load(null));
        assertEquals(ResultCode.INVALID_REQUEST, api.update(99, null));
        assertEquals(ResultCode.INVALID_REQUEST,
                api.create(customer(null, "010-1111", "Busan", "Mina")));
        assertEquals(ResultCode.INVALID_REQUEST,
                api.create(customer("Kim", null, "Busan", "Mina")));
        assertEquals(ResultCode.INVALID_REQUEST,
                api.load(new CustomerRead("Kim", "010-1111", null, "Mina", 7)));
        assertEquals(ResultCode.NOT_FOUND,
                api.update(99, customer("Kim", "010-1111", "Busan", "Mina")));
        assertEquals(ResultCode.NOT_FOUND, api.read(99).code());
        assertNull(api.read(99).object());
        assertEquals(ResultCode.NOT_FOUND, api.delete(99));
        assertTrue(success(api.saves()).isEmpty());
    }

    private static CustomerCreateRecord customer(
            String lastName, String phoneNumber, String address, String name) {
        return new CustomerCreateRecord(lastName, phoneNumber, address, name);
    }

    private static <T> T success(ResultRecord<T> result) {
        assertEquals(ResultCode.SUCCESS, result.code());
        return result.object();
    }
}