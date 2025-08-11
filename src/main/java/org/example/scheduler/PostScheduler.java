package org.example.scheduler;

import org.example.bot.TelegramSchedulerBot;
import org.example.entity.ScheduledPost;
import org.example.service.ScheduledPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.logging.Logger;

@Component
@Transactional
public class PostScheduler {
    
    private static final Logger logger = Logger.getLogger(PostScheduler.class.getName());
    
    @Autowired
    private ScheduledPostService postService;
    
    @Autowired
    private TelegramSchedulerBot bot;
    
    // Проверяем посты каждую минуту
    @Scheduled(fixedRate = 60000) // 60000 миллисекунд = 1 минута
    public void checkAndSendScheduledPosts() {
        logger.fine("Проверяем запланированные посты для отправки...");
        
        try {
            List<ScheduledPost> postsToSend = postService.getPostsToSend();
            
            if (!postsToSend.isEmpty()) {
                logger.info("Найдено " + postsToSend.size() + " постов для отправки");
                
                for (ScheduledPost post : postsToSend) {
                    logger.info("Отправляем пост " + post.getId() + ": " + post.getMessage());
                    bot.sendScheduledPost(post);
                    
                    // Небольшая задержка между отправками, чтобы не перегружать Telegram API
                    try {
                        Thread.sleep(1000); // 1 секунда задержки
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        logger.warning("Поток планировщика прерван");
                        break;
                    }
                }
            }
        } catch (Exception e) {
            logger.severe("Ошибка при проверке и отправке запланированных постов: " + e.getMessage());
        }
    }
    
    // Ежедневная очистка старых отправленных постов (в 3:00 утра)
    @Scheduled(cron = "0 0 3 * * ?") // cron выражение: каждый день в 3:00
    public void cleanupOldPosts() {
        logger.info("Запускаем ежедневную очистку старых постов...");
        
        try {
            // Здесь можно добавить логику для удаления старых отправленных постов
            // Например, удалять посты старше 30 дней
            logger.info("Очистка старых постов завершена");
        } catch (Exception e) {
            logger.severe("Ошибка при очистке старых постов: " + e.getMessage());
        }
    }
    
    // Проверка состояния бота каждые 5 минут
    @Scheduled(fixedRate = 300000) // 5 минут
    public void healthCheck() {
        logger.fine("Выполняем проверку состояния бота...");
        
        try {
            // Проверяем количество неотправленных постов
            List<ScheduledPost> unsentPosts = postService.getUnsentPosts();
            logger.info("Текущее количество неотправленных постов: " + unsentPosts.size());
            
            // Здесь можно добавить дополнительные проверки состояния
            // Например, проверку подключения к базе данных, Telegram API и т.д.
            
        } catch (Exception e) {
            logger.severe("Ошибка при проверке состояния бота: " + e.getMessage());
        }
    }
} 