package ru.yandex.practicum.mybank.notifications.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yandex.practicum.mybank.notifications.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
