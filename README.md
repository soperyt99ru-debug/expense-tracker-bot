# Expense Tracker Bot

Telegram-бот для учёта личных расходов, разработанный на Java и Spring Boot. Позволяет добавлять расходы, автоматически определять их категории и просматривать статистику за текущий месяц.

## Возможности

- Добавление расходов через Telegram.
- Автоматическое определение категории расхода.
- Просмотр последних расходов.
- Подсчёт общей суммы расходов за текущий месяц.
- Хранение данных в PostgreSQL.
- Сохранение данных между перезапусками приложения.
- Запуск PostgreSQL через Docker Compose.

## Используемые технологии

- Java 21
- Spring Boot 4
- Spring Data JPA
- PostgreSQL
- Maven
- Docker и Docker Compose
- Telegram Bot API

## Команды бота

| Команда | Описание |
|---|---|
| `/start` | Запуск бота |
| `/help` | Список доступных команд |
| `/expenses` | Просмотр последних расходов |
| `/stats` | Статистика расходов за текущий месяц |

Чтобы добавить расход, отправь сообщение в формате:

```text
кофе 250
автобус 80
продукты 1200
```

Бот автоматически определяет описание и сумму расхода, а также назначает категорию.

Поддерживаемые категории:

- Еда
- Транспорт
- Развлечения
- Покупки
- Другое

## Запуск проекта

### Требования

- Java 21 или выше
- Docker Desktop
- Токен Telegram-бота

### 1. Клонирование репозитория

```bash
git clone https://github.com/soperyt99ru-debug/expense-tracker-bot.git
cd expense-tracker-bot
```

### 2. Настройка переменных окружения

В корневой папке проекта создай файл `.env`:

```env
DB_PASSWORD=пароль_базы_данных
TELEGRAM_BOT_TOKEN=токен_telegram_бота
TELEGRAM_BOT_USERNAME=имя_твоего_бота
```

Укажи собственные значения вместо примеров.

**Важно:** не публикуй файл `.env` и никому не передавай токен Telegram-бота.

### 3. Запуск PostgreSQL

```bash
docker compose up -d
```

Docker Compose запустит контейнер PostgreSQL и создаст необходимую базу данных.

### 4. Запуск приложения

Для Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Для Linux и macOS:

```bash
./mvnw spring-boot:run
```

После запуска приложение подключится к PostgreSQL и начнёт получать сообщения от Telegram.

## Структура базы данных

Для хранения расходов используется PostgreSQL.

Каждая запись содержит:

- ID расхода.
- Описание.
- Сумму.
- ID пользователя Telegram.
- Категорию.
- Дату и время создания.

Для взаимодействия с базой данных используется Spring Data JPA.

## Структура проекта

```text
expense-tracker-bot
├── src
│   ├── main
│   │   ├── java
│   │   │   └── ru/sharapov/expensetracker
│   │   │       ├── Expense.java
│   │   │       ├── ExpenseRepository.java
│   │   │       ├── TelegramBotService.java
│   │   │       └── ExpenseTrackerBotApplication.java
│   │   └── resources
│   │       └── application.properties
│   └── test
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Автор

Проект разработан в рамках изучения Java, Spring Boot, PostgreSQL, Docker и интеграции с Telegram Bot API.