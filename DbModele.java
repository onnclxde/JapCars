import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DBModule {

    private static final String URL = "jdbc:postgresql://localhost:5432/japcars_db";
    private static final String USER = "admin_japcars";
    private static final String PASSWORD = Sys-tem.getenv("DB_PASSWORD");

    private static final int MAX_RETRIES = 3;
    private static final int RETRY_DELAY_MS = 2000;

    public static Connection getConnectionWithRetry() throws SQLException {
        SQLException lastError = null;

        for (int attempt = 1; attempt <= MAX_RETRIES; at-tempt++) {
            try {
                Connection conn = DriverManag-er.getConnection(URL, USER, PASSWORD);
                System.out.println("[OK] Подключение установлено (попытка " + attempt + ")");
                return conn;
            } catch (SQLException e) {
                lastError = e;
                System.out.println("[!] Попытка " + attempt + "/" + MAX_RETRIES
                        + " не удалась: " + e.getMessage());
                if (attempt < MAX_RETRIES) {
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new SQLException("Прервано ожидание повтора", ie);
                    }
                }
            }
        }
        throw new SQLException("Не удалось подключиться к БД после "
                + MAX_RETRIES + " попыток", lastError);
    }

    public static List<String> getAvailableCars() {
        List<String> cars = new ArrayList<>();
        String sql = "SELECT car_id, brand, model, price FROM get_cars()";
        try (Connection conn = getConnectionWithRetry();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                cars.add(rs.getInt("car_id") + " | " + rs.getString("brand") + " "
                        + rs.getString("model") + " | " + rs.getDouble("price") + " руб.");
            }
        } catch (SQLException e) {
            printSqlError(e);
        }
        return cars;
    }

    public static boolean createOrder(int clientId, int carId) {
        String sql = "CALL create_order(?, ?)";
        Connection conn = null;
        try {
            conn = getConnectionWithRetry();
            conn.setAutoCommit(false);

            try (CallableStatement cs = conn.prepareCall(sql)) {
                cs.setInt(1, clientId);
                cs.setInt(2, carId);
                cs.execute();
            }
            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("  Транзакция откатана (rollback)");
                } catch (SQLException ex) {
                    System.out.println("  Ошибка отката: " + ex.getMessage());
                }
            }
            printSqlError(e);
            return false;

        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    System.out.println("  Ошибка закрытия соединения: " + ex.getMessage());
                }
            }
        }
    }

    public static int addClient(String firstName, String lastName, String patronymic,
                                String phone, String email) {
        String sql = "INSERT INTO Clients (FirstName, LastName, Patronymic, phone, email) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING ClientID";
        Connection conn = null;
        try {
            conn = getConnectionWithRetry();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, firstName);
                ps.setString(2, lastName);
                ps.setString(3, patronymic);
                ps.setString(4, phone);
                ps.setString(5, email);

                try (ResultSet rs = ps.executeQuery()) {
                    int id = -1;
                    if (rs.next()) {
                        id = rs.getInt("ClientID");
                    }
                    conn.commit();
                    return id;
                }
            }

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("  Транзакция откатана (rollback)");
                } catch (SQLException ex) {
                    System.out.println("  Ошибка отката: " + ex.getMessage());
                }
            }
            printSqlError(e);
            return -1;

        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    System.out.println("  Ошибка закрытия соединения: " + ex.getMessage());
                }
            }
        }
    }

    private static void printSqlError(SQLException e) {
        String state = e.getSQLState();
        if ("23502".equals(state))      Sys-tem.out.println("[ОШИБКА] NOT NULL: " + e.getMessage());
        else if ("23503".equals(state)) Sys-tem.out.println("[ОШИБКА] FOREIGN KEY: " + e.getMessage());
        else if ("23505".equals(state)) Sys-tem.out.println("[ОШИБКА] UNIQUE (дубликат): " + e.getMessage());
        else if ("23514".equals(state)) Sys-tem.out.println("[ОШИБКА] CHECK (неверное значение): " + e.getMessage());
        else if ("42501".equals(state)) Sys-tem.out.println("[ОШИБКА] Недостаточно прав: " + e.getMessage());
        else if (state != null && state.startsWith("08"))
            System.out.println("[ОШИБКА] Соединение с БД: " + e.getMessage());
        else                            Sys-tem.out.println("[ОШИБКА] SQL: " + e.getMessage());
    }

    public static void main(String[] args) {

        System.out.println("1. Подключение к БД (retry)");
        try (Connection conn = getConnectionWithRetry()) {
            System.out.println("  URL: " + conn.getMetaData().getURL());
        } catch (SQLException e) {
            printSqlError(e);
            return;
        }

        System.out.println("\n=2. Авто в наличии (get_cars)");
        for (String s : getAvailableCars()) Sys-tem.out.println("  " + s);

        String uniquePhone = "+7999" + (Sys-tem.currentTimeMillis() % 10000000);

        System.out.println("\n3. Добавление клиента (успех)");
        int clientId = addClient("Иван", "Иванов", "Иванович", uniquePhone, "ivan@mail.ru");
        System.out.println("  ClientID = " + clientId);

        System.out.println("\n4. Создание заявки (успех)");
        boolean ok = createOrder(clientId, 1);
        System.out.println(ok ? "  [OK] Заявка создана" : "  [ОШИБКА] Заявка не создана");

        System.out.println("\n5. Дубликат телефона (ошибка UNIQUE, ожидаем rollback)");
        int dup = addClient("Пётр", "Петров", "Петрович", uniquePhone, "petr@mail.ru");
        System.out.println("  ClientID = " + dup + " (ожидаем -1)");

        System.out.println("\n6. NULL в FirstName (ошибка NOT NULL, ожидаем rollback)");
        int nullClient = addClient(null, "Сидоров", "Сидорович", "+79995555555", "s@mail.ru");
        System.out.println("  ClientID = " + nullClient + " (ожидаем -1)");

        System.out.println("\n7. Проверка: последняя заявка в БД");
        String sql = "SELECT o.OrderID, c.FirstName, c.LastName, o.CarID, o.status " +
                "FROM OrderRequests o JOIN Clients c ON o.ClientID = c.ClientID " +
                "ORDER BY o.OrderID DESC LIMIT 1";
        try (Connection conn = getConnectionWithRetry();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                System.out.println("  OrderID=" + rs.getInt("OrderID")
                        + " | " + rs.getString("FirstName") + " " + rs.getString("LastName")
                        + " | CarID=" + rs.getInt("CarID")
                        + " | статус=" + rs.getString("status"));
            } else {
                System.out.println("  (заявок нет)");
            }
        } catch (SQLException e) {
            printSqlError(e);
        }
    }
}
