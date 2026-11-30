package stellar.api;

import io.restassured.response.Response;
import org.junit.After;

import static org.apache.http.HttpStatus.SC_OK;

public abstract class ApiTestSupport {
    final StellarApi api = new StellarApi();
    final RegistrationPayload user = RegistrationPayload.uniqueUser();
    private Authorization authorization;

    Response register(RegistrationPayload payload) {
        Response response = api.register(payload);
        if (response.statusCode() == SC_OK) {
            String token = response.path("accessToken");
            if (token != null && !token.isBlank()) {
                authorization = new Authorization(token);
            }
        }
        return response;
    }

    Authorization authorization() {
        return authorization;
    }

    @After
    public void deleteTestUser() {
        if (authorization != null) {
            api.delete(authorization);
        }
    }
}