package stellar.api;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

final class OrderPayload {
    @JsonProperty
    private final List<String> ingredients;

    OrderPayload(List<String> ingredients) {
        this.ingredients = List.copyOf(ingredients);
    }
}