package cse.hms.server.scheduler;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.log.LogAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.bills.BillCreateRecord;
import cse.hms.server.resource.bills.BillLine;
import cse.hms.server.resource.bills.BillType;
import cse.hms.server.resource.bills.PaymentType;
import cse.hms.server.resource.policy.PolicyRead;
import cse.hms.server.resource.reservation.PaymentStatus;
import cse.hms.server.resource.reservation.ReservationCreateRecord;
import cse.hms.server.resource.reservation.ReservationRead;
import cse.hms.server.resource.reservation.ReservationStatus;
import cse.hms.server.resource.room.RoomRead;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** 정책에 명시된 시각에 매일 실행되는 시스템 작업을 관리한다. */
class SchedulerManager {
    private final ResourceAPI resources;
    private final LogAPI logs;
    private final ScheduledExecutorService executor;
    private volatile boolean running;

    SchedulerManager(ResourceAPI resources, LogAPI logs) {
        this.resources = Objects.requireNonNull(resources);
        this.logs = Objects.requireNonNull(logs);
        this.executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "hms-scheduler");
            thread.setDaemon(true);
            return thread;
        });
    }

    synchronized ResultCode start() {
        if (running) {
            return ResultCode.CONFLICT;
        }
        running = true;
        scheduleDaily(() -> policy().autoCancelTime(), this::runAutoCancel);
        scheduleDaily(() -> policy().guaranteedPaymentTime(), this::runGuaranteedMustPay);
        scheduleDaily(() -> policy().lateCheckOutTime(), this::runLateCheckout);
        return ResultCode.SUCCESS;
    }

    synchronized ResultCode stop() {
        if (!running) {
            return ResultCode.SUCCESS;
        }
        running = false;
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
            return ResultCode.SUCCESS;
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
            return ResultCode.INTERNAL_ERROR;
        }
    }

    private PolicyRead policy() {
        return resources.getPolicyapi().read();
    }

    private ScheduledFuture<?> scheduleDaily(java.util.function.Supplier<LocalTime> timeSource,
            Runnable task) {
        long initialDelay = delayUntil(timeSource.get());
        return executor.schedule(new Runnable() {
            @Override public void run() {
                try {
                    task.run();
                } catch (RuntimeException ignored) {
                }
                if (running) {
                    executor.schedule(this, delayUntil(timeSource.get()), TimeUnit.MILLISECONDS);
                }
            }
        }, initialDelay, TimeUnit.MILLISECONDS);
    }

    private long delayUntil(LocalTime target) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next = LocalDateTime.of(now.toLocalDate(), target);
        if (!next.isAfter(now)) {
            next = next.plusDays(1);
        }
        return Math.max(0L, Duration.between(now, next).toMillis());
    }

    /** 비보장 예약 자동 취소. */
    ResultCode runAutoCancel() {
        ResultRecord<List<ReservationRead>> all = resources.getReservationapi().saves();
        if (!all.isSuccess()) {
            return logResult("AutoCancel", all.code());
        }
        LocalDate today = LocalDate.now();
        int affected = 0;
        for (ReservationRead reservation : all.object()) {
            if (reservation.reservationStatus() != ReservationStatus.RESERVED
                    || reservation.creditNumber() != null
                    || reservation.expectedCheckIn() == null
                    || reservation.expectedCheckIn().toLocalDate().isAfter(today)) {
                continue;
            }
            ResultCode r = resources.getReservationapi().update(reservation.reservationId(),
                    changeStatus(reservation, ReservationStatus.CANCELED, null));
            if (r == ResultCode.SUCCESS) {
                affected++;
                logs.record("AutoCancel", null,
                        Integer.toString(reservation.reservationId()), r);
            } else {
                logs.record("AutoCancel", null,
                        Integer.toString(reservation.reservationId()), r);
            }
        }
        return logResult("AutoCancel", affected > 0 ? ResultCode.SUCCESS : ResultCode.SUCCESS);
    }

    /** 보장 예약 지불 의무 처리. 예약을 취소하고 1박치 영수증을 발행한다. */
    ResultCode runGuaranteedMustPay() {
        ResultRecord<List<ReservationRead>> all = resources.getReservationapi().saves();
        if (!all.isSuccess()) {
            return logResult("GuaranteedMustPay", all.code());
        }
        LocalDate today = LocalDate.now();
        for (ReservationRead reservation : all.object()) {
            if (reservation.reservationStatus() != ReservationStatus.RESERVED
                    || reservation.creditNumber() == null
                    || reservation.expectedCheckIn() == null
                    || reservation.expectedCheckIn().toLocalDate().isAfter(today)) {
                continue;
            }
            ResultRecord<RoomRead> roomResult = resources.getRoomapi().read(reservation.roomId());
            if (!roomResult.isSuccess()) {
                logs.record("GuaranteedMustPay", null,
                        Integer.toString(reservation.reservationId()), roomResult.code());
                continue;
            }
            ResultCode cancelled = resources.getReservationapi().update(reservation.reservationId(),
                    changeStatus(reservation, ReservationStatus.CANCELED, PaymentStatus.UNPAID));
            if (cancelled != ResultCode.SUCCESS) {
                logs.record("GuaranteedMustPay", null,
                        Integer.toString(reservation.reservationId()), cancelled);
                continue;
            }
            BillLine line = new BillLine("객실 " + roomResult.object().roomNumber()
                    + " (no-show, 1박)", reservation.price(), 1);
            BillCreateRecord bill = new BillCreateRecord(BillType.CHECKOUT,
                    reservation.reservationId(), reservation.customerId(), reservation.roomId(),
                    List.of(), List.of(line), PaymentType.UNPAID, BigDecimal.ZERO);
            ResultCode billResult = resources.getBillsapi().create(bill);
            logs.record("GuaranteedMustPay", null,
                    Integer.toString(reservation.reservationId()), billResult);
        }
        return logResult("GuaranteedMustPay", ResultCode.SUCCESS);
    }

    /** 체크아웃 지연 추가 요금 적용. */
    ResultCode runLateCheckout() {
        ResultRecord<List<ReservationRead>> all = resources.getReservationapi().saves();
        if (!all.isSuccess()) {
            return logResult("LateCheckout", all.code());
        }
        PolicyRead p = policy();
        LocalDateTime cutoff = LocalDateTime.of(LocalDate.now(), p.lateCheckOutTime());
        int extraNights = Math.max(1, p.lateCheckOutExtraNights());
        for (ReservationRead reservation : all.object()) {
            if (reservation.reservationStatus() != ReservationStatus.CHECKED_IN
                    || reservation.expectedCheckOut() == null
                    || !reservation.expectedCheckOut().isBefore(cutoff)) {
                continue;
            }
            BigDecimal perNight = perNightRate(reservation);
            BigDecimal extraCharge = perNight.multiply(BigDecimal.valueOf(extraNights));
            BigDecimal newPrice = reservation.price() == null
                    ? extraCharge : reservation.price().add(extraCharge);
            LocalDateTime newExpected = reservation.expectedCheckOut().plusDays(extraNights);
            ResultCode r = resources.getReservationapi().update(reservation.reservationId(),
                    new ReservationCreateRecord(reservation.customerId(),
                            reservation.employeeId(), reservation.roomId(),
                            reservation.guestsNumber(), reservation.creditNumber(),
                            newPrice, reservation.reservationStatus(),
                            reservation.paymentStatus(), reservation.checkIn(),
                            reservation.checkOut(), reservation.expectedCheckIn(), newExpected));
            logs.record("LateCheckout", null,
                    Integer.toString(reservation.reservationId()), r);
        }
        return logResult("LateCheckout", ResultCode.SUCCESS);
    }

    private BigDecimal perNightRate(ReservationRead reservation) {
        if (reservation.price() == null || reservation.expectedCheckIn() == null
                || reservation.expectedCheckOut() == null) {
            return BigDecimal.ZERO;
        }
        long nights = Math.max(1L, Duration.between(reservation.expectedCheckIn(),
                reservation.expectedCheckOut()).toDays());
        return reservation.price().divide(BigDecimal.valueOf(nights), BigDecimal.ROUND_HALF_UP);
    }

    private ReservationCreateRecord changeStatus(ReservationRead r,
            ReservationStatus status, PaymentStatus paymentOverride) {
        return new ReservationCreateRecord(r.customerId(), r.employeeId(), r.roomId(),
                r.guestsNumber(), r.creditNumber(), r.price(), status,
                paymentOverride == null ? r.paymentStatus() : paymentOverride,
                r.checkIn(), r.checkOut(), r.expectedCheckIn(), r.expectedCheckOut());
    }

    private ResultCode logResult(String task, ResultCode code) {
        logs.record(task, null, "-", code);
        return code;
    }
}
