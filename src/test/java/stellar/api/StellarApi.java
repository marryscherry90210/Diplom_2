package stellar.api;

import io.qameta.allure.Allure;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.is;

final class StellarApi {
    private static final String URL = System.getProperty("stellar.baseUrl",
            "https://stellarburgers.education-services.ru");

    private RequestSpecification request() {
        return given().baseUri(URL).contentType(JSON)
                .config(RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", 10_000)
                        .setParam("http.socket.timeout", 15_000)))
                .filter((req, res, context) -> Allure.step(req.getMethod() + " " + req.getURI(), () -> {
                    Response response = context.next(req, res);
                    Allure.step("HTTP " + response.statusCode());
                    return response;
                }));
    }

    Response register(Map<String, String> user) {
        return request().body(user).post("/api/auth/register");
    }

    Response login(String email, String password) {
        return request().body(Map.of("email", email, "password", password)).post("/api/auth/login");
    }

    void delete(String token) {
        request().header("Authorization", token).delete("/api/auth/user")
                .then().statusCode(202).body("success", is(true));
    }

    List<String> ingredients() {
        Response response = request().get("/api/ingredients");
        response.then().statusCode(200).body("success", is(true));
        String bun = response.path("data.find { it.type == 'bun' }._id");
        String filling = response.path("data.find { it.type == 'main' }._id");
        return List.of(bun, filling, bun);
    }

    Response order(List<String> ingredients, String token) {
        RequestSpecification request = request();
        if (token != null) {
            request.header("Authorization", token);
        }
        return request.body(Map.of("ingredients", ingredients)).post("/api/orders");
    }
}
