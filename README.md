# Классификатор отзывов интернет-магазина

Учебный проект по программной инженерии, вариант 1.

| Работа | Материалы |
| --- | --- |
| ПР-1. Анализ прототипа | [Краткие итоги анализа](hw01/README.md) |
| ПР-2. Требования | [Таблица требований и критериев приёмки](hw02/requirements.xlsx) |
| ПР-3. Архитектура | [Диаграммы, целевой OpenAPI и пояснительная записка](hw03/README.md) |
| ПР-4. Рефакторинг и HTTP-сервис | [Код и запуск](hw04/README.md), [OpenAPI для POST /classify](hw04/openapi.yaml) |
| ПР-5. Тесты | [Юнит- и интеграционные тесты](hw04/src/test/java/review) |

## Запуск

Нужны JDK 17 или новее и Maven 3.9. Из корня репозитория выполните:

```bash
cd hw04
mvn clean verify
java -jar target/review-classifier-1.0.jar config/application.properties
```

В другом терминале из папки `hw04`:

```bash
curl -i -X POST http://127.0.0.1:8080/classify -H "Content-Type: application/json" --data-binary "@request.json"
```

В Windows PowerShell используйте `curl.exe`. Для запроса из `request.json` сервис возвращает HTTP 200 и `{"sentiment":"negative"}`.
