package cse.hms.server.command.food;

import cse.hms.server.ResultCode;
import cse.hms.server.command.CommandTestFixture;
import cse.hms.server.resource.food.FoodCreateRecord;
import cse.hms.server.resource.food.OrderCreateRecord;
import cse.hms.server.resource.food.OrderItem;
import cse.hms.server.resource.food.OrderStatus;
import cse.hms.server.resource.food.PaymentType;
import cse.hms.server.resource.food.ServiceType;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FoodCommandTest {
    @TempDir Path directory;

    @Test
    void managerMaintainsMenuAndStaffProcessesOrders() throws IOException {
        CommandTestFixture fixture = new CommandTestFixture(directory);
        FoodCreateRecord menu = new FoodCreateRecord("Soup", "Dinner",
                BigDecimal.TEN, BigDecimal.TEN, null, true);
        assertEquals(ResultCode.FORBIDDEN, fixture.commands.execute(fixture.staffToken,
                new CreateFoodCommand(menu)).code());
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.managerToken,
                new CreateFoodCommand(menu)).code());
        assertEquals("Soup", CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new ReadFoodCommand(0))).name());
        assertEquals(1, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new SearchFoodNameCommand("Soup"))).size());

        LocalDateTime serviceAt = LocalDateTime.of(2026, 11, 23, 18, 0);
        OrderCreateRecord reserved = new OrderCreateRecord(List.of(), ServiceType.RESTAURANT,
                null, null, serviceAt, OrderStatus.RESERVED, PaymentType.UNDECIDED,
                BigDecimal.ZERO);
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.staffToken,
                new CreateFoodOrderCommand(reserved)).code());
        assertEquals(OrderStatus.RESERVED, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new ReadFoodOrderCommand(0))).status());

        OrderCreateRecord served = new OrderCreateRecord(List.of(new OrderItem(0, 2)),
                ServiceType.RESTAURANT, null, null, serviceAt,
                OrderStatus.SERVED, PaymentType.CASH, new BigDecimal("20"));
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.staffToken,
                new UpdateFoodOrderCommand(0, served)).code());
        assertEquals(new BigDecimal("20"), CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new ReadFoodOrderCommand(0))).totalAmount());
        assertEquals(ResultCode.CONFLICT, fixture.commands.execute(fixture.staffToken,
                new DeleteFoodOrderCommand(0)).code());

        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.staffToken,
                new CreateFoodOrderCommand(reserved)).code());
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.staffToken,
                new DeleteFoodOrderCommand(1)).code());
        assertEquals(ResultCode.NOT_FOUND, fixture.commands.execute(fixture.staffToken,
                new ReadFoodOrderCommand(1)).code());
    }
}
