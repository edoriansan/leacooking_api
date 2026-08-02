package com.leacooking.LeaCooking.api.sync;

import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Pure decision logic for the optimistic-concurrency + last-write-wins conflict strategy
 * Holds no state and performs no I/O so the rule can be reasoned about (and tested) in isolation
 * from the persistence side handled by {@link SyncChangeApplier}
 */
@Component
public class SyncConflictResolver {

    public enum Decision {
        APPLY,
        APPLY_CLIENT_WINS,
        CONFLICT_SERVER_WINS,
        CONFLICT_NOT_FOUND
    }

    public Decision resolve(boolean existsOnServer,
                             long clientVersion,
                             long serverVersion,
                             Instant clientUpdatedAt,
                             Instant serverUpdatedAt,
                             boolean isCreate) {
        if (!existsOnServer) {
            return isCreate ? Decision.APPLY : Decision.CONFLICT_NOT_FOUND;
        }

        if (clientVersion == serverVersion) {
            return Decision.APPLY;
        }

        if (clientVersion < serverVersion) {
            boolean clientWins = clientUpdatedAt != null
                    && serverUpdatedAt != null
                    && clientUpdatedAt.isAfter(serverUpdatedAt);
            return clientWins ? Decision.APPLY_CLIENT_WINS : Decision.CONFLICT_SERVER_WINS;
        }

        // clientVersion > serverVersion should not happen in normal operation, treat defensively as a conflict
        return Decision.CONFLICT_SERVER_WINS;
    }
}
