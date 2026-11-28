package stellar.api;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import org.junit.Test;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.startsWith;

@Epic("Регистрация")
public class RegistrationTest extends ApiTestSupport {
    @Test
    @Description("Создание пользователя с уникальным email")
    public void registersUniqueUser() {
        register(user).then().statusCode(200)
                .body("success", is(true), "user.email", is(user.get("email")),
                        "user.name", is(user.get("name")), "accessToken", startsWith("Bearer "),
                        "refreshToken", not(emptyOrNullString()));
    }

    @Test
    @Description("Повторная регистрация с существующим email")
    public void rejectsDuplicateUser() {
        registeredUser();
        api.register(user).then().statusCode(403)
                .body("success", is(false), "message", is("User already exists"));
    }
}
