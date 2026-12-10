package com.leacooking.LeaCooking.api.config.property;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.io.Serial;
import java.io.Serializable;
import java.time.Duration;
import java.util.List;

@Validated
@ConfigurationProperties(prefix = "app.file-storage")
@Getter
@Setter
public class FileStorageProperty implements Serializable {

    @Serial
    private static final long serialVersionUID = 1;

    private String uploadDir;
    private String publicBaseUrl;
    private Integer maxWidthPx;
    private Float jpegQuality;
    private Long maxFileSizeBytes;
    private List<String> allowedContentTypes;
    /** cron of the orphan image cleanup (default: every day at 4am) */
    private String orphanCleanupCron;
    /** an unreferenced image younger than this is kept: it may have just been uploaded and not attached yet */
    private Duration orphanGracePeriod = Duration.ofHours(24);
}
