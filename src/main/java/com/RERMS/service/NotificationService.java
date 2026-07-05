package com.RERMS.service;

import com.RERMS.model.Notification;
import com.RERMS.model.NotificationStatus;
import com.RERMS.model.User;
import com.RERMS.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public Notification createNotification(Notification notification) {
        notification.setStatus(NotificationStatus.UNREAD);
        return notificationRepository.save(notification);
    }

    public Optional<Notification> findById(Long id) {
        return notificationRepository.findById(id);
    }

    public List<Notification> findByUser(User user) {
        return notificationRepository.findByUser(user);
    }

    public List<Notification> findUnreadNotifications(User user) {
        return notificationRepository.findByUserAndStatus(user, NotificationStatus.UNREAD);
    }

    public long countUnreadNotifications(User user) {
        return notificationRepository.countByUserAndStatus(user, NotificationStatus.UNREAD);
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public Notification updateNotification(Notification notification) {
        return notificationRepository.save(notification);
    }

    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }

    public void markAsRead(Long notificationId) {
        Optional<Notification> notification = notificationRepository.findById(notificationId);
        if (notification.isPresent()) {
            notification.get().setStatus(NotificationStatus.READ);
            notificationRepository.save(notification.get());
        }
    }

    public void markAllAsRead(User user) {
        List<Notification> unreadNotifications = findUnreadNotifications(user);
        for (Notification notification : unreadNotifications) {
            notification.setStatus(NotificationStatus.READ);
            notificationRepository.save(notification);
        }
    }
}

