package stellar.api;

import io.qameta.allure.Epic;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import stellar.api.RegistrationPayload.Field;

import java.util.List;

import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.hamcrest.Matchers.is;

@Epic("Регистрация")
@RunWith(Parameterized.class)
public class RequiredFieldTest extends ApiTestSupport {
    @Parameterized.Parameters(name = "без поля {0}")
    public static List<Field> fields() {
        return List.of(Field.values());
    }

    private final Field field;

    public RequiredFieldTest(Field field) {
        this.field = field;
    }

    @Test
    public void rejectsRegistrationWithoutRequiredField() {
        register(user.without(field))
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("success", is(false), "message", is("Email, password and name are required fields"));
    }
}