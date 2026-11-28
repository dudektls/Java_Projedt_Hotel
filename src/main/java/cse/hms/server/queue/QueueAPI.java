package cse.hms.server.queue;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.util.concurrent.Future;
import java.util.function.Supplier;

/** 외부 패키지가 명령 트랜잭션을 맡기는 진입점. */
public class QueueAPI {
    private final QueueManager manager;

    public QueueAPI() {
        manager = new QueueManager();
    }

    public <T> Future<T> submit(Supplier<T> task) {
        return manager.submit(task);
    }

    public <T> ResultRecord<T> run(Supplier<ResultRecord<T>> task) {
        return manager.run(task);
    }

    public ResultCode close() {
        return manager.close();
    }
}
