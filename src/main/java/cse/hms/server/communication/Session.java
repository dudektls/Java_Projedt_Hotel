package cse.hms.server.communication;

/** 연결마다 유지되는 세션 사용자. 로그인 응답 뒤 토큰이 저장된다. */
public final class Session {
    private final String remoteAddress;
    private volatile String token;

    Session(String remoteAddress) {
        this.remoteAddress = remoteAddress;
    }

    public String remoteAddress() {
        return remoteAddress;
    }

    public String token() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void clearToken() {
        this.token = null;
    }
}
