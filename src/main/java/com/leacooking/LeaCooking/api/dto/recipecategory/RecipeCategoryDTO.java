package com.leacooking.LeaCooking.api.dto.recipecategory;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Data
public class RecipeCategoryDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private UUID id;
    private String recipeCategoryLabel;
    private String recipeCategoryImg;
    private Instant createdAt;
    private Instant updatedAt;
    private Long version;
    private boolean deleted;
}
