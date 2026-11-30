package stellar.api;

import io.qameta.allure.Step;
import org.junit.Before;

import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;

public abstract class RegisteredUserApiTestSupport extends ApiTestSupport {
    @Before
    @Step("Подготовить зарегистрированного пользователя")
    public void registerUserBeforeTest() {
        register(user)
                .then()
                .statusCode(SC_OK)
                .body("success", is(true), "accessToken", startsWith("Bearer "));
    }
}