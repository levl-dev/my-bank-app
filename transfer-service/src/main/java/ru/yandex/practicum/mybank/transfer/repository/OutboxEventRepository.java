package ru.yandex.practicum.mybank.transfer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yandex.practicum.mybank.transfer.entity.OutboxEvent;
import ru.yandex.practicum.mybank.transfer.entity.OutboxStatus;

import java.util.Collection;
import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

	List<OutboxEvent> findTop20ByStatusInAndAttemptsLessThanOrderByCreatedAtAsc(
			Collection<OutboxStatus> statuses,
			int maxAttempts
	);

}
