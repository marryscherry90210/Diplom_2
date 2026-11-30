package stellar.api;

import io.qameta.allure.Epic;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import java.util.List;

import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

@RunWith(Enclosed.class)
public class OrderTest {
    @Epic("Создание заказа")
    public static class Authorized extends RegisteredUserApiTestSupport {
        @Test
        @DisplayName("Заказ с ингредиентами от авторизованного пользователя")
        public void createsOrderWithAuthorization() {
            assertCreated(api.order(api.ingredients(), authorization()))
                    .body("order.owner", notNullValue());
        }

        @Test
        @DisplayName("Заказ без ингредиентов с авторизацией")
        public void rejectsEmptyOrderWithAuthorization() {
            assertNoIngredients(api.order(List.of(), authorization()));
        }

        @Test
        @DisplayName("Заказ с хешем ингредиента неверного формата")
        public void rejectsInvalidIngredientHash() {
            api.order(List.of("invalid_hash_123"), authorization())
                    .then()
                    .statusCode(SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Epic("Создание заказа")
    public static class Guest extends ApiTestSupport {
        @Test
        @DisplayName("Заказ с ингредиентами от гостя")
        public void createsOrderWithoutAuthorization() {
            assertCreated(api.order(api.ingredients(), null));
        }

        @Test
        @DisplayName("Заказ без ингредиентов от гостя")
        public void rejectsEmptyGuestOrder() {
            assertNoIngredients(api.order(List.of(), null));
        }
    }

    private static void assertNoIngredients(Response response) {
        response
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("success", is(false), "message", is("Ingredient ids must be provided"));
    }

    private static ValidatableResponse assertCreated(Response response) {
        return response
                .then()
                .statusCode(SC_OK)
                .body("success", is(true), "name", not(emptyOrNullString()),
                        "order.number", greaterThan(0));
    }
}