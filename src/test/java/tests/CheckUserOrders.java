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

import java.util.Date;
import java.util.List;

import static org.hamcrest.Matchers.*;

public class CheckUserOrders {
    String userLogin;
    String userPassword;
    String userEmail;
    String token;
    CrudUser crudUser;
    LoginUser loginUser;
    CrudOrders crudOrders;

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

        // Регистрация
        Response registerResponse = crudUser.registerUser(userLogin, userPassword, userEmail);
        token = registerResponse.path("accessToken");

        // Создаем хотя бы один заказ для пользователя
        Response ingredientsResponse = crudOrders.getIngredients();
        List<String> ids = ingredientsResponse.path("data._id");
        String[] ingredients = new String[]{ids.get(0)};
        
        String accessToken = token.replace("Bearer ", "");
        crudOrders.createOrder(accessToken, ingredients);
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    public void getOrdersWithAuth() {
        String accessToken = token.replace("Bearer ", "");
        Response response = crudOrders.getUserOrders(accessToken);

        response.then().assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue())
                .body("orders.size()", greaterThan(0));
    }

    @Test
    @DisplayName("Получение заказов неавторизованного пользователя")
    public void getOrdersWithoutAuth() {
        Response response = crudOrders.getUserOrders("");

        response.then().assertThat()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @AfterEach
    public void afterTest() {
        if (token == null) return;
        String cleanToken = token.replace("Bearer ", "");
        crudUser.deleteUser(cleanToken);
    }
}
