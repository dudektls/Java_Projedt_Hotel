package cse.hms.server.protocol;

import com.fasterxml.jackson.databind.JsonNode;

/** 클라이언트가 보낸 요청의 공통 봉투. */
public record ProtocolRequest(
        long requestId,
        String path,
        String token,
        JsonNode data
) {}
