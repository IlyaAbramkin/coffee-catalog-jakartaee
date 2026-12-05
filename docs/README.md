# Материалы курса «Архитектура корпоративных систем»

Начни с задания преподавателя и README нужной лабораторной. Задание описывает требования, README работы — реализацию каталога и порядок запуска. Лекции дают определения и примеры для обоснования решений.

| Лабораторная | Задание преподавателя | README реализации | Справка по темам работы |
| --- | --- | --- | --- |
| 1. Jakarta EE | [Задание](assignments/01-jakartaee.md) | [Запуск и устройство](../01-jakartaee/README.md) | [Слои, сервер и контейнеры](lectures/04-javaee-architecture.md), [JDBC и JPA](lectures/05-2-jdbc-entity-persistence.md), [Session Beans](lectures/06-ejb-session-beans.md) |
| 2. Spring | [Задание](assignments/02-spring.md) | [Запуск и устройство](../02-spring/README.md) | [Обзор Spring, слайды 49–52](lectures/04-javaee-architecture.md), [карта ORM](lectures/05-1-orm.md), [паттерны хранения](lectures/05-3-persistence-patterns.md) |
| 3. REST | [Задание](assignments/03-rest.md) | [Запуск и примеры API](../03-rest/README.md) | [Обзор Jakarta EE и Spring](lectures/04-javaee-architecture.md) для контекста выбора стека |
| 4. JMS | [Задание](assignments/04-jms.md) | [Настройка JMS, аудита и почты](../04-jms/README.md) | [Обзор служб Jakarta EE](lectures/04-javaee-architecture.md), [виды EJB](lectures/06-ejb-session-beans.md) для контекста MDB |

## Улучшения лабораторных

- [ЛР1. Jakarta EE](improvements/01-jakartaee.md) — предложения по итогам ревью и сверка с требованиями преподавателя.
- [ЛР2. Spring](improvements/02-spring.md) — предложения по итогам ревью и сверка с требованиями преподавателя.
- [Docker Compose для всех лабораторных](improvements/docker-compose.md) — схема стендов, требования к развёртыванию и проверки запуска.

## Лекции и дополнительные материалы

- [00. Введение](lectures/00-introduction.md) — организация курса и правила сдачи лабораторных.
- [01. Что происходит](lectures/01-software-technology-architecture.md) — разработка ПО, технологии и архитектура корпоративных систем.
- [02. ООП и ОД](lectures/02-oop-object-design.md) — ООП, объектное проектирование и рефлексия.
- [03. Многопоточное программирование](lectures/03-java-concurrency.md) — потоки и совместный доступ к ресурсам.
- [04. Общая архитектура Java EE](lectures/04-javaee-architecture.md) — слои, серверы приложений, Jakarta EE и Spring Framework.
- [05.1. ORM и схема классов](lectures/05-1-orm.md) — карта SQL и ООП, стратегии отображения наследования.
- [05.2. JDBC и Entity Persistence](lectures/05-2-jdbc-entity-persistence.md) — подключение к БД, запросы, транзакции и JPA.
- [05.3. Паттерны работы с БД](lectures/05-3-persistence-patterns.md) — варианты доступа к данным и объектно-реляционного отображения.
- [06. EJB. Session Beans](lectures/06-ejb-session-beans.md) — виды компонентов, их жизненный цикл и внедрение зависимостей.
- [Вопросы на экзамен 2026](exam-questions.md).

У каждого материала есть ссылка на исходник из папки `АКС 2026`. В презентациях сохранены номера слайдов, извлечённые изображения и заметки докладчика. Для фигур PowerPoint, их расположения и связей между ними открывай соответствующий слайд в оригинале. Карты XMind представлены как вложенные списки, а исходные PNG показывают схему целиком.
