# C4 · контейнеры

Уровень HLD. Диаграмма показывает, что развёртывается, кто передаёт данные и через какие интерфейсы.

```mermaid
C4Container
  Person(operator, "Оператор", "Смотрит статусы и разбирает спорные отзывы")
  System_Ext(shop, "Система магазина", "Передаёт отзывы с ID, текстом и оценкой")
  System_Ext(quality, "Служба качества", "Регистрирует обращения и подтверждает приём")
  System_Boundary(service, "Сервис обработки отзывов") {
    ContainerDb(db, "Review DB", "PostgreSQL", "Отзывы, статусы и надёжные очереди задач")
    Container(api, "API Service", "Java", "REST, Use Case, Model Adapter и фоновые задачи в одном процессе")
    Container(logAgent, "Сборщик логов", "Агент среды", "Читает stdout и пересылает события в Log Storage")
  }
  System_Ext(monitoring, "Мониторинг", "Prometheus и оповещения")
  System_Ext(logStorage, "Log Storage", "Централизованное хранилище журналов")
  Rel(shop, api, "Регистрирует отзывы", "HTTPS/JSON")
  Rel(operator, api, "Читает статус по ID", "HTTPS/JSON")
  Rel(api, db, "Отзывы и задачи", "JDBC/TLS")
  Rel(api, quality, "Отзыв и ACK", "HTTPS/JSON")
  Rel(monitoring, api, "Метрики", "HTTPS/Prometheus")
  Rel(api, logAgent, "События", "stdout/JSON Lines")
  Rel(logAgent, logStorage, "Журналы", "HTTPS/JSON")
  UpdateRelStyle(api, db, $offsetX="-45", $offsetY="-32")
  UpdateRelStyle(api, logAgent, $offsetX="-32", $offsetY="-32")
  UpdateLayoutConfig($c4ShapeInRow="5", $c4BoundaryInRow="1")
```

Use Case и Model Adapter работают внутри API Service. Java-компоненты вызываются в одном процессе. Log Storage принадлежит платформе, а сборщик входит в развёртывание сервиса. В PostgreSQL отзыв и связанные задачи записываются вместе. Отказ сбора логов не должен останавливать приём, а отказ PostgreSQL не позволяет подтвердить приём.

В PostgreSQL отзыв хранится по уникальному `review_id`. Статусы тональности и доставки меняются независимо. У задачи есть тип, время следующей попытки и срок аренды. Уникальность пары «ID отзыва и тип задачи» защищает от дублей при повторном приёме, а ключ идемпотентности защищает от повторного обращения на стороне службы качества.
