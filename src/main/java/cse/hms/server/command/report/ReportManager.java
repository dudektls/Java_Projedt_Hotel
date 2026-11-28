package cse.hms.server.command.report;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.bills.BillRead;
import cse.hms.server.resource.bills.BillType;
import cse.hms.server.resource.food.FoodRead;
import cse.hms.server.resource.food.OrderRead;
import cse.hms.server.resource.food.ServiceType;
import cse.hms.server.resource.reservation.ReservationRead;
import cse.hms.server.resource.reservation.ReservationStatus;
import cse.hms.server.resource.room.RoomRead;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** 리포트 집계 비즈니스 로직. Command는 이 매니저의 메서드만 호출한다. */
class ReportManager {
    private final ResourceAPI resources;

    ReportManager(ResourceAPI resources) {
        this.resources = Objects.requireNonNull(resources);
    }

    private ResultCode validate(ReportRange range) {
        if (range == null || range.from() == null || range.to() == null) {
            return ResultCode.INVALID_REQUEST;
        }
        if (range.from().isAfter(range.to())) {
            return ResultCode.INVALID_RANGE;
        }
        return ResultCode.SUCCESS;
    }

    ResultRecord<OccupancyReport> occupancy(ReportRange range) {
        ResultCode valid = validate(range);
        if (valid != ResultCode.SUCCESS) {
            return new ResultRecord<>(valid);
        }
        ResultRecord<List<RoomRead>> roomsResult = resources.getRoomapi().saves();
        ResultRecord<List<ReservationRead>> reservationsResult =
                resources.getReservationapi().saves();
        if (!roomsResult.isSuccess()) return new ResultRecord<>(roomsResult.code());
        if (!reservationsResult.isSuccess()) return new ResultRecord<>(reservationsResult.code());
        int totalRooms = roomsResult.object().size();
        List<OccupancyReport.OccupancyDay> days = new ArrayList<>();
        double rateSum = 0.0;
        int dayCount = 0;
        for (LocalDate date = range.from(); !date.isAfter(range.to()); date = date.plusDays(1)) {
            int occupied = countReservations(reservationsResult.object(), date, true);
            double rate = totalRooms == 0 ? 0.0 : (double) occupied / totalRooms;
            days.add(new OccupancyReport.OccupancyDay(date, occupied, rate));
            rateSum += rate;
            dayCount++;
        }
        double average = dayCount == 0 ? 0.0 : rateSum / dayCount;
        return new ResultRecord<>(new OccupancyReport(range.from(), range.to(),
                totalRooms, average, days));
    }

    ResultRecord<ForecastReport> occupancyForecast(ReportRange range) {
        ResultCode valid = validate(range);
        if (valid != ResultCode.SUCCESS) {
            return new ResultRecord<>(valid);
        }
        ResultRecord<List<RoomRead>> roomsResult = resources.getRoomapi().saves();
        ResultRecord<List<ReservationRead>> reservationsResult =
                resources.getReservationapi().saves();
        if (!roomsResult.isSuccess()) return new ResultRecord<>(roomsResult.code());
        if (!reservationsResult.isSuccess()) return new ResultRecord<>(reservationsResult.code());
        int totalRooms = roomsResult.object().size();
        List<ForecastReport.ForecastDay> days = new ArrayList<>();
        double rateSum = 0.0;
        int dayCount = 0;
        for (LocalDate date = range.from(); !date.isAfter(range.to()); date = date.plusDays(1)) {
            int reserved = countReservations(reservationsResult.object(), date, false);
            double rate = totalRooms == 0 ? 0.0 : (double) reserved / totalRooms;
            days.add(new ForecastReport.ForecastDay(date, reserved, rate));
            rateSum += rate;
            dayCount++;
        }
        double average = dayCount == 0 ? 0.0 : rateSum / dayCount;
        return new ResultRecord<>(new ForecastReport(range.from(), range.to(),
                totalRooms, average, days));
    }

    private int countReservations(List<ReservationRead> list, LocalDate date, boolean actual) {
        int count = 0;
        for (ReservationRead r : list) {
            LocalDate start = actual ? dateOf(r.checkIn()) : dateOf(r.expectedCheckIn());
            LocalDate end = actual ? dateOf(r.checkOut()) : dateOf(r.expectedCheckOut());
            if (start == null || end == null) {
                continue;
            }
            boolean matchesStatus = actual
                    ? (r.reservationStatus() == ReservationStatus.CHECKED_IN
                            || r.reservationStatus() == ReservationStatus.CHECKED_OUT)
                    : r.reservationStatus() == ReservationStatus.RESERVED;
            if (!matchesStatus) {
                continue;
            }
            if (!date.isBefore(start) && date.isBefore(end)) {
                count++;
            }
        }
        return count;
    }

    private LocalDate dateOf(java.time.LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.toLocalDate();
    }

