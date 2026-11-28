package stellar.api;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import org.junit.Test;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;

@Epic("Вход")
public class LoginTest extends ApiTestSupport {
    @Test
    @Description("Вход под зарегистрированным пользователем")
    public void logsInExistingUser() {
        registeredUser();
        api.login(user.get("email"), user.get("password")).then().statusCode(200)
                .body("success", is(true), "user.email", is(user.get("email")),
                        "user.name", is(user.get("name")), "accessToken", startsWith("Bearer "));
    }

    @Test
    @Description("Вход с неверным логином и паролем")
    public void rejectsIncorrectCredentials() {
        api.login(user.get("email"), "wrong-password").then().statusCode(401)
                .body("success", is(false), "message", is("email or password are incorrect"));
    }
}
