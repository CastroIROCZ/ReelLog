package edu.cpp.reellog.fishing;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

interface OutboxRepository extends JpaRepository<OutboxMessage, Long> {
    List<OutboxMessage> findTop20ByOrderByIdAsc();
}
