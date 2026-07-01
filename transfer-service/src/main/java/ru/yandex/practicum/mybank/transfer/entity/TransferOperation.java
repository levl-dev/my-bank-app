package ru.yandex.practicum.mybank.transfer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal amount;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 50)
	private OperationStatus status;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	public TransferOperation(String fromLogin, String toLogin, BigDecimal amount, LocalDateTime createdAt) {
		this(fromLogin, toLogin, amount, OperationStatus.COMPLETED, createdAt, createdAt);
	}

	public TransferOperation(
			String fromLogin,
			String toLogin,
			BigDecimal amount,
			OperationStatus status,
			LocalDateTime createdAt,
			LocalDateTime updatedAt
	) {
		this.fromLogin = fromLogin;
		this.toLogin = toLogin;
		this.amount = amount;
		this.status = status;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

}
