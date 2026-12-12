package edu.cpp.reellog.fishing;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;

import java.util.*;

interface DiaryRepository extends JpaRepository<DiaryEntry, String> {
    List<DiaryEntry> findByOwnerOrderByCaughtDateDesc(String owner);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DiaryEntry d where d.id=:id and d.owner=:owner")
    Optional<DiaryEntry> lockOwned(
            @org.springframework.data.repository.query.Param("id") String id,
            @org.springframework.data.repository.query.Param("owner") String owner);
}
