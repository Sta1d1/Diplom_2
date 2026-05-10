package tests;

import handles.CrudUser;
import handles.LoginUser;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.hamcrest.Matchers.equalTo;

public class LoginUserTests {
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
    @DisplayName("Авторизация под существующим корректным пользователем")
    public void loginUserWithCorrectData() {
        CrudUser crudUser = new CrudUser();
        LoginUser loginUser = new LoginUser();

        Response responseRegisterUser = crudUser.registerUser(userLogin, userPassword, userEmail);
        responseRegisterUser.then().assertThat().statusCode(200);

        Response responseLoginUser = loginUser.loginUser(userEmail, userPassword);
        responseLoginUser.then().assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.name", equalTo(userLogin))
                .body("user.email", equalTo(userEmail));

        token = responseLoginUser.path("accessToken");

    }

    @Test
    @DisplayName("Авторизация под не корректным пользователем (он не заведен в системе)")
    public void loginUserWithIncorrectCorrectData() {
        LoginUser loginUser = new LoginUser();

        Response responseLoginUser = loginUser.loginUser(userEmail, userPassword);
        responseLoginUser.then().assertThat()
                .statusCode(401)
                .body("success", equalTo(false));

    }

    @AfterEach
    public void afterTest() {
        if (token == null) return;
        CrudUser crudUser = new CrudUser();
        crudUser.deleteUser(token);
    }
}
