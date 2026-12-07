public class IntegrationTest {

    public static void main(String[] args) {
        System.out.println("СТАРТ ТЕСТИРОВАНИЯ ИНТЕГРАЦИИ\n");

        // ТЕСТ 1: Успешное создание заявки
        System.out.println("ТЕСТ 1: Успешное создание заявки (корректные данные)");
        String phone1 = "+7999" + (System.currentTimeMillis() % 10000000);
        boolean result1 = DBModule.createOrderWithClient("Иван", "Тестов", "Тестович", phone1, "test1@mail.ru", 1);
        System.out.println("Ожидалось: true | Получено: " + result1 + "\n");

        // ТЕСТ 2: Ошибка - несуществующий ID авто
        System.out.println("ТЕСТ 2: Ошибка - несуществующий ID авто (9999)");
        String phone2 = "+7998" + (System.currentTimeMillis() % 10000000);
        boolean result2 = DBModule.createOrderWithClient("Пётр", "Тестов", "Тестович", phone2, "test2@mail.ru", 9999);
        System.out.println("Ожидалось: false | Получено: " + result2 + "\n");

        // ТЕСТ 3: Ошибка - пустое имя
        System.out.println("ТЕСТ 3: Ошибка - пустое имя (null)");
        String phone3 = "+7997" + (System.currentTimeMillis() % 10000000);
        boolean result3 = DBModule.createOrderWithClient(null, "Петров", "Петрович", phone3, "test3@mail.ru", 1);
        System.out.println("Ожидалось: false | Получено: " + result3 + "\n");

        // ТЕСТ 4: Ошибка  неверный рейтинг в отзыве
        System.out.println("ТЕСТ 4: Ошибка - неверная оценка в отзыве (6)");
        String phone4 = "+7996" + (System.currentTimeMillis() % 10000000);
        int clientId = DBModule.addClient("Анна", "Смирнова", "Ивановна", phone4, "anna@mail.ru");
        boolean result4 = DBModule.addReview(clientId, "Отличный сервис!", 6); // Оценка 6 недопустима
        System.out.println("Ожидалось: false | Получено: " + result4 + "\n");

        System.out.println("ТЕСТИРОВАНИЕ ЗАВЕРШЕНО");
    }
}