package ru.yandex.practicum.mybank.transfer.entity;

public enum OutboxStatus {
	NEW,
	IN_PROGRESS,
	SENT,
	FAILED
}