    ResultRecord<ExceptionReport> exception(ReportRange range) {
        ResultCode valid = validate(range);
        if (valid != ResultCode.SUCCESS) {
            return new ResultRecord<>(valid);
        }
        ResultRecord<List<RoomRead>> roomsResult = resources.getRoomapi().saves();
        ResultRecord<List<FoodRead>> foodsResult = resources.getFoodapi().saves();
        if (!roomsResult.isSuccess()) return new ResultRecord<>(roomsResult.code());
        if (!foodsResult.isSuccess()) return new ResultRecord<>(foodsResult.code());
        List<ExceptionReport.ExceptionItem> items = new ArrayList<>();
        for (RoomRead room : roomsResult.object()) {
            if (room.rateChangeReason() != null && !room.rateChangeReason().isBlank()
                    && room.defaultRate() != null && !room.defaultRate().equals(room.rate())) {
                items.add(new ExceptionReport.ExceptionItem("ROOM_RATE",
                        Integer.toString(room.roomNumber()),
                        room.defaultRate(), room.rate(), room.rateChangeReason()));
            }
        }
        for (FoodRead food : foodsResult.object()) {
            if (food.priceChangeReason() != null && !food.priceChangeReason().isBlank()
                    && food.defaultPrice() != null && !food.defaultPrice().equals(food.price())) {
                items.add(new ExceptionReport.ExceptionItem("MENU_PRICE",
                        food.name(), food.defaultPrice(), food.price(),
                        food.priceChangeReason()));
            }
        }
        return new ResultRecord<>(new ExceptionReport(items));
    }

    ResultRecord<RoomRevenueReport> revenueRoom(ReportRange range) {
        ResultCode valid = validate(range);
        if (valid != ResultCode.SUCCESS) {
            return new ResultRecord<>(valid);
        }
        ResultRecord<List<BillRead>> billsResult = resources.getBillsapi().saves();
        if (!billsResult.isSuccess()) return new ResultRecord<>(billsResult.code());
        Map<LocalDate, BigDecimal> byDate = initDateMap(range);
        BigDecimal total = BigDecimal.ZERO;
        for (BillRead bill : billsResult.object()) {
            if (bill.billType() != BillType.CHECKOUT || bill.createdAt() == null) continue;
            LocalDate date = bill.createdAt().toLocalDate();
            if (date.isBefore(range.from()) || date.isAfter(range.to())) continue;
            BigDecimal paid = bill.paidAmount() == null ? BigDecimal.ZERO : bill.paidAmount();
            byDate.merge(date, paid, BigDecimal::add);
            total = total.add(paid);
        }
        List<RoomRevenueReport.RevenueDay> days = new ArrayList<>();
        for (Map.Entry<LocalDate, BigDecimal> entry : byDate.entrySet()) {
            days.add(new RoomRevenueReport.RevenueDay(entry.getKey(), entry.getValue()));
        }
        return new ResultRecord<>(new RoomRevenueReport(range.from(), range.to(), total, days));
    }

    ResultRecord<FoodRevenueReport> revenueFood(ReportRange range) {
        ResultCode valid = validate(range);
        if (valid != ResultCode.SUCCESS) {
            return new ResultRecord<>(valid);
        }
        ResultRecord<List<BillRead>> billsResult = resources.getBillsapi().saves();
        ResultRecord<List<OrderRead>> ordersResult = resources.getFoodapi().saveOrders();
        if (!billsResult.isSuccess()) return new ResultRecord<>(billsResult.code());
        if (!ordersResult.isSuccess()) return new ResultRecord<>(ordersResult.code());
        Map<Integer, ServiceType> orderChannel = new LinkedHashMap<>();
        for (OrderRead order : ordersResult.object()) {
            orderChannel.put(order.id(), order.serviceType());
        }
        Map<String, BigDecimal> byChannel = new LinkedHashMap<>();
        byChannel.put(ServiceType.RESTAURANT.name(), BigDecimal.ZERO);
        byChannel.put(ServiceType.ROOM_SERVICE.name(), BigDecimal.ZERO);
        BigDecimal total = BigDecimal.ZERO;
        for (BillRead bill : billsResult.object()) {
            if (bill.billType() != BillType.MEAL || bill.createdAt() == null) continue;
            LocalDate date = bill.createdAt().toLocalDate();
            if (date.isBefore(range.from()) || date.isAfter(range.to())) continue;
            BigDecimal paid = bill.paidAmount() == null ? BigDecimal.ZERO : bill.paidAmount();
            ServiceType channel = resolveChannel(bill, orderChannel);
            String key = channel == null ? ServiceType.RESTAURANT.name() : channel.name();
            byChannel.merge(key, paid, BigDecimal::add);
            total = total.add(paid);
        }
        return new ResultRecord<>(new FoodRevenueReport(range.from(), range.to(), total,
                Collections.unmodifiableMap(byChannel)));
    }

    private ServiceType resolveChannel(BillRead bill, Map<Integer, ServiceType> orderChannel) {
        for (Integer orderId : bill.foodOrderIds()) {
            ServiceType channel = orderChannel.get(orderId);
            if (channel != null) return channel;
        }
        return null;
    }

    private Map<LocalDate, BigDecimal> initDateMap(ReportRange range) {
        Map<LocalDate, BigDecimal> map = new LinkedHashMap<>();
        for (LocalDate date = range.from(); !date.isAfter(range.to()); date = date.plusDays(1)) {
            map.put(date, BigDecimal.ZERO);
        }
        return map;
    }
}
