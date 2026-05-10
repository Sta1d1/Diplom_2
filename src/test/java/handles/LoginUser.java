package handles;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class LoginUser {

    @Step("Авторизация пользователя с именем: {name} , паролем: {password}")
    public Response loginUser(String name, String password) {
        Map<String, String> json = new HashMap<>();

        if (name != null) json.put("email", name);
        if (password != null) json.put("password", password);

        Response response = given()
                .header("Content-type", "application/json")
                .body(json)
                .when()
                .post("/api/auth/login");

        return response;
    }
}
