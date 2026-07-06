package ru.yandex.practicum.mybank.accounts.entity;

public enum OutboxStatus {
	NEW,
	IN_PROGRESS,
	SENT,
	FAILED
}
