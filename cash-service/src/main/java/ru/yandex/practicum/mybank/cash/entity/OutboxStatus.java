package ru.yandex.practicum.mybank.cash.entity;

public enum OutboxStatus {
	NEW,
	IN_PROGRESS,
	SENT,
	FAILED
}
