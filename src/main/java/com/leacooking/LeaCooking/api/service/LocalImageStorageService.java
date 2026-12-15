package com.leacooking.LeaCooking.api.service;

import com.leacooking.LeaCooking.api.config.error.ErrorEnum;
import com.leacooking.LeaCooking.api.config.property.FileStorageProperty;
import com.leacooking.LeaCooking.api.exception.ApiException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocalImageStorageService implements ImageStorageService {

    private static final String RECIPE_IMG_SUBDIR = "recipes";
    private static final String RECIPE_IMG_URL_PREFIX = "/uploads/" + RECIPE_IMG_SUBDIR + "/";

    /**
     * Only the exact shape {@link #store} produces is accepted for deletion: this rules out
     * "..", separators or any other trick that would let a client-supplied recipeImg escape the upload dir.
     */
    private static final Pattern MANAGED_FILENAME = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.jpg");

    private final FileStorageProperty fileStorageProperty;

    @Override
    public String store(MultipartFile file) throws ApiException {
        if (file == null || file.isEmpty()) {
            throw new ApiException(ErrorEnum.E400, "Aucun fichier fourni.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !fileStorageProperty.getAllowedContentTypes().contains(contentType)) {
            throw new ApiException(ErrorEnum.E400, "Type de fichier non supporté : " + contentType);
        }

        if (file.getSize() > fileStorageProperty.getMaxFileSizeBytes()) {
            throw new ApiException(ErrorEnum.E400, "Le fichier dépasse la taille maximale autorisée");
        }

        Path recipeImgDir = recipeImgDir();
        try {
            Files.createDirectories(recipeImgDir);
        } catch (IOException e) {
            throw new ApiException(e, ErrorEnum.E500, "Impossible de créer le dossier de stockage");
        }

        String filename = UUID.randomUUID() + ".jpg";
        Path target = recipeImgDir.resolve(filename);

        try (InputStream in = file.getInputStream()) {
            Thumbnails.of(in)
                    .size(fileStorageProperty.getMaxWidthPx(), fileStorageProperty.getMaxWidthPx())
                    .outputQuality(fileStorageProperty.getJpegQuality())
                    .outputFormat("jpg")
                    .toFile(target.toFile());
        } catch (IOException e) {
            throw new ApiException(e, ErrorEnum.E500, "Erreur lors de l'enregistrement de l'image");
        }

        return RECIPE_IMG_URL_PREFIX + filename;
    }

    @Override
    public boolean isManagedPath(String relativePath) {
        return relativePath != null
                && relativePath.startsWith(RECIPE_IMG_URL_PREFIX)
                && MANAGED_FILENAME.matcher(relativePath.substring(RECIPE_IMG_URL_PREFIX.length())).matches();
    }

    @Override
    public void deleteAfterCommit(String relativePath) {
        if (!isManagedPath(relativePath)) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    delete(relativePath);
                }
            });
        } else {
            delete(relativePath);
        }
    }

    @Override
    public int deleteOrphans(Set<String> referencedPaths, Duration gracePeriod) {
        Path dir = recipeImgDir();
        if (!Files.isDirectory(dir)) {
            return 0;
        }

        Instant threshold = Instant.now().minus(gracePeriod);
        int deleted = 0;
        try (Stream<Path> files = Files.list(dir)) {
            for (Path file : (Iterable<Path>) files::iterator) {
                String relativePath = RECIPE_IMG_URL_PREFIX + file.getFileName();
                if (!isManagedPath(relativePath) || referencedPaths.contains(relativePath)) {
                    continue;
                }
                try {
                    // the grace period protects photos uploaded but not yet attached to a recipe
                    if (Files.getLastModifiedTime(file).toInstant().isBefore(threshold) && Files.deleteIfExists(file)) {
                        deleted++;
                    }
                } catch (IOException e) {
                    log.warn("Impossible de supprimer l'image orpheline {}", file, e);
                }
            }
        } catch (IOException e) {
            log.warn("Impossible de parcourir le dossier d'images {}", dir, e);
        }
        return deleted;
    }

    private void delete(String relativePath) {
        Path target = recipeImgDir().resolve(relativePath.substring(RECIPE_IMG_URL_PREFIX.length())).normalize();
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            log.warn("Impossible de supprimer le fichier image {}", target, e);
        }
    }

    private Path recipeImgDir() {
        return Path.of(fileStorageProperty.getUploadDir(), RECIPE_IMG_SUBDIR).toAbsolutePath().normalize();
    }
}
