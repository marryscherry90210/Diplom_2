package stellar.api;

import io.qameta.allure.Epic;
import io.qameta.allure.junit4.DisplayName;
import org.junit.Test;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;

@Epic("Вход")
public class LoginTest extends ApiTestSupport {
    @Test
    @DisplayName("Вход под зарегистрированным пользователем")
    public void logsInExistingUser() {
        registeredUser();
        api.login(user.get("email"), user.get("password")).then().statusCode(200)
                .body("success", is(true), "user.email", is(user.get("email")),
                        "user.name", is(user.get("name")), "accessToken", startsWith("Bearer "),
                        "refreshToken", not(emptyOrNullString()));
    }

    @Test
    @DisplayName("Неверный email при верном пароле")
    public void rejectsIncorrectEmail() {
        registeredUser();
        assertUnauthorized("wrong-" + user.get("email"), user.get("password"));
    }

    @Test
    @DisplayName("Неверный пароль для существующего пользователя")
    public void rejectsIncorrectPassword() {
        registeredUser();
        assertUnauthorized(user.get("email"), "wrong-password");
    }

    @Test
    @DisplayName("Неверные email и пароль")
    public void rejectsIncorrectCredentials() {
        assertUnauthorized("wrong-" + user.get("email"), "wrong-password");
    }

    private void assertUnauthorized(String email, String password) {
        api.login(email, password).then().statusCode(401)
                .body("success", is(false), "message", is("email or password are incorrect"));
    }
}
