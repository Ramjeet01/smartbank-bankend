package com.smartbank.smartbank.repository;

import com.smartbank.smartbank.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    Page<Notification> findByUserEmailOrderByCreatedAtDesc(
            String email,
            Pageable pageable
    );

    Long countByUserEmailAndIsReadFalse(String email);

    Optional<Notification> findByIdAndUserEmail(
            Long id,
            String email
    );

    void deleteByIdAndUserEmail(Long id, String email);

    @Modifying
    @Query("""
        UPDATE Notification n
        SET n.isRead = true
        WHERE n.user.email = :email
        AND n.isRead = false
        """)
    int markAllAsReadByUserEmail(@Param("email") String email);
}