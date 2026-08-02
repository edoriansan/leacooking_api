package com.leacooking.LeaCooking.api.sync.dto;

import com.leacooking.LeaCooking.api.sync.SyncOperation;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Data
public class SyncChangeDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String entity;
    private UUID id;
    private SyncOperation operation;
    private long version;
    private Instant updatedAt;
    private RecipeSyncPayloadDTO data;
}
