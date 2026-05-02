package tests;

import handles.CrudUser;
import handles.LoginUser;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Date;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.equalTo;

public class ChangeUserDataTests {
    String userLogin;
    String userPassword;
    String userEmail;
    String token;
    CrudUser crudUser;
    LoginUser loginUser;

    @BeforeEach
    public void setUp() {
        long stamp = new Date().getTime();
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
        userLogin = "TestLogin" + stamp;
        userPassword = "TestPass" + stamp;
        userEmail = "test" + stamp + "@yandex.ru";

        crudUser = new CrudUser();
        loginUser = new LoginUser();

        // Регистрация пользователя перед тестом
        Response registerResponse = crudUser.registerUser(userLogin, userPassword, userEmail);
        token = registerResponse.path("accessToken");
    }

    static Stream<Arguments> changeUserDataCases() {
        long stamp = new Date().getTime();
        return Stream.of(
                Arguments.of("NewName" + stamp, "new" + stamp + "@yandex.ru", "NewPass" + stamp),
                Arguments.of("OnlyName" + stamp, null, null),
                Arguments.of(null, "onlyemail" + stamp + "@yandex.ru", null)
        );
    }

    @ParameterizedTest(name = "Изменение: имя={0}, email={1}, пароль={2}")
    @MethodSource("changeUserDataCases")
    @DisplayName("Изменение данных пользователя с авторизацией")
    public void changeUserDataWithAuth(String newName, String newEmail, String newPassword) {
        // Авторизация через LoginUser для получения токена (как просил пользователь)
        Response loginResponse = loginUser.loginUser(userEmail, userPassword);
        token = loginResponse.path("accessToken");
        String accessToken = token.replace("Bearer ", "");

        Response response = crudUser.changeUserData(accessToken, newName, newPassword, newEmail);

        response.then().assertThat()
                .statusCode(200)
                .body("success", equalTo(true));

        if (newName != null) response.then().body("user.name", equalTo(newName));
        if (newEmail != null) {
            response.then().body("user.email", equalTo(newEmail.toLowerCase()));
            // Обновляем email для корректного удаления, если он изменился (хотя удаление идет по токену)
            userEmail = newEmail;
        }
        if (newPassword != null) {
            userPassword = newPassword;
        }
    }

    @ParameterizedTest(name = "Изменение: имя={0}, email={1}, пароль={2}")
    @MethodSource("changeUserDataCases")
    @DisplayName("Изменение данных пользователя без авторизации")
    public void changeUserDataWithoutAuth(String newName, String newEmail, String newPassword) {
        // Выполняем запрос без передачи валидного токена
        String invalidToken = "";

        Response response = crudUser.changeUserData(invalidToken, newName, newPassword, newEmail);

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
