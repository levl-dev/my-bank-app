package ru.yandex.practicum.mybank.transfer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yandex.practicum.mybank.transfer.entity.TransferOperation;

public interface TransferOperationRepository extends JpaRepository<TransferOperation, Long> {
}
