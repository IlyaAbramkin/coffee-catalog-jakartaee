# Запуск практики №3 на Windows

## 1. Собрать и развернуть проект

1. Запусти PostgreSQL и GlassFish 7.1.1. Здесь используется тот же ресурс `jdbc/CoffeeCatalog`, что и в №1. Если его ещё нет, настрой его по [инструкции для №1](../01-jakartaee/SETUP.md).
2. Если база `coffee_catalog` уже заполнена, используй её как есть. Запросы на добавление, изменение и удаление через REST меняют данные в этой базе.
3. Открой PowerShell в папке `03-rest` и выполни `mvn clean package` с JDK 21.
4. В [админ-консоли GlassFish](http://localhost:4848) выбери **Applications → Deploy → Packaged File to Be Uploaded to the Server**. Загрузи `target\coffee-catalog-rest.war` и укажи **Context Root** `coffee-catalog-rest`.

## 2. Проверить API

Базовый адрес API — `http://localhost:8080/coffee-catalog-rest/api`. Для обоих ресурсов работают одни и те же методы.

| Метод | Адрес | Что делает |
| --- | --- | --- |
| `GET` | `/roasters` или `/coffee-sorts` | Показывает список |
| `GET` | `/roasters/{id}` или `/coffee-sorts/{id}` | Показывает запись |
| `POST` | `/roasters` или `/coffee-sorts` | Добавляет запись, возвращает `201` и её адрес в `Location` |
| `PUT` | `/roasters/{id}` или `/coffee-sorts/{id}` | Сохраняет изменения и возвращает запись с кодом `200` |
| `DELETE` | `/roasters/{id}` или `/coffee-sorts/{id}` | Удаляет запись и возвращает `204` без тела |

`Content-Type` задаёт формат тела запроса. `Accept` задаёт формат ответа. API поддерживает `application/json` и `application/xml`. Чтобы увидеть сорта одного обжарщика, добавь к `/coffee-sorts` параметр `?roasterId=ID`.

У обжарщика передавай `name`, `city`, `country`, `foundedYear`. У сорта — `name`, `originRegion`, `roastLevel`, `price`, `stock` и `roaster` с полем `id`. Для степени обжарки подойдут `LIGHT`, `MEDIUM` или `DARK`. При редактировании укажи ID самой записи в адресе.

Сначала запроси оба формата списка.

```powershell
$api = 'http://localhost:8080/coffee-catalog-rest/api'
curl.exe -i -H 'Accept: application/json' "$api/roasters"
curl.exe -i -H 'Accept: application/xml' "$api/coffee-sorts"
```

Затем отправь обжарщика в JSON и получи его в XML. Команда берёт ID из ответа для следующего запроса. Временные файлы позволяют передавать русский текст в UTF-8 в том числе из Windows PowerShell.

```powershell
$jsonFile = [IO.Path]::GetTempFileName()
$xmlFile = [IO.Path]::GetTempFileName()
[IO.File]::WriteAllText($jsonFile, '{"name":"Проверочная обжарка","city":"Саратов","country":"Россия","foundedYear":2020}')
curl.exe --fail-with-body -sS -D - -o $xmlFile -H 'Content-Type: application/json' `
  -H 'Accept: application/xml' --data-binary "@$jsonFile" "$api/roasters"
if ($LASTEXITCODE -ne 0) { throw 'Не удалось создать обжарщика' }
$roasterXml = Get-Content -LiteralPath $xmlFile -Raw -Encoding UTF8
$roasterXml
$roasterId = ([xml]$roasterXml).roaster.id
```

Теперь отправь сорт в XML и получи ответ в JSON. Затем поменяй остаток и удали обе тестовые записи.

```powershell
$coffeeXml = @"
<?xml version="1.0" encoding="UTF-8"?>
<coffeeSort>
    <name>Проверочный сорт</name>
    <originRegion>Колумбия</originRegion>
    <roastLevel>MEDIUM</roastLevel>
    <price>520.50</price>
    <stock>8</stock>
    <roaster><id>$roasterId</id></roaster>
</coffeeSort>
"@
[IO.File]::WriteAllText($xmlFile, $coffeeXml)
curl.exe --fail-with-body -sS -D - -o $jsonFile -H 'Content-Type: application/xml' `
  -H 'Accept: application/json' --data-binary "@$xmlFile" "$api/coffee-sorts"
if ($LASTEXITCODE -ne 0) { throw 'Не удалось создать сорт' }
$sortJson = Get-Content -LiteralPath $jsonFile -Raw -Encoding UTF8
$sortJson
$sortId = ($sortJson | ConvertFrom-Json).id

[IO.File]::WriteAllText($xmlFile, $coffeeXml.Replace('<stock>8</stock>', '<stock>4</stock>'))
curl.exe --fail-with-body -sS -i -X PUT -H 'Content-Type: application/xml' `
  -H 'Accept: application/json' --data-binary "@$xmlFile" "$api/coffee-sorts/$sortId"
if ($LASTEXITCODE -ne 0) { throw 'Не удалось изменить сорт' }

curl.exe -i -X DELETE "$api/coffee-sorts/$sortId"
curl.exe -i -X DELETE "$api/roasters/$roasterId"
Remove-Item -LiteralPath $jsonFile, $xmlFile
```

Обжарщика можно удалить, когда у него нет сортов. Если связанные сорта ещё есть, сервер вернёт `409`.

## 3. Открыть XML-страницы

В Firefox открой [список обжарщиков](http://localhost:8080/coffee-catalog-rest/api/roasters) или [список сортов](http://localhost:8080/coffee-catalog-rest/api/coffee-sorts). Нажми на название записи в списке. Из карточки сорта можно перейти к его обжарщику, а из карточки обжарщика — к его сортам.

Сервер добавляет `xml-stylesheet` перед корневым элементом XML. Браузер по этой инструкции загружает [catalog.xsl](http://localhost:8080/coffee-catalog-rest/catalog.xsl) и показывает результат как HTML. В Chrome начиная с версии 158 встроенное преобразование XSLT по умолчанию отключено. Если видишь дерево XML, открой тот же адрес в стабильном Firefox. Сам XML и инструкцию `xml-stylesheet` можно также посмотреть в ответе `curl.exe`. [Документация Chrome](https://developer.chrome.com/docs/web-platform/deprecating-xslt) · [Настройка XSLT в стабильном Firefox](https://searchfox.org/firefox-release/source/modules/libpref/init/StaticPrefList.yaml)

## Почему выбрали JAX-RS

- JAX-RS уже есть в GlassFish. Классы API вызывают EJB-сервисы из №1, которые уже умеют работать с каталогом и проверять данные.
- Spring REST тоже подходит. Если бы взяли проект №2, добавили бы `@RestController` и использовали его Spring-сервисы.
- Мы продолжили проект №1, поэтому с JAX-RS понадобилось добавить адреса API и преобразование XML. Собранный WAR загружаем через ту же админ-консоль GlassFish.
