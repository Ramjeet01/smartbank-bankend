package com.smartbank.smartbank.service;

import com.smartbank.smartbank.dto.NotificationResponse;
import com.smartbank.smartbank.entity.Notification;
import com.smartbank.smartbank.entity.User;
import com.smartbank.smartbank.enums.NotificationType;
import com.smartbank.smartbank.repository.NotificationRepository;
import com.smartbank.smartbank.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional
    public void createNotification(
            String email,
            String title,
            String message,
            NotificationType type
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        Notification notification = new Notification();

        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setUser(user);

        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotifications(
            String email,
            int page,
            int size
    ) {

        if (page < 0 || size < 1 || size > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination values"
            );
        }

        return notificationRepository
                .findByUserEmailOrderByCreatedAtDesc(
                        email,
                        PageRequest.of(page, size)
                )
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Long getUnreadCount(String email) {

        return notificationRepository
                .countByUserEmailAndIsReadFalse(email);
    }

    @Transactional
    public void markAsRead(Long notificationId, String email) {

        Notification notification =
                notificationRepository.findByIdAndUserEmail(
                        notificationId,
                        email
                ).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"
                ));

        notification.setRead(true);

        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(String email) {

        notificationRepository.markAllAsReadByUserEmail(email);
    }


    @Transactional
    public void deleteNotification(Long notificationId, String email) {

        Notification notification =
                notificationRepository.findByIdAndUserEmail(
                        notificationId,
                        email
                ).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"
                ));

        notificationRepository.delete(notification);
    }

    private NotificationResponse mapToResponse(
            Notification notification
    ) {

        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}