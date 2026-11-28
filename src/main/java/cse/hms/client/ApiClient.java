package cse.hms.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public final class ApiClient implements AutoCloseable {
    public static final ObjectMapper JSON = new ObjectMapper();
    private final Socket socket = new Socket();
    private final BufferedWriter writer;
    private final ConcurrentMap<Long, Pending> pending = new ConcurrentHashMap<>();
    private final ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor(r -> { Thread t = new Thread(r, "hms-timeouts"); t.setDaemon(true); return t; });
    private final AtomicLong nextId = new AtomicLong();
    private record Pending(String path, CompletableFuture<JsonNode> future) { }
    public ApiClient(String host, int port) throws IOException {
        socket.connect(new InetSocketAddress(host, port), 5000);
        writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
        Thread reader = new Thread(this::readLoop, "hms-reader"); reader.setDaemon(true); reader.start();
    }
    public CompletableFuture<JsonNode> request(String path, JsonNode data) {
        long id = nextId.incrementAndGet();
        CompletableFuture<JsonNode> future = new CompletableFuture<>();
        Pending item = new Pending(path, future); pending.put(id, item);
        ObjectNode request = JSON.createObjectNode().put("requestId", id).put("path", path);
        request.set("data", data == null ? JSON.nullNode() : data);
        try { synchronized (writer) { writer.write(JSON.writeValueAsString(request)); writer.newLine(); writer.flush(); } }
        catch (IOException e) { pending.remove(id, item); future.completeExceptionally(e); }
        var timeout = timer.schedule(() -> { if (pending.remove(id, item)) future.completeExceptionally(new TimeoutException("서버 응답 시간 초과")); }, 15, TimeUnit.SECONDS);
        future.whenComplete((v, e) -> timeout.cancel(false));
        return future;
    }
    private void readLoop() {
        try (BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = input.readLine()) != null) {
                JsonNode response = JSON.readTree(line);
                if (!response.isObject() || !response.path("requestId").canConvertToLong()
                        || !response.path("path").isTextual() || !response.path("code").isIntegralNumber()
                        || !response.has("error") || !(response.path("error").isNull() || response.path("error").isTextual())
                        || !response.has("data") || !response.path("message").isTextual()) {
                    throw new IOException("잘못된 응답 형식");
                }
                long id = response.path("requestId").longValue(); Pending p = pending.remove(id);
                if (p != null) {
                    if (!p.path().equals(response.path("path").asText())) p.future().completeExceptionally(new IOException("응답 경로 불일치"));
                    else p.future().complete(response);
                }
            }
            throw new EOFException("서버 연결이 종료되었습니다.");
        } catch (Exception e) { pending.forEach((id, p) -> p.future().completeExceptionally(e)); pending.clear(); try { close(); } catch (Exception ignored) { } }
    }
    @Override public void close() throws IOException {
        socket.close(); timer.shutdownNow();
        pending.forEach((id, p) -> p.future().completeExceptionally(new IOException("연결이 종료되었습니다."))); pending.clear();
    }
}
