package cse.hms.server.application;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.communication.CommunicationAPI;
import cse.hms.server.communication.Session;
import cse.hms.server.log.LogAPI;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.protocol.ProtocolRequest;
import cse.hms.server.protocol.ProtocolResponse;
import cse.hms.server.queue.QueueAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.scheduler.SchedulerAPI;
import java.io.IOException;
import java.nio.file.Path;

/** 각 패키지의 API를 소유하고 서로의 의존성을 주입한다. */
class ApplicationManager {
    private final ResourceAPI resources;
    private final LogAPI logs;
    private final PermissionAPI permissions;
    private final CommandAPI commands;
    private final ProtocolAPI protocol;
    private final QueueAPI queue;
    private final CommunicationAPI communication;
    private final SchedulerAPI scheduler;
    private final Dispatcher dispatcher;

    ApplicationManager() throws IOException {
        this(new ResourceAPI(), new LogAPI());
    }

    ApplicationManager(Path dataDir, Path keyDir, Path envFile, Path logFile) throws IOException {
        this(new ResourceAPI(dataDir, keyDir, envFile), new LogAPI(logFile));
    }

    private ApplicationManager(ResourceAPI resources, LogAPI logs) {
        this.resources = resources;
        this.logs = logs;
        this.permissions = new PermissionAPI();
        this.commands = new CommandAPI(resources, permissions, logs);
        this.protocol = new ProtocolAPI();
        this.queue = new QueueAPI();
        this.communication = new CommunicationAPI();
        this.scheduler = new SchedulerAPI(resources, logs);
        this.dispatcher = new Dispatcher(commands, resources, protocol);
    }

    ResultCode start(int port) {
        ResultCode commResult = communication.start(port, this::onMessage);
        if (commResult != ResultCode.SUCCESS) {
            return commResult;
        }
        return scheduler.start();
    }

    ResultCode stop() {
        ResultCode schedulerResult = scheduler.stop();
        ResultCode commResult = communication.stop();
        ResultCode queueResult = queue.close();
        if (schedulerResult != ResultCode.SUCCESS) return schedulerResult;
        if (commResult != ResultCode.SUCCESS) return commResult;
        return queueResult;
    }

    int localPort() {
        return communication.localPort();
    }

    ResourceAPI resources() { return resources; }
    LogAPI logs() { return logs; }
    PermissionAPI permissions() { return permissions; }
    CommandAPI commands() { return commands; }
    ProtocolAPI protocol() { return protocol; }
    QueueAPI queue() { return queue; }
    CommunicationAPI communication() { return communication; }
    SchedulerAPI scheduler() { return scheduler; }

    String onMessage(Session session, String json) {
        ResultRecord<ProtocolRequest> parsed = protocol.parse(json);
        if (!parsed.isSuccess()) {
            return protocol.build(new ProtocolResponse(0, "", parsed.code())).object();
        }
        ProtocolRequest request = parsed.object();
        if (session != null && (session.token() == null || session.token().isBlank())
                && request.token() != null && !request.token().isBlank()) {
            session.setToken(request.token());
        }
        ResultRecord<?> result = queue.run(() -> {
            ResultRecord<?> r = dispatcher.dispatch(request.path(), request.data(), session);
            @SuppressWarnings({"unchecked", "rawtypes"})
            ResultRecord cast = (ResultRecord) r;
            return cast;
        });
        ProtocolResponse response = new ProtocolResponse(request.requestId(), request.path(),
                result.code(), result.object());
        ResultRecord<String> built = protocol.build(response);
        return built.isSuccess() ? built.object() : protocol.build(new ProtocolResponse(
                request.requestId(), request.path(), built.code())).object();
    }
}
