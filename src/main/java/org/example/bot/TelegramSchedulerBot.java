package org.example.bot;

import org.example.entity.ScheduledPost;
import org.example.service.ScheduledPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Logger;

@Component
public class TelegramSchedulerBot extends TelegramLongPollingBot {
    
    private static final Logger logger = Logger.getLogger(TelegramSchedulerBot.class.getName());
    
    @Value("${telegram.bot.username}")
    private String botUsername;
    
    @Value("${telegram.bot.token}")
    private String botToken;
    
    @Value("${telegram.bot.chat-id}")
    private String chatId;
    
    @Autowired
    private ScheduledPostService postService;
    
    @Override
    public String getBotUsername() {
        return botUsername;
    }
    
    @Override
    public String getBotToken() {
        return botToken;
    }
    
    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            
            logger.info("Получено сообщение: " + messageText + " от чата: " + chatId);
            
            // Обработка команд
            if (messageText.startsWith("/")) {
                handleCommand(messageText, chatId);
            } else {
                // Если это не команда, предлагаем создать пост
                sendMessage(chatId, "Используйте команды:\n" +
                    "/schedule - Запланировать новый пост\n" +
                    "/week - Показать посты на неделю\n" +
                    "/help - Показать справку");
            }
        }
    }
    
    private void handleCommand(String command, long chatId) {
        switch (command.toLowerCase()) {
            case "/start":
            case "/help":
                sendHelpMessage(chatId);
                break;
            case "/week":
                showWeekPosts(chatId);
                break;
            case "/schedule":
                sendMessage(chatId, "Для планирования поста используйте формат:\n" +
                    "Дата Время Текст\n" +
                    "Например: 25.12.2024 15:30 Привет всем!");
                break;
            default:
                // Пытаемся распарсить как запланированный пост
                if (command.contains(" ")) {
                    trySchedulePost(command, chatId);
                } else {
                    sendMessage(chatId, "Неизвестная команда. Используйте /help для справки.");
                }
        }
    }
    
    private void trySchedulePost(String text, long chatId) {
        try {
            // Простой парсинг даты и времени
            String[] parts = text.split(" ", 3);
            if (parts.length >= 3) {
                String dateStr = parts[0];
                String timeStr = parts[1];
                String message = parts[2];
                
                // Парсим дату и время (формат: DD.MM.YYYY HH:MM)
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
                LocalDateTime scheduledTime = LocalDateTime.parse(dateStr + " " + timeStr, formatter);
                
                if (scheduledTime.isBefore(LocalDateTime.now())) {
                    sendMessage(chatId, "Нельзя запланировать пост в прошлом!");
                    return;
                }
                
                ScheduledPost post = new ScheduledPost();
                post.setMessage(message);
                post.setScheduledTime(scheduledTime);
                
                postService.createPost(post);
                
                sendMessage(chatId, "Пост запланирован на " + 
                    scheduledTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
            } else {
                sendMessage(chatId, "Неверный формат. Используйте: Дата Время Текст");
            }
        } catch (Exception e) {
            logger.severe("Ошибка при планировании поста: " + e.getMessage());
            sendMessage(chatId, "Ошибка при планировании поста. Проверьте формат даты и времени.");
        }
    }
    
    private void showWeekPosts(long chatId) {
        List<ScheduledPost> posts = postService.getPostsForCurrentWeek();
        if (posts.isEmpty()) {
            sendMessage(chatId, "На этой неделе нет запланированных постов.");
            return;
        }
        
        StringBuilder sb = new StringBuilder("Посты на неделю:\n\n");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        
        for (ScheduledPost post : posts) {
            String status = post.isSent() ? "✅" : "⏰";
            sb.append(status).append(" ")
              .append(post.getScheduledTime().format(formatter))
              .append(": ")
              .append(post.getMessage())
              .append("\n");
        }
        
        sendMessage(chatId, sb.toString());
    }
    
    private void sendHelpMessage(long chatId) {
        String helpText = "🤖 Бот для планирования постов\n\n" +
            "Команды:\n" +
            "/schedule - Запланировать новый пост\n" +
            "/week - Показать посты на неделю\n" +
            "/help - Показать эту справку\n\n" +
            "Формат планирования:\n" +
            "Дата Время Текст\n" +
            "Пример: 25.12.2024 15:30 Привет всем!";
        
        sendMessage(chatId, helpText);
    }
    
    private void sendMessage(long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        
        try {
            execute(message);
        } catch (TelegramApiException e) {
            logger.severe("Ошибка при отправке сообщения: " + e.getMessage());
        }
    }
    
    // Метод для отправки запланированного поста в группу
    public void sendScheduledPost(ScheduledPost post) {
        try {
            if (post.getMediaUrl() != null && !post.getMediaUrl().isEmpty()) {
                // Отправляем медиа с текстом
                SendPhoto photo = new SendPhoto();
                photo.setChatId(chatId);
                photo.setCaption(post.getMessage());
                photo.setPhoto(new InputFile(post.getMediaUrl()));
                execute(photo);
            } else {
                // Отправляем только текст
                SendMessage message = new SendMessage();
                message.setChatId(chatId);
                message.setText(post.getMessage());
                execute(message);
            }
            
            // Отмечаем пост как отправленный
            postService.markAsSent(post.getId());
            logger.info("Пост " + post.getId() + " успешно отправлен в группу");
            
        } catch (TelegramApiException e) {
            logger.severe("Ошибка при отправке запланированного поста " + post.getId() + ": " + e.getMessage());
        }
    }
} 