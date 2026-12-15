package com.leacooking.LeaCooking.api.sync.dto;

import com.leacooking.LeaCooking.api.dto.recipe.RecipeResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SyncConflictDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private UUID id;
    /** NOT_FOUND | SERVER_WINS | UNSUPPORTED_ENTITY */
    private String reason;
    /** server's current state to overwrite the client's local copy with. null for NOT_FOUND/UNSUPPORTED_ENTITY */
    private RecipeResponseDTO serverState;
}
