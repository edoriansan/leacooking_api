package com.leacooking.LeaCooking.api.sync.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class SyncPushRequestDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String deviceId;
    private List<SyncChangeDTO> changes;
}
