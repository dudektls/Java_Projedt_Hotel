package cse.hms.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JSplitPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableColumn;
import javax.swing.plaf.basic.BasicButtonUI;

/** 업무 흐름에 맞춰 고객, 예약, 객실 등을 관리하는 데스크톱 클라이언트. */
public final class HotelApp {
    private static final Color BACKGROUND = new Color(245, 247, 251);
    private static final Color SIDEBAR = new Color(24, 35, 57);
    private static final Color SIDEBAR_ACTIVE = new Color(44, 70, 112);
    private static final Color BLUE = new Color(35, 91, 179);
    private static final Color INK = new Color(30, 41, 59);
    private static final Color MUTED = new Color(99, 112, 132);
    private static final Color LINE = new Color(222, 228, 238);
    private static final Font BODY = new Font("맑은 고딕", Font.PLAIN, 13);
    private static final Font BOLD = new Font("맑은 고딕", Font.BOLD, 13);

    private final JFrame frame = new JFrame("호텔 관리 시스템");
    private final JPanel content = new JPanel(new BorderLayout());
    private final Map<String, JsonNode> operations = new LinkedHashMap<>();
    private final Map<String, JButton> navigationButtons = new HashMap<>();
    private final Map<String, JButton> operationButtons = new HashMap<>();
    private ApiClient client;
    private JPanel page;
    private JPanel operationHost;
    private String activeGroup;
    private String userName = "";
    private String displayName = "";
    private Integer currentEmployeeId;
    private Boolean managerRole;
    private String lastHost = "127.0.0.1";
    private String lastPort = "7070";

