package handles;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;


public class CrudUser {

    @Step("Регистрация пользователя с именем: {name} , паролем: {password} и имейлом: {email}")
    public Response registerUser(String name, String password, String email) {
        Map<String, String> json = new HashMap<>();

        if (name != null) json.put("name", name);
        if (password != null) json.put("password", password);
        if (email != null) json.put("email", email);

        Response response = given()
                .header("Content-type", "application/json")
                .body(json)
                .when()
                .post("/api/auth/register");

        return response;
    }

    @Step("Удаление пользователя с токеном: {accessToken}")
    public Response deleteUser(String accessToken) {

        Response response = given()
                .header("Content-type", "application/json")
                .auth().oauth2(accessToken)
                .when()
                .delete("/api/auth/user");

        return response;
    }

    @Step("Получение данных о пользователе")
    public Response getUserInfo(String accessToken) {
        Response response = given()
                .header("Content-type", "application/json")
                .auth().oauth2(accessToken)
                .when()
                .get("/api/auth/user");

        return response;
    }

    @Step("Обновить информацию о пользователе")
    public Response changeUserData(String accessToken,
                                   String name,
                                   String password,
                                   String email) {
        Map<String, String> json = new HashMap<>();

        if (name != null) json.put("name", name);
        if (password != null) json.put("password", password);
        if (email != null) json.put("email", email);

        Response response = given()
                .header("Content-type", "application/json")
                .body(json)
                .auth().oauth2(accessToken)
                .when()
                .patch("/api/auth/user");

        return response;
    }
}
