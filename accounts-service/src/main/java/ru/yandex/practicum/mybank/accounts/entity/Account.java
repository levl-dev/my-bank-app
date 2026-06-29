package ru.yandex.practicum.mybank.accounts.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
public class Account {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String login;

	@Column(nullable = false)
	private String fullName;

	@Column(nullable = false)
	private LocalDate birthDate;

	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal balance;

	@Version
	private Long version;

	public Account(String login, String fullName, LocalDate birthDate, BigDecimal balance) {
		this.login = login;
		this.fullName = fullName;
		this.birthDate = birthDate;
		this.balance = balance;
	}

}
