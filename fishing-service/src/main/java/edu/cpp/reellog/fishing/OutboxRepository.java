package edu.cpp.reellog.fishing;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
interface OutboxRepository extends JpaRepository<OutboxMessage,Long> { List<OutboxMessage> findTop20ByOrderByIdAsc(); }