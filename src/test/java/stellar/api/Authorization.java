package stellar.api;

final class Authorization {
    private final String value;

    Authorization(String value) {
        this.value = value;
    }

    String value() {
        return value;
    }

    @Override
    public String toString() {
        return "Заголовок авторизации скрыт";
    }
}