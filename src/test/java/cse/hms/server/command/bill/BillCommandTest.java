package cse.hms.server.command.bill;

import cse.hms.server.ResultCode;
import cse.hms.server.command.CommandTestFixture;
import cse.hms.server.resource.bills.BillType;
import cse.hms.server.resource.bills.BillCreateRecord;
import cse.hms.server.resource.bills.BillLine;
import cse.hms.server.resource.bills.PaymentType;
import cse.hms.server.resource.customer.CustomerCreateRecord;
import cse.hms.server.resource.food.FoodCreateRecord;
import cse.hms.server.resource.food.OrderCreateRecord;
import cse.hms.server.resource.food.OrderItem;
import cse.hms.server.resource.food.OrderStatus;
import cse.hms.server.resource.food.ServiceType;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BillCommandTest {
    @TempDir Path directory;

    private BillCreateRecord unpaidMeal(int orderId) {
        return new BillCreateRecord(BillType.MEAL, null, null, null,
                List.of(orderId), List.of(new BillLine("식사", BigDecimal.TEN, 1)),
                PaymentType.UNPAID, BigDecimal.ZERO);
    }

    @Test
    void directBillChangesRequireManagerAndPaidBillCannotBeDeleted() throws IOException {
        CommandTestFixture fixture = new CommandTestFixture(directory);
        assertEquals(ResultCode.FORBIDDEN, fixture.commands.execute(fixture.staffToken,
                new CreateBillCommand(unpaidMeal(42))).code());
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.managerToken,
                new CreateBillCommand(unpaidMeal(42))).code());
        assertEquals(BigDecimal.TEN, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new ReadBillCommand(0))).dueAmount());

        BillCreateRecord paid = new BillCreateRecord(BillType.MEAL, null, null, null,
                List.of(42), unpaidMeal(42).lines(), PaymentType.CASH, BigDecimal.TEN);
        assertEquals(ResultCode.FORBIDDEN, fixture.commands.execute(fixture.staffToken,
                new UpdateBillCommand(0, paid)).code());
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.managerToken,
                new UpdateBillCommand(0, paid)).code());
        assertEquals(ResultCode.FORBIDDEN, fixture.commands.execute(fixture.managerToken,
                new DeleteBillCommand(0)).code());

        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.managerToken,
                new CreateBillCommand(unpaidMeal(43))).code());
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.managerToken,
                new DeleteBillCommand(1)).code());
    }

    @Test
    void staffCanCreateMealAndCheckoutBillsFromExistingResources() throws IOException {
        CommandTestFixture fixture = new CommandTestFixture(directory);
        assertEquals(ResultCode.SUCCESS, fixture.resources.getFoodapi().create(
                new FoodCreateRecord("Soup", "Dinner", BigDecimal.TEN,
                        BigDecimal.TEN, null, true)));
        assertEquals(ResultCode.SUCCESS, fixture.resources.createFoodOrder(
                new OrderCreateRecord(List.of(new OrderItem(0, 1)), ServiceType.RESTAURANT,
                        null, null, LocalDateTime.of(2026, 11, 23, 18, 0),
                        OrderStatus.SERVED, cse.hms.server.resource.food.PaymentType.CASH,
                        BigDecimal.TEN)));
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.staffToken,
                new CreateMealBillCommand(0)).code());
        assertEquals(BillType.MEAL, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new ReadBillCommand(0))).billType());

        assertEquals(ResultCode.SUCCESS, fixture.resources.getCustomerapi().create(
                new CustomerCreateRecord("Lee", "010-1111", "Busan", "Guest")));
        assertEquals(ResultCode.SUCCESS, fixture.resources.getRoomapi().create(
                CommandTestFixture.room(101)));
        assertEquals(ResultCode.SUCCESS, fixture.resources.getReservationapi().create(
                CommandTestFixture.reservation(0, 0)));
        assertEquals(ResultCode.SUCCESS, fixture.resources.checkIn(0));
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.staffToken,
                new CreateCheckoutBillCommand(0)).code());
        assertEquals(BillType.CHECKOUT, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new ReadBillCommand(1))).billType());
        assertEquals(1, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new SearchBillsByReservationIdCommand(0))).size());
        assertEquals(1, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new SearchBillsByRoomIdCommand(0))).size());
    }
}
