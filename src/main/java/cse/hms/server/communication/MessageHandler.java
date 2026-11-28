package cse.hms.server.communication;

/** 수신된 JSON 메시지를 처리하고 JSON 응답을 반환한다. */
@FunctionalInterface
public interface MessageHandler {
    String handle(Session session, String requestJson);
}
