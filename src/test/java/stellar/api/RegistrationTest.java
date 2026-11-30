package stellar.api;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;

@RunWith(Enclosed.class)
public class RegistrationTest {
    @Epic("Регистрация")
    public static class NewUser extends ApiTestSupport {
        @Test
        @Description("Создание пользователя с уникальным email")
        public void registersUniqueUser() {
            register(user)
                    .then()
                    .statusCode(SC_OK)
                    .body("success", is(true), "user.email", is(user.email),
                            "user.name", is(user.name), "accessToken", startsWith("Bearer "),
                            "refreshToken", not(emptyOrNullString()));
        }
    }

    @Epic("Регистрация")
    public static class ExistingUser extends RegisteredUserApiTestSupport {
        @Test
        @Description("Повторная регистрация с существующим email")
        public void rejectsDuplicateUser() {
            api.register(user)
                    .then()
                    .statusCode(SC_FORBIDDEN)
                    .body("success", is(false), "message", is("User already exists"));
        }
    }
}