    public HotelApp() throws Exception {
        for (JsonNode operation : ApiCatalog.load()) {
            operations.put(operation.path("path").asText(), operation);
        }
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) {
                closeConnection();
                frame.dispose();
            }
        });
        frame.setMinimumSize(new Dimension(1040, 680));
        frame.setSize(1360, 860);
        frame.setLocationRelativeTo(null);
        frame.setContentPane(content);
        showLogin();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                javax.swing.UIManager.setLookAndFeel(
                        javax.swing.UIManager.getSystemLookAndFeelClassName());
                new HotelApp().frame.setVisible(true);
            } catch (Exception error) {
                JOptionPane.showMessageDialog(null, reason(error), "시작 오류",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static JLabel text(String value, int size, Color color, boolean bold) {
        JLabel label = new JLabel(value);
        label.setFont(new Font("맑은 고딕", bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    static final class SolidButton extends JButton {
        SolidButton(String title) {
            super(title);
            setUI(new BasicButtonUI());
            setContentAreaFilled(false);
            setOpaque(false);
            setBorderPainted(false);
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D paint = (Graphics2D) graphics.create();
            paint.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = getBackground();
            paint.setColor(fill);
            paint.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            paint.setColor(fill.equals(Color.WHITE) ? LINE : fill.darker());
            paint.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            paint.dispose();
            super.paintComponent(graphics);
        }
    }

    private static JButton button(String title, boolean primary) {
        JButton button = new SolidButton(title);
        button.setFont(BOLD);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setBackground(primary ? BLUE : Color.WHITE);
        button.setForeground(primary ? Color.WHITE : INK);
        button.setBorder(new EmptyBorder(9, 15, 9, 15));
        return button;
    }

    private static JPanel card() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE, 1, true),
                new EmptyBorder(18, 20, 18, 20)));
        return card;
    }

    private static String reason(Throwable error) {
        while (error.getCause() != null) error = error.getCause();
        return error.getMessage() == null ? error.toString() : error.getMessage();
    }

    private static boolean successful(JsonNode response) {
        return response.path("code").asInt() == 200 && response.path("error").isNull();
    }

    private static String responseMessage(JsonNode response) {
        ResultCode code = ErrorMapper.map(response.path("error").asText(),
                response.path("code").asInt());
        return switch (code) {
            case NOT_FOUND -> "일치하는 결과가 없습니다.";
            case INVALID_REQUEST, INVALID_RANGE -> "입력한 내용을 확인해 주세요.";
            case DUPLICATE -> "이미 등록된 정보입니다.";
            case CONFLICT -> "현재 상태에서 처리할 수 없는 작업입니다.";
            case FORBIDDEN -> "이 작업을 실행할 권한이 없습니다.";
            case UNAUTHENTICATED -> "로그인이 만료되었습니다. 다시 로그인해 주세요.";
            case AUTHENTICATION_FAILED -> "아이디 또는 비밀번호를 확인해 주세요.";
            case STORAGE_ERROR -> "데이터 저장 중 오류가 발생했습니다.";
            default -> response.path("message").asText("요청을 처리하지 못했습니다.");
        };
    }

    private void closeConnection() {
        if (client != null) {
            try { client.close(); } catch (Exception ignored) { }
            client = null;
        }
    }

    private void reset(JComponent view) {
        content.removeAll();
        content.add(view, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private void showLogin() {
        activeGroup = null;
        currentEmployeeId = null;
        displayName = "";
        managerRole = null;
        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(BACKGROUND);
        JPanel loginCard = card();
        loginCard.setPreferredSize(new Dimension(430, 470));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(text("호텔 관리 시스템", 23, INK, true));
        heading.add(Box.createVerticalStrut(5));
        heading.add(text("프런트 데스크 업무를 시작하세요.", 13, MUTED, false));
        loginCard.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        JTextField host = new JTextField(lastHost);
        JTextField port = new JTextField(lastPort);
        JTextField loginId = new JTextField(userName);
        JPasswordField password = new JPasswordField();
        addLoginField(fields, "서버 주소", host);
        addLoginField(fields, "포트", port);
        addLoginField(fields, "로그인 아이디", loginId);
        addLoginField(fields, "비밀번호", password);
        JButton login = button("로그인", true);
        login.setAlignmentX(Component.LEFT_ALIGNMENT);
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
        JLabel status = text(" ", 12, MUTED, false);
        fields.add(Box.createVerticalStrut(8));
        fields.add(login);
        fields.add(Box.createVerticalStrut(8));
        fields.add(status);
        loginCard.add(fields, BorderLayout.CENTER);
        background.add(loginCard);
        reset(background);
        frame.getRootPane().setDefaultButton(login);

        login.addActionListener(event -> {
            final int portNumber;
            try {
                portNumber = Integer.parseInt(port.getText().trim());
                if (portNumber < 1 || portNumber > 65535 || host.getText().isBlank()
                        || loginId.getText().isBlank()) throw new IllegalArgumentException();
            } catch (Exception error) {
                status.setText("주소, 포트, 로그인 아이디를 확인해 주세요.");
                return;
            }
            String hostname = host.getText().trim();
            String username = loginId.getText().trim();
            String secret = new String(password.getPassword());
            login.setEnabled(false);
            status.setText("서버에 연결하는 중...");
            new SwingWorker<JsonNode, Void>() {
                ApiClient candidate;
                @Override protected JsonNode doInBackground() throws Exception {
                    candidate = new ApiClient(hostname, portNumber);
                    ObjectNode data = ApiClient.JSON.createObjectNode()
                            .put("loginId", username).put("password", secret);
                    JsonNode response = candidate.request("auth.login", data).get();
                    if (successful(response)) {
                        JsonNode profile = candidate.request("auth.me", NullNode.instance).get();
                        if (successful(profile)) {
                            currentEmployeeId = profile.path("data").path("id").asInt();
                            managerRole = profile.path("data").path("isManager").asBoolean();
                            displayName = profile.path("data").path("lastName").asText()
                                    + profile.path("data").path("name").asText();
                        }
                    }
                    return response;
                }
                @Override protected void done() {
                    try {
                        JsonNode response = get();
                        if (!successful(response)) {
                            status.setText(responseMessage(response));
                            candidate.close();
                            return;
                        }
                        if (!response.path("data").isTextual()
                                || response.path("data").asText().isBlank()) {
                            throw new IllegalStateException("로그인 응답을 확인할 수 없습니다.");
                        }
                        client = candidate;
                        userName = username;
                        lastHost = hostname;
                        lastPort = Integer.toString(portNumber);
                        password.setText("");
                        showMain();
                    } catch (Exception error) {
                        if (candidate != null) {
                            try { candidate.close(); } catch (Exception ignored) { }
                        }
                        status.setText("연결에 실패했습니다: " + reason(error));
                    } finally {
                        login.setEnabled(true);
                    }
                }
            }.execute();
        });
    }

    private static void addLoginField(JPanel parent, String title, JTextField field) {
        JLabel label = text(title, 12, INK, true);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        field.setFont(BODY);
        parent.add(label);
        parent.add(Box.createVerticalStrut(4));
        parent.add(field);
        parent.add(Box.createVerticalStrut(13));
    }

    private void showMain() {
        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(BACKGROUND);
        shell.add(sidebar(), BorderLayout.WEST);
        page = new JPanel(new BorderLayout());
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(25, 28, 25, 28));
        shell.add(page, BorderLayout.CENTER);
        reset(shell);
        navigateGroup("홈");
    }

    private JPanel sidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(SIDEBAR);
        side.setPreferredSize(new Dimension(216, 0));
        side.setBorder(new EmptyBorder(24, 15, 20, 15));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel brand = text("HOTEL DESK", 17, Color.WHITE, true);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(brand);
        top.add(Box.createVerticalStrut(5));
        JLabel account = text((displayName.isBlank() ? userName : displayName) + "님",
                12, new Color(179, 197, 226), false);
        account.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(account);
        top.add(Box.createVerticalStrut(34));
        navigationButtons.clear();
        for (String group : List.of("홈", "예약·투숙", "객실", "고객", "식음", "청구", "직원", "보고서", "운영 설정")) {
            if (!group.equals("홈") && operations.values().stream()
                    .noneMatch(operation -> HotelText.group(operation.path("path").asText())
                            .equals(group) && visible(operation))) continue;
            JButton navigation = new SolidButton(group);
            navigation.setFont(BOLD);
            navigation.setHorizontalAlignment(SwingConstants.LEFT);
            navigation.setFocusPainted(false);
            navigation.setOpaque(true);
            navigation.setContentAreaFilled(true);
            navigation.setBorder(new EmptyBorder(11, 15, 11, 15));
            navigation.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            navigation.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            navigation.setAlignmentX(Component.LEFT_ALIGNMENT);
            navigation.addActionListener(event -> navigateGroup(group));
            top.add(navigation);
            top.add(Box.createVerticalStrut(4));
            navigationButtons.put(group, navigation);
        }
        side.add(top, BorderLayout.NORTH);

        JButton logout = new SolidButton("로그아웃");
        logout.setFont(BODY);
        logout.setForeground(Color.WHITE);
        logout.setBackground(SIDEBAR);
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setFocusPainted(false);
        logout.setBorder(new EmptyBorder(10, 15, 10, 15));
        logout.addActionListener(event -> {
            logout.setEnabled(false);
            client.request("auth.logout", NullNode.instance).whenComplete((response, error) ->
                    SwingUtilities.invokeLater(() -> {
                        closeConnection();
                        showLogin();
                    }));
        });
        side.add(logout, BorderLayout.SOUTH);
        return side;
    }

    private void navigateGroup(String group) {
        activeGroup = group;
        navigationButtons.forEach((name, button) -> {
            boolean selected = name.equals(group);
            button.setBackground(selected ? SIDEBAR_ACTIVE : SIDEBAR);
            button.setForeground(selected ? Color.WHITE : new Color(190, 203, 224));
        });
        page.removeAll();
        page.add(pageHeading(group, group.equals("홈")
                ? "오늘의 주요 업무를 바로 시작하세요." : HotelText.groupDescription(group)),
                BorderLayout.NORTH);
        frame.getRootPane().setDefaultButton(null);
        if (group.equals("홈")) {
            page.add(dashboard(), BorderLayout.CENTER);
        } else {
            page.add(groupView(group), BorderLayout.CENTER);
        }
        page.revalidate();
        page.repaint();
    }

    private static JPanel pageHeading(String title, String subtitle) {
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBorder(new EmptyBorder(0, 0, 19, 0));
        JLabel main = text(title, 24, INK, true);
        main.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel detail = text(subtitle, 13, MUTED, false);
        detail.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.add(main);
        heading.add(Box.createVerticalStrut(5));
        heading.add(detail);
        return heading;
    }

    private JComponent dashboard() {
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JPanel shortcuts = card();
        shortcuts.add(text("빠른 업무", 17, INK, true), BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(2, 3, 10, 10));
        grid.setOpaque(false);
        addShortcut(grid, "새 예약", "고객과 객실을 연결해 예약합니다.", "reservation.create");
        addShortcut(grid, "체크인", "예약 번호로 입실을 처리합니다.", "reservation.checkin");
        addShortcut(grid, "체크아웃", "예약 번호로 퇴실을 처리합니다.", "reservation.checkout");
        addShortcut(grid, "고객 찾기", "전화번호로 고객을 찾습니다.", "customer.search.phone");
        addShortcut(grid, "빈 객실 조회", "예약 가능한 객실을 확인합니다.", "room.available");
        addShortcut(grid, "체크아웃 청구", "예약의 청구서를 만듭니다.", "bill.create.checkout");
        shortcuts.add(grid, BorderLayout.CENTER);
        shortcuts.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));
        body.add(shortcuts);
        body.add(Box.createVerticalStrut(18));

        JPanel customerSearch = card();
        customerSearch.add(text("고객 빠른 검색", 17, INK, true), BorderLayout.NORTH);
        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        JComboBox<String> searchType = new JComboBox<>(new String[]{"전화번호", "성", "이름"});
        searchType.setFont(BODY);
        searchType.setPreferredSize(new Dimension(110, 37));
        JTextField query = new JTextField();
        query.setFont(BODY);
        JButton search = button("고객 찾기", true);
        searchRow.add(searchType, BorderLayout.WEST);
        searchRow.add(query, BorderLayout.CENTER);
        searchRow.add(search, BorderLayout.EAST);
        customerSearch.add(searchRow, BorderLayout.CENTER);
        search.addActionListener(event -> {
            String value = query.getText().trim();
            if (value.isEmpty()) {
                query.requestFocusInWindow();
                return;
            }
            String path = switch (searchType.getSelectedIndex()) {
                case 1 -> "customer.search.lastName";
                case 2 -> "customer.search.name";
                default -> "customer.search.phone";
            };
            openOperation(path, Map.of("value", value));
        });
        customerSearch.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        body.add(customerSearch);
        body.add(Box.createVerticalStrut(18));

        JPanel available = card();
        JPanel title = new JPanel(new BorderLayout());
        title.setOpaque(false);
        title.add(text("현재 예약 가능한 객실", 17, INK, true), BorderLayout.WEST);
        JButton refresh = button("새로고침", false);
        title.add(refresh, BorderLayout.EAST);
        available.add(title, BorderLayout.NORTH);
        JTable table = resultTable();
        available.add(new JScrollPane(table), BorderLayout.CENTER);
        JLabel message = text("객실을 불러오는 중...", 12, MUTED, false);
        JButton reserve = button("선택한 객실로 예약", true);
        reserve.setEnabled(false);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(message, BorderLayout.WEST);
        footer.add(reserve, BorderLayout.EAST);
        available.add(footer, BorderLayout.SOUTH);
        available.setPreferredSize(new Dimension(700, 330));
        body.add(available);
        AtomicReference<List<JsonNode>> rooms = new AtomicReference<>(List.of());
        table.getSelectionModel().addListSelectionListener(event ->
                reserve.setEnabled(table.getSelectedRow() >= 0));
        reserve.addActionListener(event -> {
            int selected = table.getSelectedRow();
            if (selected < 0) return;
            JsonNode room = rooms.get().get(table.convertRowIndexToModel(selected));
            openOperation("reservation.create", Map.of("roomId", room.path("id").asText()));
        });
        refresh.addActionListener(event -> loadAvailableRooms(table, message, refresh, rooms));
        loadAvailableRooms(table, message, refresh, rooms);
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BACKGROUND);
        return scroll;
    }

    private void addShortcut(JPanel grid, String title, String detail, String path) {
        JButton shortcut = new SolidButton("<html><b>" + title + "</b><br><span style='font-size:10px'>"
                + detail + "</span></html>");
        shortcut.setFont(BODY);
        shortcut.setHorizontalAlignment(SwingConstants.LEFT);
        shortcut.setBackground(new Color(249, 251, 255));
        shortcut.setForeground(INK);
        shortcut.setFocusPainted(false);
        shortcut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        shortcut.setBorder(new EmptyBorder(10, 14, 10, 14));
        shortcut.addActionListener(event -> openOperation(path, Map.of()));
        grid.add(shortcut);
    }

    private void loadAvailableRooms(JTable table, JLabel message, JButton refresh,
            AtomicReference<List<JsonNode>> rooms) {
        refresh.setEnabled(false);
        message.setText("객실을 불러오는 중...");
        client.request("room.available", NullNode.instance).whenComplete((response, error) ->
                SwingUtilities.invokeLater(() -> {
                    refresh.setEnabled(true);
                    if (error != null) {
                        message.setText("객실을 불러오지 못했습니다: " + reason(error));
                        return;
                    }
                    if (!successful(response)) {
                        message.setText(responseMessage(response));
                        return;
                    }
                    List<JsonNode> result = ResultPresentation.rows(response.path("data"));
                    rooms.set(result);
                    showRows(table, "room.available", result);
                    message.setText(result.isEmpty() ? "현재 예약 가능한 객실이 없습니다."
                            : result.size() + "개 객실을 이용할 수 있습니다.");
                }));
    }

    private JPanel groupView(String group) {
        JPanel wrapper = new JPanel(new BorderLayout(12, 0));
        wrapper.setOpaque(false);
        JPanel rail = card();
        rail.setLayout(new BoxLayout(rail, BoxLayout.Y_AXIS));
        rail.setPreferredSize(new Dimension(215, 0));
        operationButtons.clear();
        List<JsonNode> choices = operations.values().stream()
                .filter(operation -> HotelText.group(operation.path("path").asText()).equals(group)
                        && visible(operation))
                .toList();
        for (JsonNode operation : choices) {
            String path = operation.path("path").asText();
            JButton action = button(operation.path("name").asText(), false);
            action.setHorizontalAlignment(SwingConstants.LEFT);
            action.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
            action.setAlignmentX(Component.LEFT_ALIGNMENT);
            action.addActionListener(event -> showOperation(path, Map.of()));
            rail.add(action);
            rail.add(Box.createVerticalStrut(6));
            operationButtons.put(path, action);
        }
        JScrollPane menuScroll = new JScrollPane(rail);
        menuScroll.setBorder(null);
        menuScroll.setPreferredSize(new Dimension(215, 0));
        wrapper.add(menuScroll, BorderLayout.WEST);
        operationHost = new JPanel(new BorderLayout());
        operationHost.setOpaque(false);
        wrapper.add(operationHost, BorderLayout.CENTER);
        String preferred = switch (group) {
            case "고객" -> "customer.search.phone";
            case "예약·투숙" -> "reservation.read";
            case "객실" -> "room.available";
            case "식음" -> "food.search.name";
            case "청구" -> "bill.searchByReservationId";
            case "직원" -> "employee.search.lastName";
            case "보고서" -> "report.occupancy";
            default -> "policy.read";
        };
        if (!operationButtons.containsKey(preferred) && !choices.isEmpty()) {
            preferred = choices.get(0).path("path").asText();
        }
        if (operationButtons.containsKey(preferred)) showOperation(preferred, Map.of());
        return wrapper;
    }

    private void openOperation(String path, Map<String, String> preset) {
        if (!operations.containsKey(path) || !visible(operations.get(path))) return;
        String group = HotelText.group(path);
        if (!group.equals(activeGroup)) navigateGroup(group);
        showOperation(path, preset);
    }

    private boolean visible(JsonNode operation) {
        return !Boolean.FALSE.equals(managerRole)
                || !operation.path("role").asText().equals("MANAGER");
    }

    private void showOperation(String path, Map<String, String> preset) {
        if (operationHost == null || !operations.containsKey(path)) return;
        operationButtons.forEach((key, action) -> {
            boolean selected = key.equals(path);
            action.setBackground(selected ? new Color(230, 238, 251) : Color.WHITE);
            action.setForeground(selected ? BLUE : INK);
        });
        operationHost.removeAll();
        operationHost.add(operationView(operations.get(path), preset), BorderLayout.CENTER);
        operationHost.revalidate();
        operationHost.repaint();
    }

    private record Field(String key, FormEditors.Editor editor) { }

    private JPanel operationView(JsonNode operation, Map<String, String> preset) {
        String path = operation.path("path").asText();
        JsonNode template = operation.path("template");
        Set<String> optional = new HashSet<>();
        operation.path("optional").forEach(item -> optional.add(item.asText()));
        List<Field> fields = new ArrayList<>();
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        if (template.isObject()) addFields(form, path, template, "", fields, optional, 0);
        if (fields.isEmpty()) {
            GridBagConstraints empty = new GridBagConstraints();
            empty.anchor = GridBagConstraints.WEST;
            form.add(text("입력 없이 실행할 수 있습니다.", 13, MUTED, false), empty);
        }
        Map<String, String> defaults = new HashMap<>(preset);
        if (path.equals("reservation.create") && currentEmployeeId != null) {
            defaults.putIfAbsent("employeeId", currentEmployeeId.toString());
        }
        applyPreset(fields, defaults);
        GridBagConstraints filler = new GridBagConstraints();
        filler.gridy = fields.size() + 1;
        filler.weighty = 1;
        form.add(Box.createVerticalGlue(), filler);

        JPanel input = card();
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(text(operation.path("name").asText(), 18, INK, true), BorderLayout.WEST);
        if (operation.path("role").asText().equals("MANAGER")) {
            heading.add(text("관리자 권한", 11, BLUE, true), BorderLayout.EAST);
        }
        JPanel inputHeading = new JPanel();
        inputHeading.setOpaque(false);
        inputHeading.setLayout(new BoxLayout(inputHeading, BoxLayout.Y_AXIS));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        inputHeading.add(heading);
        if (path.equals("reservation.create") || path.equals("reservation.update")) {
            inputHeading.add(Box.createVerticalStrut(10));
            JPanel lookups = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
            lookups.setOpaque(false);
            JButton chooseCustomer = button("고객 선택", false);
            JButton chooseRoom = button("빈 객실 선택", false);
            chooseCustomer.addActionListener(event -> chooseCustomer(fields, path));
            chooseRoom.addActionListener(event -> chooseRoom(fields, path));
            lookups.add(chooseCustomer);
            lookups.add(chooseRoom);
            lookups.add(text("객실 호수와 객실 번호는 다릅니다. 목록에서 선택하세요.",
                    11, MUTED, false));
            lookups.setAlignmentX(Component.LEFT_ALIGNMENT);
            inputHeading.add(lookups);
        }
        input.add(inputHeading, BorderLayout.NORTH);
        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(Color.WHITE);
        formScroll.getVerticalScrollBar().setUnitIncrement(18);
        input.add(formScroll, BorderLayout.CENTER);
        JButton submit = button(operation.path("name").asText() + " 실행", true);
        JPanel inputFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        inputFooter.setOpaque(false);
        inputFooter.add(submit);
        input.add(inputFooter, BorderLayout.SOUTH);

        JPanel output = card();
        output.add(text("조회·처리 결과", 17, INK, true), BorderLayout.NORTH);
        JTable table = resultTable();
        output.add(new JScrollPane(table), BorderLayout.CENTER);
        JLabel status = text("작업을 실행하면 여기에 결과가 표시됩니다.", 12, MUTED, false);
        JPanel nextActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        nextActions.setOpaque(false);
        JPanel outputFooter = new JPanel(new BorderLayout());
        outputFooter.setOpaque(false);
        outputFooter.add(status, BorderLayout.WEST);
        outputFooter.add(nextActions, BorderLayout.EAST);
        output.add(outputFooter, BorderLayout.SOUTH);
        AtomicReference<List<JsonNode>> currentRows = new AtomicReference<>(List.of());
        table.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) return;
            nextActions.removeAll();
            int selected = table.getSelectedRow();
            if (selected >= 0 && table.convertRowIndexToModel(selected) < currentRows.get().size()) {
                JsonNode row = currentRows.get().get(table.convertRowIndexToModel(selected));
                addRelatedActions(nextActions, path, row);
            }
            nextActions.revalidate();
            nextActions.repaint();
        });

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, input, output);
        split.setBorder(null);
        split.setResizeWeight(0);
        split.setDividerSize(12);
        int inputRows = Math.max(1, (fields.size() + 1) / 2);
        boolean hasListInput = fields.stream().anyMatch(field -> Set.of("items", "lines",
                "foodOrderIds", "value.items", "value.lines", "value.foodOrderIds")
                .contains(field.key()));
        int inputHeight = Math.min(440, 125 + inputRows * 55 + (hasListInput ? 90 : 0));
        SwingUtilities.invokeLater(() -> split.setDividerLocation(inputHeight));
        JPanel view = new JPanel(new BorderLayout());
        view.setOpaque(false);
        view.add(split, BorderLayout.CENTER);
        frame.getRootPane().setDefaultButton(submit);
        submit.addActionListener(event -> {
            try {
                Map<String, String> values = new LinkedHashMap<>();
                fields.forEach(field -> values.put(field.key(), field.editor().value()));
                JsonNode data = RequestDataBuilder.build(template, values, optional);
                if (needsConfirmation(path) && JOptionPane.showConfirmDialog(frame,
                        "이 작업을 실행할까요?", "확인", JOptionPane.YES_NO_OPTION)
                        != JOptionPane.YES_OPTION) return;
                submit.setEnabled(false);
                status.setText("처리 중...");
                client.request(path, data).whenComplete((response, error) ->
                        SwingUtilities.invokeLater(() -> {
                            submit.setEnabled(true);
                            if (error != null) {
                                status.setText("서버 연결을 확인해 주세요: " + reason(error));
                                return;
                            }
                            if (!successful(response)) {
                                table.setModel(ResultPresentation.table(path, List.of()));
                                currentRows.set(List.of());
                                nextActions.removeAll();
                                ResultCode code = ErrorMapper.map(response.path("error").asText(),
                                        response.path("code").asInt());
                                if (path.equals("reservation.checkin") && code == ResultCode.NOT_FOUND) {
                                    explainCheckInNotFound(data, status);
                                } else {
                                    status.setText(responseMessage(response));
                                }
                                if (code == ResultCode.UNAUTHENTICATED) {
                                    closeConnection();
                                    showLogin();
                                }
                                return;
                            }
                            List<JsonNode> rows = ResultPresentation.rows(response.path("data"));
                            currentRows.set(rows);
                            nextActions.removeAll();
                            showRows(table, path, rows);
                            status.setText(ResultPresentation.summary(response.path("data"), rows));
                            if (!rows.isEmpty()) {
                                table.setRowSelectionInterval(0, 0);
                            } else if (path.equals("reservation.checkin")
                                    || path.equals("reservation.checkout")) {
                                related(nextActions, "예약 확인", "reservation.read",
                                        Map.of("id", data.path("id").asText()));
                            }
                            nextActions.revalidate();
                            nextActions.repaint();
                        }));
            } catch (Exception error) {
                status.setText(reason(error));
            }
        });
        if (path.equals("room.available") || path.equals("policy.read")
                || (preset.containsKey("value") && path.contains(".search"))
                || (preset.containsKey("id") && path.endsWith(".read"))) {
            SwingUtilities.invokeLater(submit::doClick);
        }
        return view;
    }

    private void explainCheckInNotFound(JsonNode data, JLabel status) {
        String id = data.path("id").asText();
        client.request("reservation.read", data).whenComplete((reservation, error) ->
                SwingUtilities.invokeLater(() -> {
                    if (error != null) {
                        status.setText("예약 번호 " + id + "을(를) 확인해 주세요.");
                    } else if (successful(reservation)) {
                        String roomId = reservation.path("data").path("roomId").asText();
                        status.setText("예약은 있지만 연결된 객실 번호 " + roomId
                                + "을(를) 찾을 수 없습니다. 예약 정보를 수정해 주세요.");
                    } else {
                        status.setText("예약 번호 " + id + "을(를) 찾을 수 없습니다. 예약 조회에서 확인해 주세요.");
                    }
                }));
    }

    private static boolean needsConfirmation(String path) {
        return path.endsWith(".delete") || path.equals("reservation.checkout");
    }

    private static int addFields(JPanel form, String path, JsonNode template, String prefix,
            List<Field> fields, Set<String> optional, int position) {
        var entries = template.fields();
        while (entries.hasNext()) {
            var entry = entries.next();
            String key = prefix + entry.getKey();
            JsonNode sample = entry.getValue();
            if (sample.isObject()) {
                position = addFields(form, path, sample, key + ".", fields, optional, position);
                continue;
            }
            boolean wide = sample.isArray();
            if (wide && position % 2 != 0) position++;
            FormEditors.Editor editor = FormEditors.create(path, key, sample, optional.contains(key));
            JPanel cell = new JPanel(new BorderLayout(0, 5));
            cell.setOpaque(false);
            cell.add(text(HotelText.field(path, key) + (optional.contains(key) ? " · 선택" : ""),
                    12, INK, true), BorderLayout.NORTH);
            cell.add(editor.component(), BorderLayout.CENTER);
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = position % 2;
            constraints.gridy = position / 2;
            constraints.gridwidth = wide ? 2 : 1;
            constraints.weightx = wide ? 1 : .5;
            constraints.fill = GridBagConstraints.HORIZONTAL;
            constraints.anchor = GridBagConstraints.NORTHWEST;
            constraints.insets = new Insets(7, 4, 9, 16);
            form.add(cell, constraints);
            fields.add(new Field(key, editor));
            position += wide ? 2 : 1;
        }
        return position;
    }

    private static void applyPreset(List<Field> fields, Map<String, String> preset) {
        fields.forEach(field -> {
            String value = preset.get(field.key());
            if (value == null || value.isBlank()) return;
            JComponent component = field.editor().component();
            try {
                if (component instanceof JComboBox<?> combo) {
                    for (int i = 0; i < combo.getItemCount(); i++) {
                        Object item = combo.getItemAt(i);
                        if (item instanceof FormEditors.Choice choice && choice.code().equals(value)) {
                            combo.setSelectedIndex(i);
                            break;
                        }
                    }
                } else if (component instanceof JSpinner spinner) {
                    if (spinner.getModel() instanceof javax.swing.SpinnerNumberModel) {
                        spinner.setValue(Integer.parseInt(value));
                    } else if (spinner.getModel() instanceof javax.swing.SpinnerDateModel) {
                        String pattern = value.length() == 5 ? "HH:mm"
                                : value.length() == 10 ? "yyyy-MM-dd" : "yyyy-MM-dd'T'HH:mm";
                        Date parsed = new SimpleDateFormat(pattern).parse(value);
                        spinner.setValue(parsed);
                    }
                } else if (component instanceof JTextField text) {
                    text.setText(value);
                }
            } catch (IllegalArgumentException | ParseException ignored) {
                // 서버 데이터가 현재 입력기의 범위와 맞지 않으면 빈 입력으로 둔다.
            }
        });
    }

    private void chooseCustomer(List<Field> fields, String path) {
        JPanel picker = new JPanel(new BorderLayout(0, 10));
        picker.setPreferredSize(new Dimension(700, 410));
        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        JComboBox<String> type = new JComboBox<>(new String[]{"전화번호", "성", "이름"});
        JTextField query = new JTextField();
        JButton search = button("검색", true);
        searchBar.add(type, BorderLayout.WEST);
        searchBar.add(query, BorderLayout.CENTER);
        searchBar.add(search, BorderLayout.EAST);
        picker.add(searchBar, BorderLayout.NORTH);
        JTable results = resultTable();
        picker.add(new JScrollPane(results), BorderLayout.CENTER);
        JLabel message = text("고객의 전화번호, 성 또는 이름을 입력하세요.", 12, MUTED, false);
        picker.add(message, BorderLayout.SOUTH);
        AtomicReference<List<JsonNode>> matches = new AtomicReference<>(List.of());
        search.addActionListener(event -> {
            String value = query.getText().trim();
            if (value.isEmpty()) {
                message.setText("검색어를 입력하세요.");
                return;
            }
            String searchPath = switch (type.getSelectedIndex()) {
                case 1 -> "customer.search.lastName";
                case 2 -> "customer.search.name";
                default -> "customer.search.phone";
            };
            search.setEnabled(false);
            message.setText("고객을 찾는 중...");
            client.request(searchPath, ApiClient.JSON.createObjectNode().put("value", value))
                    .whenComplete((response, error) -> SwingUtilities.invokeLater(() -> {
                        search.setEnabled(true);
                        if (error != null) {
                            message.setText("검색하지 못했습니다: " + reason(error));
                            return;
                        }
                        if (!successful(response)) {
                            matches.set(List.of());
                            showRows(results, searchPath, List.of());
                            message.setText(responseMessage(response));
                            return;
                        }
                        List<JsonNode> found = ResultPresentation.rows(response.path("data"));
                        matches.set(found);
                        showRows(results, searchPath, found);
                        message.setText(found.size() + "건을 찾았습니다. 고객을 선택하세요.");
                    }));
        });
        query.addActionListener(event -> search.doClick());
        int decision = JOptionPane.showConfirmDialog(frame, picker, "예약 고객 선택",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        int selected = results.getSelectedRow();
        if (decision == JOptionPane.OK_OPTION && selected >= 0) {
            String key = path.endsWith(".update") ? "value.customerId" : "customerId";
            JsonNode customer = matches.get().get(results.convertRowIndexToModel(selected));
            applyPreset(fields, Map.of(key, customer.path("id").asText()));
        }
    }

    private void chooseRoom(List<Field> fields, String path) {
        JPanel picker = new JPanel(new BorderLayout(0, 10));
        picker.setPreferredSize(new Dimension(700, 410));
        JTable results = resultTable();
        picker.add(new JScrollPane(results), BorderLayout.CENTER);
        JLabel message = text("예약 가능한 객실을 불러오는 중...", 12, MUTED, false);
        picker.add(message, BorderLayout.SOUTH);
        AtomicReference<List<JsonNode>> rooms = new AtomicReference<>(List.of());
        client.request("room.available", NullNode.instance).whenComplete((response, error) ->
                SwingUtilities.invokeLater(() -> {
                    if (error != null) {
                        message.setText("객실을 불러오지 못했습니다: " + reason(error));
                        return;
                    }
                    if (!successful(response)) {
                        message.setText(responseMessage(response));
                        return;
                    }
                    List<JsonNode> found = ResultPresentation.rows(response.path("data"));
                    rooms.set(found);
                    showRows(results, "room.available", found);
                    message.setText(found.isEmpty() ? "예약 가능한 객실이 없습니다."
                            : "객실 호수를 확인하고 한 행을 선택하세요.");
                }));
        int decision = JOptionPane.showConfirmDialog(frame, picker, "예약 객실 선택",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        int selected = results.getSelectedRow();
        if (decision == JOptionPane.OK_OPTION && selected >= 0) {
            String key = path.endsWith(".update") ? "value.roomId" : "roomId";
            JsonNode room = rooms.get().get(results.convertRowIndexToModel(selected));
            applyPreset(fields, Map.of(key, room.path("id").asText()));
        }
    }

    private static JTable resultTable() {
        JTable table = new JTable();
        table.setFont(BODY);
        table.getTableHeader().setFont(BOLD);
        table.setRowHeight(30);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.getTableHeader().setReorderingAllowed(false);
        table.setShowVerticalLines(false);
        table.setGridColor(LINE);
        return table;
    }

    private static void showRows(JTable table, String path, List<JsonNode> rows) {
        table.setModel(ResultPresentation.table(path, rows));
        table.setAutoResizeMode(table.getColumnCount() <= 7
                ? JTable.AUTO_RESIZE_ALL_COLUMNS : JTable.AUTO_RESIZE_OFF);
        for (int index = 0; index < table.getColumnCount(); index++) {
            TableColumn column = table.getColumnModel().getColumn(index);
            int width = Math.max(115, Math.min(240, column.getHeaderValue().toString().length() * 17));
            column.setPreferredWidth(width);
        }
    }

    private void addRelatedActions(JPanel panel, String path, JsonNode row) {
        String id = row.path("id").asText();
        if (path.startsWith("customer.")) {
            related(panel, "예약 등록", "reservation.create", Map.of("customerId", id));
            related(panel, "고객 수정", "customer.update", updatePreset("customer.update", row));
        } else if (path.startsWith("room.")) {
            related(panel, "예약 등록", "reservation.create", Map.of("roomId", id));
            related(panel, "객실 수정", "room.update", updatePreset("room.update", row));
        } else if (path.startsWith("reservation.")) {
            String reservationId = row.path("reservationId").asText();
            if (row.path("reservationStatus").asText().equals("RESERVED")) {
                related(panel, "체크인", "reservation.checkin", Map.of("id", reservationId));
            }
            if (row.path("reservationStatus").asText().equals("CHECKED_IN")) {
                related(panel, "체크아웃", "reservation.checkout", Map.of("id", reservationId));
            }
            related(panel, "예약 수정", "reservation.update", updatePreset("reservation.update", row));
            related(panel, "청구 조회", "bill.searchByReservationId", Map.of("id", reservationId));
        } else if (path.startsWith("bill.")) {
            related(panel, "청구서 조회", "bill.read", Map.of("id", id));
        } else if (path.startsWith("employee.")) {
            related(panel, "직원 조회", "employee.read", Map.of("id", id));
        } else if (path.startsWith("food.order.")) {
            related(panel, "식음 청구", "bill.create.meal", Map.of("id", id));
        } else if (path.startsWith("food.")) {
            related(panel, "메뉴 조회", "food.read", Map.of("id", id));
        }
    }

    private void related(JPanel panel, String title, String path, Map<String, String> preset) {
        JButton action = button(title, false);
        action.addActionListener(event -> openOperation(path, preset));
        panel.add(action);
    }

    private Map<String, String> updatePreset(String path, JsonNode row) {
        Map<String, String> preset = new HashMap<>();
        String id = row.path("id").asText();
        if (path.startsWith("reservation.")) id = row.path("reservationId").asText();
        preset.put("id", id);
        JsonNode value = operations.get(path).path("template").path("value");
        value.fieldNames().forEachRemaining(field -> {
            JsonNode current = row.path(field);
            if (current.isValueNode() && !current.isNull()) {
                preset.put("value." + field, current.asText());
            }
        });
        return preset;
    }
}
