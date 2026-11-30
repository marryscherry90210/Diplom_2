package stellar.api;

import io.qameta.allure.Epic;
import io.qameta.allure.junit4.DisplayName;
import org.junit.Test;

import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;

@Epic("Вход")
public class LoginTest extends RegisteredUserApiTestSupport {
    @Test
    @DisplayName("Вход под зарегистрированным пользователем")
    public void logsInExistingUser() {
        api.login(user.credentials())
                .then()
                .statusCode(SC_OK)
                .body("success", is(true), "user.email", is(user.email),
                        "user.name", is(user.name), "accessToken", startsWith("Bearer "),
                        "refreshToken", not(emptyOrNullString()));
    }

    @Test
    @DisplayName("Неверный email при верном пароле")
    public void rejectsIncorrectEmail() {
        assertUnauthorized(new Credentials("wrong-" + user.email, user.password));
    }

    @Test
    @DisplayName("Неверный пароль для существующего пользователя")
    public void rejectsIncorrectPassword() {
        assertUnauthorized(new Credentials(user.email, "wrong-password"));
    }

    @Test
    @DisplayName("Неверные email и пароль")
    public void rejectsIncorrectCredentials() {
        assertUnauthorized(new Credentials("wrong-" + user.email, "wrong-password"));
    }

    private void assertUnauthorized(Credentials credentials) {
        api.login(credentials)
                .then()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", is(false), "message", is("email or password are incorrect"));
    }
}