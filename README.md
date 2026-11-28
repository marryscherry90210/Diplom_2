# Stellar Burgers — API-тесты

JDK 11, Maven, JUnit 4, REST Assured, Allure. Проект можно открыть в IntelliJ IDEA через `pom.xml`.

```sh
mvn clean test
mvn allure:report
```

Результаты — `target/allure-results`, HTML-отчёт — `target/site/allure-maven-plugin/index.html`. Для просмотра через локальный HTTP-сервер выполните `mvn allure:serve`. Параметр `-Dstellar.baseUrl=https://...` переопределяет адрес стенда.

Тесты создают пользователей с уникальными адресами и удаляют их после сценария. Идентификаторы булки и начинки берутся из каталога стенда. Сценарий с неверным хешем проверяет код 500. В отчёт попадают названия шагов, HTTP-статусы и содержимое проверок JUnit.
