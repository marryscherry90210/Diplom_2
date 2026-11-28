package stellar.api;

import io.qameta.allure.Epic;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.List;

import static org.hamcrest.Matchers.is;

@Epic("Регистрация")
@RunWith(Parameterized.class)
public class RequiredFieldTest extends ApiTestSupport {
    @Parameterized.Parameters(name = "без поля {0}")
    public static List<String> fields() {
        return List.of("email", "password", "name");
    }

    private final String field;

    public RequiredFieldTest(String field) {
        this.field = field;
    }

    @Test
    public void rejectsRegistrationWithoutRequiredField() {
        user.remove(field);
        register(user).then().statusCode(403)
                .body("success", is(false), "message", is("Email, password and name are required fields"));
    }
}
