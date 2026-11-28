package cse.hms.server.communication;

import cse.hms.server.ResultCode;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** 서버 소켓과 연결별 작업자 스레드를 관리한다. */
class CommunicationManager {
    private final ExecutorService workers;
    private ServerSocket server;
    private Thread acceptThread;
    private volatile boolean running;

    CommunicationManager() {
        workers = Executors.newCachedThreadPool(runnable -> {
            Thread thread = new Thread(runnable, "hms-conn");
            thread.setDaemon(true);
            return thread;
        });
    }

    synchronized ResultCode start(int port, MessageHandler handler) {
        if (running) {
            return ResultCode.CONFLICT;
        }
        if (handler == null || port < 0 || port > 65535) {
            return ResultCode.INVALID_REQUEST;
        }
        try {
            server = new ServerSocket(port);
        } catch (IOException e) {
            return ResultCode.STORAGE_ERROR;
        }
        running = true;
        acceptThread = new Thread(() -> acceptLoop(handler), "hms-accept");
        acceptThread.setDaemon(true);
        acceptThread.start();
        return ResultCode.SUCCESS;
    }

    private void acceptLoop(MessageHandler handler) {
        while (running) {
            Socket socket;
            try {
                socket = server.accept();
            } catch (IOException e) {
                if (running) {
                    continue;
                }
                return;
            }
            workers.submit(new ConnectionHandler(socket, handler));
        }
    }

    synchronized ResultCode stop() {
        if (!running) {
            return ResultCode.SUCCESS;
        }
        running = false;
        try {
            server.close();
        } catch (IOException ignored) {
        }
        workers.shutdown();
        try {
            if (!workers.awaitTermination(5, TimeUnit.SECONDS)) {
                workers.shutdownNow();
            }
        } catch (InterruptedException e) {
            workers.shutdownNow();
            Thread.currentThread().interrupt();
            return ResultCode.INTERNAL_ERROR;
        }
        return ResultCode.SUCCESS;
    }

    int localPort() {
        return server == null ? -1 : server.getLocalPort();
    }
}
