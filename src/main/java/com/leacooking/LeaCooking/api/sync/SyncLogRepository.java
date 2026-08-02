package com.leacooking.LeaCooking.api.sync;

import com.leacooking.LeaCooking.api.sync.entity.SyncLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface SyncLogRepository extends JpaRepository<SyncLogEntity, UUID> {
    List<SyncLogEntity> findByCreatedAtAfterOrderByCreatedAtAsc(Instant since);
}
