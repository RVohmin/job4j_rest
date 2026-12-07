# job4j_rest

REST-сервис «Люди, сотрудники, отчёты» на Spring Boot.

## Стек

- Java 11, Spring Boot 2.3.4
- Spring Data JPA
- PostgreSQL
- Maven, Checkstyle

## API

- `/person` — CRUD над людьми (список, поиск по id, создание, обновление, удаление);
- `/employee` — CRUD над сотрудниками;
- `/report` — CRUD над отчётами.

## Запуск

1. Создайте базу данных (по умолчанию `auth`) и настройте подключение в
   `src/main/resources/application.properties`.
2. `mvn spring-boot:run` — сервис будет доступен на
   [http://localhost:8080](http://localhost:8080).
