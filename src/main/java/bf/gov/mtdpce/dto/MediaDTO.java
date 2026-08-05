package bf.gov.mtdpce.dto;

import bf.gov.mtdpce.entity.MediaKind;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MediaDTO {

    private Long id;
    private String title;
    private String description;
    private String fileUrl;
    private String thumbnailUrl;
    private MediaKind mediaType;

    private Long albumId;
    private String albumTitle;

    private String category;
    private String tags;
    private Boolean isPublic;
    private Integer displayOrder;
    private Long viewCount;
    private Long downloadCount;
    private Long fileSize;
    private String mimeType;
    private Integer duration;
    private Integer width;
    private Integer height;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Long createdById;
    private String createdByUsername;
}