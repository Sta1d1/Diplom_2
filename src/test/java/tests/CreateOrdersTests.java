package tests;

import handles.CrudOrders;
import handles.CrudUser;
import handles.LoginUser;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Date;
import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CreateOrdersTests {
    String userLogin;
    String userPassword;
    String userEmail;
    String token;
    CrudUser crudUser;
    LoginUser loginUser;
    CrudOrders crudOrders;
    static String[] validIngredients;

    @BeforeEach
    public void setUp() {
        long stamp = new Date().getTime();
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
        userLogin = "TestLogin" + stamp;
        userPassword = "TestPass" + stamp;
        userEmail = "test" + stamp + "@yandex.ru";

        crudUser = new CrudUser();
        loginUser = new LoginUser();
        crudOrders = new CrudOrders();

        // Получаем список ингредиентов один раз, если он еще не получен
        if (validIngredients == null) {
            Response response = crudOrders.getIngredients();
            List<String> ids = response.path("data._id");
            validIngredients = new String[]{ids.get(0), ids.get(1)};
        }

        // Регистрация пользователя перед тестом
        Response registerResponse = crudUser.registerUser(userLogin, userPassword, userEmail);
        token = registerResponse.path("accessToken");
    }

    static Stream<Arguments> orderCreationCases() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
        CrudOrders crudOrders = new CrudOrders();
        Response response = crudOrders.getIngredients();
        List<String> ids = response.path("data._id");
        String ingredient1 = ids.get(0);
        String ingredient2 = ids.get(1);

        return Stream.of(
                // Сценарии: ингредиенты есть, ингредиентов нет, неверный хеш
                Arguments.of(new String[]{ingredient1, ingredient2}, 200, true),
                Arguments.of(new String[]{}, 400, false),
                Arguments.of(new String[]{"61c0c5a71d1f82001bda4651_invalid"}, 500, false)
        );
    }

    @ParameterizedTest(name = "Ингредиенты: {0}, Ожидаемый статус: {1}")
    @MethodSource("orderCreationCases")
    @DisplayName("Создание заказа с авторизацией")
    public void createOrderWithAuth(String[] ingredients, int expectedStatus, boolean expectedSuccess) {
        // Авторизация
        Response loginResponse = loginUser.loginUser(userEmail, userPassword);
        String accessToken = loginResponse.path("accessToken").toString().replace("Bearer ", "");

        Response response = crudOrders.createOrder(accessToken, ingredients);

        response.then().assertThat().statusCode(expectedStatus);
        
        if (expectedStatus == 200) {
            response.then().body("success", equalTo(expectedSuccess))
                    .body("order.number", notNullValue());
        } else if (expectedStatus == 400) {
            response.then().body("success", equalTo(false))
                    .body("message", equalTo("Ingredient ids must be provided"));
        }
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    public void createOrderWithoutAuth() {
        // Используем валидные ингредиенты
        String[] ingredients = validIngredients;
        
        Response response = crudOrders.createOrder("", ingredients);

        // Согласно документации/логике, заказ без авторизации создавать можно, 
        // но он не будет привязан к пользователю. Обычно это 200 OK.
        response.then().assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @AfterEach
    public void afterTest() {
        if (token == null) return;
        String cleanToken = token.replace("Bearer ", "");
        crudUser.deleteUser(cleanToken);
    }
}
