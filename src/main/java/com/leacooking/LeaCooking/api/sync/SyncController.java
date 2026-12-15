package com.leacooking.LeaCooking.api.sync;

import com.leacooking.LeaCooking.api.sync.dto.SyncPullResponseDTO;
import com.leacooking.LeaCooking.api.sync.dto.SyncPushRequestDTO;
import com.leacooking.LeaCooking.api.sync.dto.SyncPushResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequiredArgsConstructor
@RequestMapping("/sync")
public class SyncController {

    private final SyncService syncService;

    @PostMapping("/push")
    public ResponseEntity<SyncPushResponseDTO> push(@RequestBody SyncPushRequestDTO request) {
        return ResponseEntity.ok(syncService.push(request));
    }

    @GetMapping("/pull")
    public ResponseEntity<SyncPullResponseDTO> pull(@RequestParam(required = false) String lastSyncDate) {
        Instant since = lastSyncDate != null ? Instant.parse(lastSyncDate) : null;
        return ResponseEntity.ok(syncService.pull(since));
    }
}
