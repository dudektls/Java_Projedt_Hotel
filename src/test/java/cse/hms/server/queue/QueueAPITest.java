package cse.hms.server.queue;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class QueueAPITest {

    @Test
    void runPropagatesResultRecord() {
        // 준비
        QueueAPI queue = new QueueAPI();

        // 실행
        ResultRecord<Integer> ok = queue.run(() -> new ResultRecord<>(7));
        ResultRecord<Integer> fail = queue.run(() -> new ResultRecord<>(ResultCode.NOT_FOUND));

        // 검증
        assertEquals(ResultCode.SUCCESS, ok.code());
        assertEquals(7, ok.object());
        assertEquals(ResultCode.NOT_FOUND, fail.code());

        queue.close();
    }

    @Test
    void submitExecutesTasksInFifoOrderOnSingleThread() throws Exception {
        // 준비
        QueueAPI queue = new QueueAPI();
        List<Integer> completionOrder = new ArrayList<>();
        List<Long> threadIds = new ArrayList<>();
        CountDownLatch gate = new CountDownLatch(1);

        // 실행: 첫 작업은 gate가 열릴 때까지 대기 → 뒤따르는 작업들이 큐에 쌓인다
        List<Future<?>> futures = new ArrayList<>();
        futures.add(queue.submit(() -> {
            await(gate);
            synchronized (completionOrder) { completionOrder.add(0); }
            threadIds.add(Thread.currentThread().getId());
            return null;
        }));
        for (int i = 1; i <= 5; i++) {
            final int index = i;
            futures.add(queue.submit(() -> {
                synchronized (completionOrder) { completionOrder.add(index); }
                threadIds.add(Thread.currentThread().getId());
                return null;
            }));
        }
        gate.countDown();
        for (Future<?> future : futures) {
            future.get(2, TimeUnit.SECONDS);
        }

        // 검증
        assertEquals(List.of(0, 1, 2, 3, 4, 5), completionOrder);
        assertEquals(1, threadIds.stream().distinct().count(),
                "모든 트랜잭션은 단일 스레드에서 실행되어야 한다");

        queue.close();
    }

    @Test
    void runReturnsInternalErrorWhenTaskThrows() {
        // 준비
        QueueAPI queue = new QueueAPI();

        // 실행
        ResultRecord<Object> result = queue.run(() -> {
            throw new RuntimeException("boom");
        });

        // 검증
        assertEquals(ResultCode.INTERNAL_ERROR, result.code());

        queue.close();
    }

    @Test
    void closeShutsDownAndIsIdempotent() {
        // 준비
        QueueAPI queue = new QueueAPI();
        queue.run(() -> new ResultRecord<>(1));

        // 실행
        ResultCode first = queue.close();

        // 검증: 중복 close 호출은 예외를 던지지 않는다
        assertEquals(ResultCode.SUCCESS, first);
        assertTrue(queue.close() == ResultCode.SUCCESS
                || queue.close() == ResultCode.INTERNAL_ERROR);
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
