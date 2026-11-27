# Web Crawler

Тема №11: Web crawler (proxy, chain of responsibility, memento, template method, composite, p2p).
Java 17, Spring Boot 3, Thymeleaf, SQLite (JDBC), jsoup.

## Запуск

Потрібні JDK 17+ і Maven 3.9+.

```
mvn spring-boot:run
```
Відкрийте http://localhost:8080. Порт, файл БД і каталог результатів задаються змінними
середовища `PORT`, `DB_PATH`, `OUTPUT_DIR` (див. `src/main/resources/application.properties`).

Для перевірки сканування можна взяти вбудований демо-сайт: стартова адреса
`http://localhost:8080/demo/index.html`, термін `патерн`.

## Тести

```
mvn test
```
