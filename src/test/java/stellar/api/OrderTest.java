package stellar.api;

import io.qameta.allure.Epic;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.Test;

import java.util.List;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

@Epic("Создание заказа")
public class OrderTest extends ApiTestSupport {
    @Test
    @DisplayName("Заказ с ингредиентами от авторизованного пользователя")
    public void createsOrderWithAuthorization() {
        String token = registeredUser();
        assertCreated(api.order(api.ingredients(), token).then())
                .body("order.owner", notNullValue());
    }

    @Test
    @DisplayName("Заказ с ингредиентами от гостя")
    public void createsOrderWithoutAuthorization() {
        assertCreated(api.order(api.ingredients(), null).then());
    }

    @Test
    @DisplayName("Заказ без ингредиентов с авторизацией")
    public void rejectsEmptyOrderWithAuthorization() {
        assertNoIngredients(api.order(List.of(), registeredUser()).then());
    }

    @Test
    @DisplayName("Заказ без ингредиентов от гостя")
    public void rejectsEmptyGuestOrder() {
        assertNoIngredients(api.order(List.of(), null).then());
    }

    @Test
    @DisplayName("Заказ с хешем ингредиента неверного формата")
    public void rejectsInvalidIngredientHash() {
        api.order(List.of("invalid_hash_123"), registeredUser()).then().statusCode(500);
    }

    private void assertNoIngredients(ValidatableResponse response) {
        response.statusCode(400)
                .body("success", is(false), "message", is("Ingredient ids must be provided"));
    }

    private ValidatableResponse assertCreated(ValidatableResponse response) {
        return response.statusCode(200).body("success", is(true),
                "name", not(emptyOrNullString()), "order.number", greaterThan(0));
    }
}
