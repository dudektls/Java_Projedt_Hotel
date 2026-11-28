package cse.hms.client;

public final class ErrorMapper {
    private ErrorMapper() { }
    public static ResultCode map(String error, int code) {
        if (error == null || error.isBlank()) return code >= 200 && code < 300 ? ResultCode.SUCCESS : ResultCode.INTERNAL_ERROR;
        try { return ResultCode.valueOf(error); } catch (IllegalArgumentException ignored) { }
        return ResultCode.INTERNAL_ERROR;
    }
}
