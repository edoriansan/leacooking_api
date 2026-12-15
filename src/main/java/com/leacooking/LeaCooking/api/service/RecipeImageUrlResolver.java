package com.leacooking.LeaCooking.api.service;

import com.leacooking.LeaCooking.api.config.property.FileStorageProperty;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Converts recipeImg between what is stored in the database (a relative path such as
 * {@code /uploads/recipes/<uuid>.jpg} for our own uploads) and what clients see (an absolute URL).
 * Used by both the REST CRUD and the sync endpoints so the two always agree.
 */
@Component
@RequiredArgsConstructor
public class RecipeImageUrlResolver {

    private final FileStorageProperty fileStorageProperty;
    private final ImageStorageService imageStorageService;

    /**
     * Absolute URL of one of our uploads -> its relative path, whatever host it was built with
     * (the server's IP can change, and clients keep the URLs they were given). Anything else is kept as is.
     */
    public String toStoragePath(String recipeImg) {
        if (!StringUtils.hasText(recipeImg)) {
            return recipeImg;
        }
        if (recipeImg.startsWith("http://") || recipeImg.startsWith("https://")) {
            try {
                String path = URI.create(recipeImg).getPath();
                if (imageStorageService.isManagedPath(path)) {
                    return path;
                }
            } catch (IllegalArgumentException ignored) {
                // not a parseable URL: keep it as the client sent it
            }
        }
        return recipeImg;
    }

    /** Relative path -> absolute URL. External URLs are returned unchanged. */
    public String toPublicUrl(String recipeImg) {
        if (recipeImg == null || !recipeImg.startsWith("/")) {
            return recipeImg;
        }
        String baseUrl = publicBaseUrl();
        return baseUrl != null ? baseUrl + recipeImg : recipeImg;
    }

    /**
     * The configured base URL, or, when none is configured, the one the client used to reach this
     * request (so a phone on the LAN and an emulator each get a URL they can open).
     */
    private String publicBaseUrl() {
        String configured = fileStorageProperty.getPublicBaseUrl();
        if (StringUtils.hasText(configured)) {
            return StringUtils.trimTrailingCharacter(configured, '/');
        }
        if (RequestContextHolder.getRequestAttributes() != null) {
            return ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        }
        return null;
    }
}
