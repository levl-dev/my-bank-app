package ru.yandex.practicum.mybank.notifications.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
public class Notification {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "recipient_login", nullable = false, length = 100)
	private String recipientLogin;

	@Column(nullable = false, length = 100)
	private String type;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String message;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	public Notification(String recipientLogin, String type, String message, LocalDateTime createdAt) {
		this.recipientLogin = recipientLogin;
		this.type = type;
		this.message = message;
		this.createdAt = createdAt;
	}

}
