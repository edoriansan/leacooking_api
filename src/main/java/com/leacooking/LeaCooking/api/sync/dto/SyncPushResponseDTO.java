package com.leacooking.LeaCooking.api.sync.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SyncPushResponseDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private List<SyncResultDTO> success;
    private List<SyncConflictDTO> conflicts;
}
