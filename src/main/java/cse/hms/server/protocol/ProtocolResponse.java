package cse.hms.server.protocol;

import cse.hms.server.ResultCode;

/** 서버가 반환하는 공통 응답 봉투. */
public record ProtocolResponse(
        long requestId,
        String path,
        ResultCode code,
        Object data,
        String message
) {
    public ProtocolResponse(long requestId, String path, ResultCode code) {
        this(requestId, path, code, null, null);
    }

    public ProtocolResponse(long requestId, String path, ResultCode code, Object data) {
        this(requestId, path, code, data, null);
    }
}
