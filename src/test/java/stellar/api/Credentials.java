package stellar.api;

import com.fasterxml.jackson.annotation.JsonProperty;

final class Credentials {
    @JsonProperty
    private final String email;
    @JsonProperty
    private final String password;

    Credentials(String email, String password) {
        this.email = email;
        this.password = password;
    }
}