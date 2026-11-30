
package ru.sharapov.expensetracker;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class TelegramBotService {

    private final RestClient restClient = RestClient.create();
    private final String botToken;
    private final ExpenseRepository expenseRepository;

    private long lastUpdateId = 0;

    public TelegramBotService(
            @Value("${telegram.bot.token}") String botToken,
            ExpenseRepository expenseRepository
    ) {
        this.botToken = botToken;
        this.expenseRepository = expenseRepository;
    }

    @Scheduled(fixedDelay = 2000)
    public void receiveMessages() {
        try {
            String url = "https://api.telegram.org/bot"
                    + botToken
                    + "/getUpdates?offset="
                    + (lastUpdateId + 1)
                    + "&timeout=0";

            Map response = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(Map.class);

            if (response == null || !Boolean.TRUE.equals(response.get("ok"))) {
                return;
            }

            List<Map<String, Object>> updates =
                    (List<Map<String, Object>>) response.get("result");

            if (updates == null) {
                return;
            }

            for (Map<String, Object> update : updates) {
                lastUpdateId = ((Number) update.get("update_id")).longValue();

                Map<String, Object> message =
                        (Map<String, Object>) update.get("message");

                if (message == null) {
                    continue;
                }

                String text = (String) message.getOrDefault("text", "");

                Map<String, Object> chat =
                        (Map<String, Object>) message.get("chat");

                long chatId = ((Number) chat.get("id")).longValue();

                handleMessage(chatId, text);
            }

        } catch (Exception e) {
            System.err.println("Ошибка получения сообщений: " + e.getMessage());
        }
    }

    private void handleMessage(long chatId, String text) {
        String response;

        if (text.equals("/start")) {
            response = """
                    Привет! Я бот для учёта расходов.

                    Отправляй расходы в формате:
                    кофе 250

                    Доступные команды:
                    /start — запуск бота
                    /help — помощь
                    /expenses — последние расходы
                    /stats — статистика за месяц
                    """;

        } else if (text.equals("/help")) {
            response = """
                    Как пользоваться ботом:

                    Отправь название расхода и сумму.
                    Например: кофе 250

                    /stats — статистика за месяц
                    /expenses — посмотреть последние расходы
                    """;

        } else if (text.equals("/stats")) {
            response = getMonthlyStats(chatId);

        } else if (text.equals("/expenses")) {
            List<Expense> expenses =
                    expenseRepository.findByTelegramUserIdOrderByCreatedAtDesc(chatId);

            if (expenses.isEmpty()) {
                response = "У тебя пока нет сохранённых расходов.";
            } else {
                StringBuilder builder = new StringBuilder("Последние расходы:\n\n");

                for (Expense expense : expenses.stream().limit(10).toList()) {
                    builder.append(expense.getDescription())
                            .append(" — ")
                            .append(expense.getAmount())
                            .append(" (")
                            .append(expense.getCategory())
                            .append(")")
                            .append("\n");
                }

                response = builder.toString();
            }

        } else if (text.startsWith("/")) {
            response = "Неизвестная команда. Используй /help для просмотра доступных команд.";

        } else {
            response = saveExpense(chatId, text);
        }

        sendMessage(chatId, response);
    }

    private String saveExpense(long chatId, String text) {
        String[] parts = text.trim().split("\\s+");

        if (parts.length < 2) {
            return "Неверный формат. Пример: кофе 250";
        }

        String amountText = parts[parts.length - 1];

        try {
            BigDecimal amount = new BigDecimal(amountText.replace(',', '.'));

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return "Сумма должна быть больше нуля.";
            }

            String description = String.join(
                    " ",
                    java.util.Arrays.copyOf(parts, parts.length - 1)
            );

            String category = detectCategory(description);

            Expense expense = new Expense(description, amount, chatId, category);
            expenseRepository.save(expense);

            return "Расход сохранён:\n"
                    + description + " — " + amount
                    + " (" + category + ")";

        } catch (NumberFormatException e) {
            return "Не удалось распознать сумму. Пример: кофе 250";
        }
    }

    private void sendMessage(long chatId, String text) {
        String url = "https://api.telegram.org/bot"
                + botToken
                + "/sendMessage";

        restClient.post()
                .uri(url)
                .body(Map.of(
                        "chat_id", chatId,
                        "text", text
                ))
                .retrieve()
                .toBodilessEntity();
    }

    private String getMonthlyStats(long chatId) {
        LocalDate today = LocalDate.now();

        LocalDateTime start = today
                .withDayOfMonth(1)
                .atStartOfDay();

        LocalDateTime end = today
                .plusMonths(1)
                .withDayOfMonth(1)
                .atStartOfDay();

        BigDecimal total = expenseRepository.getTotalForPeriod(
                chatId,
                start,
                end
        );

        return "Расходы за текущий месяц: " + total;
    }

    private String detectCategory(String description) {
        String value = description.toLowerCase();

        if (value.contains("кофе")
                || value.contains("еда")
                || value.contains("продукты")
                || value.contains("обед")
                || value.contains("завтрак")
                || value.contains("ужин")) {
            return "Еда";
        }

        if (value.contains("автобус")
                || value.contains("такси")
                || value.contains("метро")
                || value.contains("бензин")
                || value.contains("транспорт")) {
            return "Транспорт";
        }

        if (value.contains("кино")
                || value.contains("игра")
                || value.contains("развлечения")) {
            return "Развлечения";
        }

        if (value.contains("одежда")
                || value.contains("обувь")) {
            return "Покупки";
        }

        return "Другое";
    }
}
