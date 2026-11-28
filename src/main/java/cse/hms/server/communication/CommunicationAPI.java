package cse.hms.server.communication;

import cse.hms.server.ResultCode;

/** JSON 수신·송신과 연결별 세션 저장을 담당하는 진입점. */
public class CommunicationAPI {
    private final CommunicationManager manager;

    public CommunicationAPI() {
        manager = new CommunicationManager();
    }

    public ResultCode start(int port, MessageHandler handler) {
        return manager.start(port, handler);
    }

    public ResultCode stop() {
        return manager.stop();
    }

    public int localPort() {
        return manager.localPort();
    }
}
