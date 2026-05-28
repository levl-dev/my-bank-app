package ru.yandex.practicum.mybank.cash.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yandex.practicum.mybank.cash.entity.CashOperation;

public interface CashOperationRepository extends JpaRepository<CashOperation, Long> {
}
