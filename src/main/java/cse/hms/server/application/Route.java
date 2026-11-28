package cse.hms.server.application;

import com.fasterxml.jackson.databind.JsonNode;
import cse.hms.server.ResultRecord;
import cse.hms.server.communication.Session;

/** 하나의 요청 경로를 처리하는 함수. */
@FunctionalInterface
interface Route {
    ResultRecord<?> handle(JsonNode data, Session session);
}
