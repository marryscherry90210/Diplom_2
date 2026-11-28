package stellar.api;

import io.restassured.response.Response;
import org.junit.After;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;

public abstract class ApiTestSupport {
    final StellarApi api = new StellarApi();
    final Map<String, String> user = new LinkedHashMap<>(Map.of(
            "name", "Stellar QA",
            "email", "stellar-" + UUID.randomUUID() + "@example.com",
            "password", "Qa-" + UUID.randomUUID()));
    private String token;

    Response register(Map<String, String> payload) {
        Response response = api.register(payload);
        if (response.statusCode() == 200) {
            token = response.path("accessToken");
        }
        return response;
    }

    String registeredUser() {
        register(user).then().statusCode(200)
                .body("success", is(true), "accessToken", startsWith("Bearer "));
        return token;
    }

    @After
    public void deleteTestUser() {
        if (token != null) {
            api.delete(token);
        }
    }
}
