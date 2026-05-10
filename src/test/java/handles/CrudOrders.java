package handles;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class CrudOrders {

    @Step("Получение данных об ингридиентах")
    public Response getIngredients() {
        Response response = given()
                .header("Content-type", "application/json")
                .when()
                .get("/api/ingredients");

        return response;
    }

    @Step("Создание заказа")
    public Response createOrder(String accessToken, String[] ingredients){
        Map<String, String[]> json = new HashMap<>();
        if (ingredients != null) json.put("ingredients", ingredients);

        Response response = given()
                .header("Content-type", "application/json")
                .auth().oauth2(accessToken)
                .body(json)
                .when()
                .post("/api/orders");

        return response;
    }

    @Step("Получение заказов конкретного пользователя")
    public Response getUserOrders(String accessToken) {

        Response response = given()
                .header("Content-type", "application/json")
                .auth().oauth2(accessToken)
                .when()
                .get("/api/orders");

        return response;
    }
}
