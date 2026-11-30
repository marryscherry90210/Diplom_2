package stellar.api;

import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.List;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static io.restassured.mapper.ObjectMapperType.JACKSON_2;
import static org.apache.http.HttpStatus.SC_ACCEPTED;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.is;

final class StellarApi {
    private static final String URL = System.getProperty("stellar.baseUrl",
            "https://stellarburgers.education-services.ru");

    private RequestSpecification request() {
        return given()
                .baseUri(URL)
                .contentType(JSON)
                .config(RestAssuredConfig.config()
                        .httpClient(HttpClientConfig.httpClientConfig()
                                .setParam("http.connection.timeout", 10_000)
                                .setParam("http.socket.timeout", 15_000)))
                .filter((req, res, context) -> {
                    Response response = context.next(req, res);
                    Allure.step(req.getMethod() + " " + req.getURI() + " → HTTP " + response.statusCode());
                    return response;
                });
    }

    @Step("Отправить запрос регистрации")
    Response register(RegistrationPayload user) {
        return request()
                .body(user, JACKSON_2)
                .post("/api/auth/register");
    }

    @Step("Отправить запрос входа")
    Response login(Credentials credentials) {
        return request()
                .body(credentials, JACKSON_2)
                .post("/api/auth/login");
    }

    @Step("Удалить тестового пользователя")
    void delete(Authorization authorization) {
        request()
                .header("Authorization", authorization.value())
                .delete("/api/auth/user")
                .then()
                .statusCode(SC_ACCEPTED)
                .body("success", is(true));
    }

    @Step("Получить идентификаторы ингредиентов из каталога")
    List<String> ingredients() {
        Response response = request().get("/api/ingredients");
        response
                .then()
                .statusCode(SC_OK)
                .body("success", is(true));
        String bun = response.path("data.find { it.type == 'bun' }._id");
        String filling = response.path("data.find { it.type == 'main' }._id");
        return List.of(bun, filling, bun);
    }

    @Step("Отправить запрос создания заказа")
    Response order(List<String> ingredients, Authorization authorization) {
        RequestSpecification request = request();
        if (authorization != null) {
            request.header("Authorization", authorization.value());
        }
        return request
                .body(new OrderPayload(ingredients), JACKSON_2)
                .post("/api/orders");
    }
}