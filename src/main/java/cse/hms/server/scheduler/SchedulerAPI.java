package cse.hms.server.scheduler;

import cse.hms.server.ResultCode;
import cse.hms.server.log.LogAPI;
import cse.hms.server.resource.ResourceAPI;

/** 서버 시간 기반 자동 작업의 진입점. */
public class SchedulerAPI {
    private final SchedulerManager manager;

    public SchedulerAPI(ResourceAPI resources, LogAPI logs) {
        manager = new SchedulerManager(resources, logs);
    }

    public ResultCode start() {
        return manager.start();
    }

    public ResultCode stop() {
        return manager.stop();
    }

    /** 수동 실행 훅 (테스트 및 즉시 트리거용). */
    public ResultCode runAutoCancel() {
        return manager.runAutoCancel();
    }

    public ResultCode runGuaranteedMustPay() {
        return manager.runGuaranteedMustPay();
    }

    public ResultCode runLateCheckout() {
        return manager.runLateCheckout();
    }
}
