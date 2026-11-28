package cse.hms.server.communication;

import cse.hms.server.ResultCode;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class CommunicationAPITest {
    private CommunicationAPI communication;

    @AfterEach
    void tearDown() {
        if (communication != null) {
            communication.stop();
        }
    }

    @Test
    void startRejectsDoubleStartAndInvalidPort() {
        // 준비
        communication = new CommunicationAPI();

        // 실행, 검증
        assertEquals(ResultCode.INVALID_REQUEST,
                communication.start(-1, (s, line) -> line));
        assertEquals(ResultCode.INVALID_REQUEST,
                communication.start(0, null));
        assertEquals(ResultCode.SUCCESS, communication.start(0, (s, line) -> line));
        assertEquals(ResultCode.CONFLICT, communication.start(0, (s, line) -> line));
    }

    @Test
    void stopIsSafeOnFreshInstance() {
        // 준비
        communication = new CommunicationAPI();

        // 실행, 검증
        assertEquals(ResultCode.SUCCESS, communication.stop());
    }

    @Test
    void echoesSingleLineJsonPerConnection() throws Exception {
        // 준비
        communication = new CommunicationAPI();
        assertEquals(ResultCode.SUCCESS,
                communication.start(0, (session, line) -> line.toUpperCase()));

        // 실행
        String response;
        try (Socket socket = clientSocket();
                BufferedReader in = reader(socket);
                BufferedWriter out = writer(socket)) {
            out.write("hello");
            out.newLine();
            out.flush();
            response = in.readLine();
        }

        // 검증
        assertEquals("HELLO", response);
    }

    @Test
    void deliversDistinctSessionPerConnectionAndRetainsTokenAcrossMessages() throws Exception {
        // 준비
        communication = new CommunicationAPI();
        List<Session> observed = new ArrayList<>();
        CountDownLatch seenTwoSessions = new CountDownLatch(2);
        assertEquals(ResultCode.SUCCESS, communication.start(0, (session, line) -> {
            synchronized (observed) {
                if (!observed.contains(session)) {
                    observed.add(session);
                    seenTwoSessions.countDown();
                }
            }
            if (line.startsWith("set:")) {
                session.setToken(line.substring(4));
                return "ok";
            }
            if (line.equals("get")) {
                return session.token() == null ? "null" : session.token();
            }
            if (line.equals("clear")) {
                session.clearToken();
                return "cleared";
            }
            return "echo:" + line;
        }));

        // 실행
        String tokenFirst;
        String tokenAfterClear;
        try (Socket a = clientSocket();
                BufferedReader inA = reader(a);
                BufferedWriter outA = writer(a)) {
            send(outA, "set:abc");
            assertEquals("ok", inA.readLine());
            send(outA, "get");
            tokenFirst = inA.readLine();
            send(outA, "clear");
            assertEquals("cleared", inA.readLine());
            send(outA, "get");
            tokenAfterClear = inA.readLine();
        }

        String otherConnectionToken;
        try (Socket b = clientSocket();
                BufferedReader inB = reader(b);
                BufferedWriter outB = writer(b)) {
            send(outB, "get");
            otherConnectionToken = inB.readLine();
        }

        // 검증
        assertEquals("abc", tokenFirst);
        assertEquals("null", tokenAfterClear);
        assertEquals("null", otherConnectionToken,
                "새 연결은 독립된 세션을 가진다");
        assertTrue(seenTwoSessions.await(2, TimeUnit.SECONDS));
        synchronized (observed) {
            assertEquals(2, observed.size());
            assertNotNull(observed.get(0).remoteAddress());
        }
    }

    @Test
    void handlerReturningNullIsNotWrittenToClient() throws Exception {
        // 준비
        communication = new CommunicationAPI();
        assertEquals(ResultCode.SUCCESS, communication.start(0, (session, line) -> {
            if (line.equals("silent")) {
                return null;
            }
            return "echo";
        }));

        // 실행: silent → 응답 없음, speak → "echo" 한 줄만 돌아와야 한다
        String first;
        boolean secondReadTimedOut = false;
        try (Socket socket = clientSocket()) {
            socket.setSoTimeout(500);
            BufferedReader in = reader(socket);
            BufferedWriter out = writer(socket);
            send(out, "silent");
            send(out, "speak");
            first = in.readLine();
            try {
                in.readLine();
            } catch (java.net.SocketTimeoutException e) {
                secondReadTimedOut = true;
            }
        }

        // 검증
        assertEquals("echo", first);
        assertTrue(secondReadTimedOut, "두 번째 응답은 서버에서 skip 되어야 한다");
    }

    private Socket clientSocket() throws IOException {
        return new Socket("127.0.0.1", communication.localPort());
    }

    private BufferedReader reader(Socket socket) throws IOException {
        return new BufferedReader(new InputStreamReader(socket.getInputStream(),
                StandardCharsets.UTF_8));
    }

    private BufferedWriter writer(Socket socket) throws IOException {
        return new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(),
                StandardCharsets.UTF_8));
    }

    private void send(BufferedWriter out, String line) throws IOException {
        out.write(line);
        out.newLine();
        out.flush();
    }
}
