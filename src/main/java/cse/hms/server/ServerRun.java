package cse.hms.server;

import cse.hms.server.application.ApplicationAPI;
import cse.hms.server.resource.employee.EmployeeAPI;
import cse.hms.server.resource.employee.EmployeeCreateRecord;
import java.io.IOException;

/**
 *
 * @author namgyumo
 */
public class ServerRun {
    private static final int DEFAULT_PORT = 7070;

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        ApplicationAPI app = new ApplicationAPI();
        seedInitialManager(app.getResourceapi().getEmployeeapi());
        ResultCode result = app.start(port);
        if (result != ResultCode.SUCCESS) {
            System.err.println("서버 시작 실패: " + result);
            System.exit(1);
            return;
        }
        System.out.println("서버가 포트 " + app.localPort() + "에서 수신 대기 중");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            app.stop();
            try {
                app.getResourceapi().save();
            } catch (IOException ignored) {
            }
        }, "hms-shutdown"));
        synchronized (ServerRun.class) {
            try {
                ServerRun.class.wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void seedInitialManager(EmployeeAPI employees) {
        if (employees.getNextId() != 0) {
            return;
        }
        ResultCode created = employees.create(new EmployeeCreateRecord(
                "admin1234", "admin", "Admin", "Administrator", true));
        if (created == ResultCode.SUCCESS) {
            System.out.println("초기 매니저 계정 생성: loginId=admin / password=admin1234");
        } else {
            System.err.println("초기 매니저 계정 생성 실패: " + created);
        }
    }
}
