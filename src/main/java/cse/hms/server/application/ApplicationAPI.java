package cse.hms.server.application;

import cse.hms.server.ResultCode;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.communication.CommunicationAPI;
import cse.hms.server.log.LogAPI;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.queue.QueueAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.scheduler.SchedulerAPI;
import java.io.IOException;
import java.nio.file.Path;

/** 모든 패키지의 의존성을 조립하고 서버 수명주기를 관리한다. */
public class ApplicationAPI {
    private final ApplicationManager manager;

    public ApplicationAPI() throws IOException {
        manager = new ApplicationManager();
    }

    public ApplicationAPI(Path dataDir, Path keyDir, Path envFile, Path logFile) throws IOException {
        manager = new ApplicationManager(dataDir, keyDir, envFile, logFile);
    }

    public ResultCode start(int port) {
        return manager.start(port);
    }

    public ResultCode stop() {
        return manager.stop();
    }

    public int localPort() {
        return manager.localPort();
    }

    public ResourceAPI getResourceapi() { return manager.resources(); }
    public LogAPI getLogapi() { return manager.logs(); }
    public PermissionAPI getPermissionapi() { return manager.permissions(); }
    public CommandAPI getCommandapi() { return manager.commands(); }
    public ProtocolAPI getProtocolapi() { return manager.protocol(); }
    public QueueAPI getQueueapi() { return manager.queue(); }
    public CommunicationAPI getCommunicationapi() { return manager.communication(); }
    public SchedulerAPI getSchedulerapi() { return manager.scheduler(); }
}
