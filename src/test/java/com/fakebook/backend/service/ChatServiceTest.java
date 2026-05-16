package com.fakebook.backend.service;

import com.fakebook.backend.entity.*;
import com.fakebook.backend.repository.*;
import com.fakebook.backend.service.impl.ChatServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class ChatServiceTest {

    @Autowired
    private ChatService chatService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Test
    public void testCreateAndGetConversation() {
        // Assume users exist or create them
        User user1 = userRepository.findByUsername("admin").orElse(null);
        User user2 = userRepository.findByUsername("user").orElse(null);

        if (user1 == null || user2 == null) return; // Skip if no test users

        // Create private conversation
        var conv = chatService.getOrCreatePrivateConversation(user1.getId(), user2.getId());
        assertNotNull(conv);
        assertEquals(ConversationType.PRIVATE, conv.getType());

        // Send a message
        var msg = chatService.sendMessage(conv.getId(), user1.getId(), "Hello Test", null, null, MessageType.TEXT);
        assertNotNull(msg);
        assertEquals("Hello Test", msg.getContent());

        // Check messages
        var messages = chatService.getMessages(conv.getId(), user1.getId(), null);
        assertTrue(messages.getTotalElements() > 0);
    }
}
