package org.example.repository;

import org.example.entity.ScheduledPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ScheduledPostRepository extends JpaRepository<ScheduledPost, Long> {
    
    // Найти все посты, которые нужно отправить в указанное время
    @Query("SELECT p FROM ScheduledPost p WHERE p.scheduledTime <= :currentTime AND p.sent = false ORDER BY p.scheduledTime")
    List<ScheduledPost> findPostsToSend(@Param("currentTime") LocalDateTime currentTime);
    
    // Найти посты на определенную неделю
    @Query("SELECT p FROM ScheduledPost p WHERE p.scheduledTime BETWEEN :startOfWeek AND :endOfWeek ORDER BY p.scheduledTime")
    List<ScheduledPost> findPostsForWeek(@Param("startOfWeek") LocalDateTime startOfWeek, 
                                        @Param("endOfWeek") LocalDateTime endOfWeek);
    
    // Найти неотправленные посты
    List<ScheduledPost> findBySentFalseOrderByScheduledTimeAsc();
    
    // Найти посты по статусу отправки
    List<ScheduledPost> findBySent(boolean sent);
} 