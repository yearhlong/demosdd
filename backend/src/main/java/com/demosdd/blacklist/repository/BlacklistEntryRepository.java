package com.demosdd.blacklist.repository;

import com.demosdd.blacklist.domain.BlacklistEntry;
import com.demosdd.blacklist.domain.BlacklistType;
import com.demosdd.blacklist.domain.RecordStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface BlacklistEntryRepository extends JpaRepository<BlacklistEntry, Long> {

    @Query("""
            SELECT e FROM BlacklistEntry e
            WHERE e.status = :status
              AND (:blacklistType IS NULL OR e.blacklistType = :blacklistType)
              AND (
                    :keyword IS NULL OR :keyword = ''
                    OR LOWER(e.brNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(e.reason) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  )
            """)
    Page<BlacklistEntry> findActiveEntries(
            @Param("status") RecordStatus status,
            @Param("keyword") String keyword,
            @Param("blacklistType") BlacklistType blacklistType,
            Pageable pageable);

    boolean existsByBrNumberAndBlacklistTypeAndStatus(
            String brNumber, BlacklistType blacklistType, RecordStatus status);

    Optional<BlacklistEntry> findByIdAndStatus(Long id, RecordStatus status);
}
