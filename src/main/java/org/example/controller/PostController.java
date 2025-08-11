package org.example.controller;

import org.example.entity.ScheduledPost;
import org.example.service.ScheduledPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "*") // Разрешаем CORS для веб-интерфейса
public class PostController {
    
    private static final Logger logger = Logger.getLogger(PostController.class.getName());
    
    @Autowired
    private ScheduledPostService postService;
    
    // Получить все посты
    @GetMapping
    public ResponseEntity<List<ScheduledPost>> getAllPosts() {
        logger.info("Получен запрос на получение всех постов");
        List<ScheduledPost> posts = postService.getUnsentPosts();
        return ResponseEntity.ok(posts);
    }
    
    // Получить посты на текущую неделю
    @GetMapping("/week")
    public ResponseEntity<List<ScheduledPost>> getWeekPosts() {
        logger.info("Получен запрос на получение постов на неделю");
        List<ScheduledPost> posts = postService.getPostsForCurrentWeek();
        return ResponseEntity.ok(posts);
    }
    
    // Получить пост по ID
    @GetMapping("/{id}")
    public ResponseEntity<ScheduledPost> getPostById(@PathVariable Long id) {
        logger.info("Получен запрос на получение поста с ID: " + id);
        try {
            // Здесь нужно добавить метод в сервис для получения поста по ID
            // Пока возвращаем заглушку
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.severe("Ошибка при получении поста: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    // Создать новый пост
    @PostMapping
    public ResponseEntity<ScheduledPost> createPost(@RequestBody ScheduledPost post) {
        logger.info("Получен запрос на создание поста: " + post.getMessage());
        
        try {
            // Проверяем, что время планирования в будущем
            if (post.getScheduledTime().isBefore(LocalDateTime.now())) {
                return ResponseEntity.badRequest().build();
            }
            
            ScheduledPost createdPost = postService.createPost(post);
            logger.info("Пост успешно создан с ID: " + createdPost.getId());
            return ResponseEntity.ok(createdPost);
            
        } catch (Exception e) {
            logger.severe("Ошибка при создании поста: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // Обновить пост
    @PutMapping("/{id}")
    public ResponseEntity<ScheduledPost> updatePost(@PathVariable Long id, @RequestBody ScheduledPost post) {
        logger.info("Получен запрос на обновление поста с ID: " + id);
        
        try {
            post.setId(id);
            ScheduledPost updatedPost = postService.updatePost(post);
            return ResponseEntity.ok(updatedPost);
            
        } catch (Exception e) {
            logger.severe("Ошибка при обновлении поста: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    // Удалить пост
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        logger.info("Получен запрос на удаление поста с ID: " + id);
        
        try {
            postService.deletePost(id);
            return ResponseEntity.ok().build();
            
        } catch (Exception e) {
            logger.severe("Ошибка при удалении поста: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    // Получить статистику
    @GetMapping("/stats")
    public ResponseEntity<String> getStats() {
        logger.info("Получен запрос на получение статистики");
        
        try {
            List<ScheduledPost> unsentPosts = postService.getUnsentPosts();
            List<ScheduledPost> weekPosts = postService.getPostsForCurrentWeek();
            
            String stats = String.format(
                "Статистика постов:\n" +
                "Неотправленных постов: %d\n" +
                "Постов на неделю: %d",
                unsentPosts.size(),
                weekPosts.size()
            );
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            logger.severe("Ошибка при получении статистики: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
} 