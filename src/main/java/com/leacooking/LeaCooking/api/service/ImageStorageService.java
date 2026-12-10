package com.leacooking.LeaCooking.api.service;

import com.leacooking.LeaCooking.api.exception.ApiException;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.Set;

public interface ImageStorageService {

    /** Stores the image and returns its relative path (e.g. {@code /uploads/recipes/<uuid>.jpg}). */
    String store(MultipartFile file) throws ApiException;

    /** True if the value is a path this service generated (and therefore may delete). */
    boolean isManagedPath(String relativePath);

    /**
     * Deletes the file once the current transaction has committed, or immediately if there is none.
     * A rolled-back transaction leaves the file in place.
     */
    void deleteAfterCommit(String relativePath);

    /**
     * Deletes stored files that are not in {@code referencedPaths} and are older than {@code gracePeriod}.
     *
     * @return number of files deleted
     */
    int deleteOrphans(Set<String> referencedPaths, Duration gracePeriod);
}
