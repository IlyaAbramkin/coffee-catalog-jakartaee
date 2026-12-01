# №2. Spring

Здесь тот же каталог, что и в первой работе. Формы отрисовывает Thymeleaf. Контроллер Spring MVC передаёт данные сервису с `@Service`, а тот сохраняет их через Spring Data JPA и Hibernate. У сорта можно поменять обжарщика прямо в форме редактирования.

Нужна база PostgreSQL `coffee_catalog_spring` с владельцем `coffee_app`. Для пустой базы задать `PGCLIENTENCODING` со значением `UTF8` и запустить `psql -h localhost -U coffee_app -d coffee_catalog_spring -f db/init.sql`.

Задать в окружении переменную `COFFEE_DB_PASSWORD` с паролем роли. Выполнить `mvn spring-boot:run` и открыть [каталог](http://localhost:8081/).

Для запуска из JAR подойдут `mvn clean package` и `java -jar target/coffee-catalog-spring.jar`.

![Форма редактирования сорта кофе в Spring-каталоге](screenshots/spring-form.png)
