package com.bibliotech.notification.service;

import com.bibliotech.notification.dto.NotificationRequest;
import com.bibliotech.notification.entity.Notification;
import com.bibliotech.notification.entity.NotificationType;
import com.bibliotech.notification.exception.ResourceNotFoundException;
import com.bibliotech.notification.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void create_shouldPersistNotificationAsUnread() {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(12L);
        request.setMessage("Your book is due soon");
        request.setType(NotificationType.DUE_SOON);
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = notificationService.create(request);

        assertEquals(12L, response.getUserId());
        assertEquals("Your book is due soon", response.getMessage());
        assertEquals(NotificationType.DUE_SOON, response.getType());
        assertFalse(response.isRead());
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void markRead_shouldPersistReadState() {
        Notification notification = new Notification();
        notification.setId(5L);
        notification.setUserId(12L);
        notification.setMessage("Your book is due soon");
        notification.setType(NotificationType.DUE_SOON);
        when(notificationRepository.findById(5L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = notificationService.markRead(5L);

        assertTrue(response.isRead());
        verify(notificationRepository).save(notification);
    }

    @Test
    void markRead_shouldThrowNotFound_whenNotificationDoesNotExist() {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> notificationService.markRead(99L));
    }
}