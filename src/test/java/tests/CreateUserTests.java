package tests;

import handles.CrudUser;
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
import java.util.stream.Stream;

import static org.hamcrest.Matchers.equalTo;

public class CreateUserTests {
    String userLogin;
    String userPassword;
    String userEmail;
    String token;

    @BeforeEach
    public void setUp() {
        long stamp = new Date().getTime();
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
        userLogin = "TestLogin" + stamp;
        userPassword = "TestPass" + stamp;
        userEmail = "test" + stamp + "@yandex.ru";
    }

    @Test
    @DisplayName("Проверка регистрации пользова��еля")
    public void checkCreateUser() {
        CrudUser crudUser = new CrudUser();

        Response response = crudUser.registerUser(userLogin, userPassword, userEmail);
        response.then().assertThat()
                .statusCode(200)
                .body("user.name", equalTo(userLogin))
                .body("user.email", equalTo(userEmail));

        token = response.path("accessToken");
    }

    @Test
    @DisplayName("Проверка невозможности регистрации идентичного уже зарегестрированного пользователя")
    public void checkMustNotCreate2IdenticalUser() {
        CrudUser crudUser = new CrudUser();

        Response response1 = crudUser.registerUser(userLogin, userPassword, userEmail);
        response1.then().assertThat()
                .statusCode(200);

        Response response2 = crudUser.registerUser(userLogin, userPassword, userEmail);
        response2.then().assertThat()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));

        token = response1.path("accessToken");
    }

    static Stream<Arguments> incorrectCredentialCases() {
        long stamp = new Date().getTime();
        String login = "TestLogin" + stamp;
        String password = "TestPass" + stamp;
        String email = "test" + stamp + "@yandex.ru";
        return Stream.of(
                Arguments.of(login, password, null),   // нет имейла
                Arguments.of(login, null, email),      // нет пароля
                Arguments.of(null, password, email)    // нет логина
        );
    }

    @ParameterizedTest(name = "login={0}, password={1}, email={2}")
    @MethodSource("incorrectCredentialCases")
    @DisplayName("Проверка невозможности регистрации пользователя если он не заполнил хоть 1 обязательное поле:")
    public void createUserWithout1MainField(String login, String password, String email) {
        CrudUser crudUser = new CrudUser();

        Response response = crudUser.registerUser(login, password, email);
        response.then().assertThat()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @AfterEach
    public void afterTest() {
        if (token == null) return;
        CrudUser crudUser = new CrudUser();
        crudUser.deleteUser(token);
    }
}
