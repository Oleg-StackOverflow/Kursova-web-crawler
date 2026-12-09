# Web Crawler

Курсовий проєкт з дисципліни «Технології розроблення програмного забезпечення», тема №11.
Веб-сканер: пошук заданого терміну на сайті, видалення несемантичних елементів, збереження
сторінок як набору HTML-файлів, статистика сайтів, P2P-мережа вузлів.
Java 17, Spring Boot 3, Thymeleaf, SQLite (JDBC), jsoup.

## Запуск готової версії

1. Встановіть Java 17 або новішу (наприклад, https://adoptium.net/).
2. Завантажте архів `web-crawler.zip` з розділу **Releases** і розпакуйте його.
3. Запустіть `start-crawler.bat` (Windows) або `start-crawler.sh` (Linux, macOS).
4. Відкрийте http://localhost:8080.

Параметри вузла задаються у файлі запуску: `PORT`, `NODE_ID`, `P2P_SEED`, `P2P_TOKEN`, `CRAWL_DELAY_MS`.
База даних і результати зберігаються в каталогах `data` і `output` поруч із файлом запуску.

## Збирання з вихідного коду

Потрібні JDK 17+ і Maven 3.9+.

```
mvn clean package
```
Готовий файл: `target/web-crawler.jar`. Запуск: `start-crawler.bat` у корені проєкту
або `java -jar target/web-crawler.jar`.
