package com.RERMS.controller;

import com.RERMS.model.User;
import com.RERMS.service.NotificationService;
import com.RERMS.util.SessionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/notifications/unread-count")
    public long getUnreadCount() {
        User user = SessionManager.getCurrentUser();
        if (user != null) {
            return notificationService.countUnreadNotifications(user);
        }
        return 0;
    }
}
