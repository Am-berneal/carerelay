package com.carerelay.repository;

import com.carerelay.model.LedgerBlock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LedgerRepository extends JpaRepository<LedgerBlock, Long> {
    Optional<LedgerBlock> findTopByOrderByIndexNoDesc();
    List<LedgerBlock> findAllByOrderByIndexNoAsc();
    List<LedgerBlock> findTop60ByOrderByIndexNoDesc();
    Optional<LedgerBlock> findTopByRecordRefOrderByIndexNoDesc(String recordRef);
}
