import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class DBModuleTest {

    //Проверка фильтрации
    @Test
    public void testFilterCars() {
        List<String> cars = DBModule.getCarsByFilter("Toyota", 2000000.0, 2020);
        assertNotNull(cars, "Список не должен быть null");
        assertFalse(cars.isEmpty(), "Список не должен быть пустым (должна найтись хотя бы одна Toyota)");
    }

    //Проверка успешной регистрации клиента
    @Test
    public void testAddClientSuccess() {
        String uniquePhone = "+7999" + (System.currentTimeMillis() % 10000000);
        int clientId = DBModule.addClient("Иван", "Тестов", "Тестович", uniquePhone, "test@mail.ru");

        assertTrue(clientId > 0, "ClientID должен быть больше 0 при успешном создании");
    }

    //Проверка ошибки при пустом имени (NOT NULL)
    @Test
    public void testAddClientNullName() {
        String uniquePhone = "+7998" + (System.currentTimeMillis() % 10000000);
        int clientId = DBModule.addClient(null, "Тестов", "Тестович", uniquePhone, "test@mail.ru");

        assertEquals(-1, clientId, "При пустом имени метод должен вернуть -1 (ошибка)");
    }

    //Проверка успешного создания заявки (интеграция)
    @Test
    public void testCreateOrderSuccess() {
        String uniquePhone = "+7997" + (System.currentTimeMillis() % 10000000);
        boolean result = DBModule.createOrderWithClient("Пётр", "Тестов", "Тестович", uniquePhone, "test@mail.ru", 1);

        assertTrue(result, "Заявка должна успешно создаться при корректных данных");
    }

    //Проверка ошибки при несуществующем ID авто (FOREIGN KEY)
    @Test
    public void testCreateOrderInvalidCar() {
        String uniquePhone = "+7996" + (System.currentTimeMillis() % 10000000);
        boolean result = DBModule.createOrderWithClient("Пётр", "Тестов", "Тестович", uniquePhone, "test@mail.ru", 9999);

        assertFalse(result, "Заявка не должна создаваться для несуществующего ID авто");
    }
}