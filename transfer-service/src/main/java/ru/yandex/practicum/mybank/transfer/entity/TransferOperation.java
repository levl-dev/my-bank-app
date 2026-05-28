package ru.yandex.practicum.mybank.transfer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfer_operations")
@Getter
@Setter
@NoArgsConstructor
public class TransferOperation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "from_login", nullable = false, length = 100)
	private String fromLogin;

	@Column(name = "to_login", nullable = false, length = 100)
	private String toLogin;

	@Column(nullable = false)
	private BigDecimal amount;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	public TransferOperation(String fromLogin, String toLogin, BigDecimal amount, LocalDateTime createdAt) {
		this.fromLogin = fromLogin;
		this.toLogin = toLogin;
		this.amount = amount;
		this.createdAt = createdAt;
	}

}
