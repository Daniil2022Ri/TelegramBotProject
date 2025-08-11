package org.example.service;

import org.example.entity.ScheduledPost;
import org.example.repository.ScheduledPostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.logging.Level;

@Service
@Transactional
public class ScheduledPostService {
    
    private static final Logger logger = Logger.getLogger(ScheduledPostService.class.getName());
    
    @Autowired
    private ScheduledPostRepository postRepository;
    
    // Создать новый запланированный пост
    public ScheduledPost createPost(ScheduledPost post) {
        logger.info("Создаем новый запланированный пост на время: " + post.getScheduledTime());
        return postRepository.save(post);
    }
    
    // Получить все посты на текущую неделю
    public List<ScheduledPost> getPostsForCurrentWeek() {
        LocalDateTime startOfWeek = LocalDateTime.now().with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        LocalDateTime endOfWeek = startOfWeek.plusDays(7);
        
        logger.info("Получаем посты на неделю с " + startOfWeek + " по " + endOfWeek);
        return postRepository.findPostsForWeek(startOfWeek, endOfWeek);
    }
    
    // Получить все неотправленные посты
    public List<ScheduledPost> getUnsentPosts() {
        return postRepository.findBySentFalseOrderByScheduledTimeAsc();
    }
    
    // Получить посты, которые нужно отправить сейчас
    public List<ScheduledPost> getPostsToSend() {
        LocalDateTime now = LocalDateTime.now();
        logger.info("Проверяем посты для отправки в " + now);
        return postRepository.findPostsToSend(now);
    }
    
    // Отметить пост как отправленный
    public void markAsSent(Long postId) {
        Optional<ScheduledPost> postOpt = postRepository.findById(postId);
        if (postOpt.isPresent()) {
            ScheduledPost post = postOpt.get();
            post.setSent(true);
            postRepository.save(post);
            logger.info("Пост " + postId + " отмечен как отправленный");
        }
    }
    
    // Удалить пост
    public void deletePost(Long postId) {
        postRepository.deleteById(postId);
        logger.info("Пост " + postId + " удален");
    }
    
    // Обновить пост
    public ScheduledPost updatePost(ScheduledPost post) {
        if (postRepository.existsById(post.getId())) {
            logger.info("Обновляем пост " + post.getId());
            return postRepository.save(post);
        }
        throw new RuntimeException("Пост с ID " + post.getId() + " не найден");
    }
} 