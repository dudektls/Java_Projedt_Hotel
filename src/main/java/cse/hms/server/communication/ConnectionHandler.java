package cse.hms.server.communication;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** 단일 연결의 수신·송신 루프. 한 줄에 한 JSON 메시지가 흐른다. */
class ConnectionHandler implements Runnable {
    private final Socket socket;
    private final MessageHandler handler;
    private final Session session;

    ConnectionHandler(Socket socket, MessageHandler handler) {
        this.socket = socket;
        this.handler = handler;
        this.session = new Session(socket.getRemoteSocketAddress().toString());
    }

    @Override
    public void run() {
        try (Socket sock = socket;
                BufferedReader in = new BufferedReader(new InputStreamReader(
                        sock.getInputStream(), StandardCharsets.UTF_8));
                BufferedWriter out = new BufferedWriter(new OutputStreamWriter(
                        sock.getOutputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String response = handler.handle(session, line);
                if (response == null) {
                    continue;
                }
                out.write(response);
                out.newLine();
                out.flush();
            }
        } catch (IOException ignored) {
        }
    }
}
