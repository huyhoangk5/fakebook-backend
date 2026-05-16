package com.fakebook.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public void sendFriendRequestNotification(String username) {
        messagingTemplate.convertAndSendToUser(
            username,
            "/queue/friend-requests",
            "NEW_REQUEST"
        );
    }
}
