# Классификатор отзывов интернет-магазина

Учебный проект по программной инженерии, вариант 1.

| Работа | Материалы |
| --- | --- |
| ПР-1. Анализ прототипа | [Таблица анализа](hw1/analysis.xlsx), [краткие итоги](hw1/README.md) |
| ПР-2. Требования | [Таблица требований](hw2/requirements.xlsx), [как устроена таблица](hw2/README.md) |
| ПР-3. Архитектура | [Диаграммы, целевой OpenAPI и пояснительная записка](hw3/README.md) |
| ПР-4. Рефакторинг и HTTP-сервис | [Код и запуск](hw4/README.md), [OpenAPI для POST /classify](hw4/openapi.yaml) |
| ПР-5. Тесты | [Команды проверки](hw4/README.md#тесты), [код тестов](hw4/src/test/java/review) |

## Запуск

Нужны JDK 17 или новее и Maven 3.9. Из корня репозитория выполните:

```bash
cd hw4
mvn clean verify
java -jar target/review-classifier-1.0.jar config/application.properties
```

В другом терминале из папки `hw4`:

```bash
curl -i -X POST http://127.0.0.1:8080/classify -H "Content-Type: application/json" --data-binary "@request.json"
```

Для запроса из `request.json` сервис возвращает HTTP 200 и `{"sentiment":"negative"}`. [Команды для Windows PowerShell и пример ответа 400](hw4/README.md#ручная-проверка-в-powershell).
