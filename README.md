# 🤖 Telegram Scheduler Bot

Telegram бот для планирования постов в группе с автоматической отправкой по расписанию.

## 🚀 Возможности

- 📅 Планирование постов на неделю вперед
- ⏰ Автоматическая отправка по расписанию
- 📱 Управление через Telegram бота
- 🌐 Веб-интерфейс для администраторов
- 💾 Хранение в MySQL базе данных
- 📊 Статистика и мониторинг

## 🛠 Технологии

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA + Hibernate**
- **MySQL 8.0**
- **Telegram Bots API**
- **Maven**

## 📱 Команды бота

- `/start` или `/help` - Справка по командам
- `/schedule` - Инструкция по планированию поста
- `/week` - Показать посты на текущую неделю



**Возможности:**
- Создание новых постов
- Просмотр запланированных постов
- Удаление постов
- Статистика

## 📊 API Endpoints

- `GET /api/posts` - Получить все неотправленные посты
- `GET /api/posts/week` - Получить посты на неделю
- `POST /api/posts` - Создать новый пост
- `PUT /api/posts/{id}` - Обновить пост
- `DELETE /api/posts/{id}` - Удалить пост
- `GET /api/posts/stats` - Получить статистику

## 🔧 Структура проекта

src/main/java/org/example/
├── TelegramBotApplication.java    # Главный класс приложения
├── entity/
│   └── ScheduledPost.java        # Сущность поста
├── repository/
│   └── ScheduledPostRepository.java # Репозиторий для работы с БД
├── service/
│   └── ScheduledPostService.java # Бизнес-логика
├── bot/
│   └── TelegramSchedulerBot.java # Telegram бот
├── scheduler/
│   └── PostScheduler.java        # Планировщик задач
└── controller/
    └── PostController.java       # REST API контроллер


