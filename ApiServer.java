import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.List;

public class ApiServer {

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/api/cars", exchange -> {
            if (exchange.getRequestMethod().equals("GET")) {
                String query = exchange.getRequestURI().getQuery();

                String brand = null;
                Double maxPrice = null;
                Integer minYear = null;

                if (query != null) {
                    String[] params = query.split("&");
                    for (String p : params) {
                        String[] pair = p.split("=");
                        if (pair.length == 2) {
                            if (pair[0].equals("brand")) brand = pair[1];
                            if (pair[0].equals("maxPrice")) maxPrice = Double.parseDouble(pair[1]);
                            if (pair[0].equals("minYear")) minYear = Integer.parseInt(pair[1]);
                        }
                    }
                }

                List<String> cars = DBModule.getCarsByFilter(brand, maxPrice, minYear);

                String json = "[";
                for (int i = 0; i < cars.size(); i++) {
                    json = json + "\"" + cars.get(i) + "\"";
                    if (i < cars.size() - 1) {
                        json = json + ",";
                    }
                }
                json = json + "]";

                sendResponse(exchange, 200, json);
            } else {
                sendResponse(exchange, 405, "{\"error\":\"Только GET запросы\"}");
            }
        });

        server.createContext("/api/order", exchange -> {
            if (exchange.getRequestMethod().equals("POST")) {

                BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody()));
                String body = reader.readLine(); // Читаем одну строку (для теста хватит)

                String firstName = "", lastName = "", patronymic = "", phone = "", email = "";
                int carId = 0;

                if (body != null) {
                    String[] params = body.split("&");
                    for (String p : params) {
                        String[] pair = p.split("=");
                        if (pair.length == 2) {
                            if (pair[0].equals("firstName")) firstName = java.net.URLDecoder.decode(pair[1], "UTF-8");
                            if (pair[0].equals("lastName")) lastName = java.net.URLDecoder.decode(pair[1], "UTF-8");
                            if (pair[0].equals("patronymic")) patronymic = java.net.URLDecoder.decode(pair[1], "UTF-8");
                            if (pair[0].equals("phone")) phone = java.net.URLDecoder.decode(pair[1], "UTF-8");
                            if (pair[0].equals("email")) email = java.net.URLDecoder.decode(pair[1], "UTF-8");
                            if (pair[0].equals("carId")) carId = Integer.parseInt(pair[1]);
                        }
                    }
                }

                boolean success = DBModule.createOrderWithClient(firstName, lastName, patronymic, phone, email, carId);

                if (success) {
                    sendResponse(exchange, 200, "{\"message\":\"Заявка создана\"}");
                } else {
                    sendResponse(exchange, 500, "{\"error\":\"Ошибка создания заявки\"}");
                }
            } else {
                sendResponse(exchange, 405, "{\"error\":\"Только POST запросы\"}");
            }
        });

        server.start();
        System.out.println("Сервер запущен на порту 8080!");
        System.out.println("Проверка: http://localhost:8080/api/cars?brand=Toyota");
    }

    private static void sendResponse(HttpExchange exchange, int code, String text) {
        try {
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*"); // Чтобы сайт мог делать запросы
            byte[] bytes = text.getBytes("UTF-8");
            exchange.sendResponseHeaders(code, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        } catch (Exception e) {
            System.out.println("Ошибка отправки ответа: " + e.getMessage());
        }
    }
}