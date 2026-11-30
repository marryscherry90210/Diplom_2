package stellar.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
final class RegistrationPayload {
    enum Field {
        EMAIL, PASSWORD, NAME
    }

    @JsonProperty
    final String email;
    @JsonProperty
    final String password;
    @JsonProperty
    final String name;

    private RegistrationPayload(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }

    static RegistrationPayload uniqueUser() {
        return new RegistrationPayload("stellar-" + UUID.randomUUID() + "@example.com",
                "Qa-" + UUID.randomUUID(), "Stellar QA");
    }

    RegistrationPayload without(Field field) {
        switch (field) {
            case EMAIL:
                return new RegistrationPayload(null, password, name);
            case PASSWORD:
                return new RegistrationPayload(email, null, name);
            case NAME:
                return new RegistrationPayload(email, password, null);
            default:
                throw new IllegalArgumentException("Неизвестное поле: " + field);
        }
    }

    Credentials credentials() {
        return new Credentials(email, password);
    }
}