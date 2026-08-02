package com.leacooking.LeaCooking.api.sync;

import com.leacooking.LeaCooking.api.sync.entity.SyncLogEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class SyncLogService {

    private final SyncLogRepository syncLogRepository;

    public void record(String entityName, UUID entityId, SyncOperation operation, long version, String deviceId) {
        SyncLogEntity log = new SyncLogEntity();
        log.setEntityName(entityName);
        log.setEntityId(entityId);
        log.setOperation(operation.name());
        log.setVersion(version);
        log.setDeviceId(deviceId);
        syncLogRepository.save(log);
    }
}
