package stellar.api;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.restassured.response.Response;
import org.junit.Test;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

@Epic("Создание заказа")
public class OrderTest extends ApiTestSupport {
    @Test
    @Description("Заказ с ингредиентами от авторизованного пользователя")
    public void createsOrderWithAuthorization() {
        String token = registeredUser();
        assertCreated(api.order(api.ingredients(), token));
    }

    @Test
    @Description("Заказ с ингредиентами от гостя")
    public void createsOrderWithoutAuthorization() {
        assertCreated(api.order(api.ingredients(), null));
    }

    @Test
    @Description("Заказ без ингредиентов")
    public void rejectsEmptyOrder() {
        api.order(List.of(), registeredUser()).then().statusCode(400)
                .body("success", is(false), "message", is("Ingredient ids must be provided"));
    }

    @Test
    @Description("Заказ с несуществующим хешем ингредиента")
    public void rejectsUnknownIngredient() {
        String unknownId = UUID.randomUUID().toString().replace("-", "").substring(0, 24);
        api.order(List.of(unknownId), registeredUser()).then().statusCode(500);
    }

    private void assertCreated(Response response) {
        response.then().statusCode(200).body("success", is(true),
                "name", not(emptyOrNullString()), "order.number", greaterThan(0));
    }
}
