package com.leacooking.LeaCooking.api.service;

import com.leacooking.LeaCooking.api.config.property.FileStorageProperty;
import com.leacooking.LeaCooking.api.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * Removes uploaded photos that no live recipe references: uploads never attached to a recipe,
 * and images replaced or deleted through sync pushes.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrphanImageCleanupJob {

    private final RecipeRepository recipeRepository;
    private final ImageStorageService imageStorageService;
    private final FileStorageProperty fileStorageProperty;

    @Scheduled(cron = "${app.file-storage.orphan-cleanup-cron:0 0 4 * * *}")
    public void cleanup() {
        Set<String> referenced = new HashSet<>(recipeRepository.findActiveRecipeImgs());
        int deleted = imageStorageService.deleteOrphans(referenced, fileStorageProperty.getOrphanGracePeriod());
        if (deleted > 0) {
            log.info("{} image(s) orpheline(s) supprimée(s)", deleted);
        }
    }
}
