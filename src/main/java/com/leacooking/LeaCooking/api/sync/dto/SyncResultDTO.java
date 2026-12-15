package com.leacooking.LeaCooking.api.sync.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SyncResultDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private UUID id;
    private long version;
    // Not null only when the client's "write" was applied despite a stale version via last-write-wins
    private String resolvedBy;
}
