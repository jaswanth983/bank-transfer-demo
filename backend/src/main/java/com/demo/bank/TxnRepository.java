package com.demo.bank;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TxnRepository extends JpaRepository<Txn, Long> {
    List<Txn> findByFromIdOrToIdOrderByIdDesc(Long fromId, Long toId);
}
