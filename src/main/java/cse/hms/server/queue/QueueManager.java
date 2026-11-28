package cse.hms.server.queue;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/** 명령 트랜잭션을 FIFO 순서로 단일 스레드에서 실행한다. */
class QueueManager {
    private final ExecutorService executor;

    QueueManager() {
        executor = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "hms-queue");
            thread.setDaemon(true);
            return thread;
        });
    }

    <T> Future<T> submit(Supplier<T> task) {
        return executor.submit(task::get);
    }

    <T> ResultRecord<T> run(Supplier<ResultRecord<T>> task) {
        try {
            return executor.submit(task::get).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new ResultRecord<>(ResultCode.INTERNAL_ERROR);
        } catch (Exception e) {
            return new ResultRecord<>(ResultCode.INTERNAL_ERROR);
        }
    }

    ResultCode close() {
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
}
