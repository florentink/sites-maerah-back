package bf.gov.mtdpce.mapper;

import bf.gov.mtdpce.dto.MediaDTO;
import bf.gov.mtdpce.entity.Album;
import bf.gov.mtdpce.entity.Media;
import bf.gov.mtdpce.entity.User;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-08-06T11:37:17+0000",
    comments = "version: 1.6.3, compiler: Eclipse JDT (IDE) 3.46.100.v20260624-0231, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class MediaMapperImpl implements MediaMapper {

    @Override
    public MediaDTO toDto(Media media) {
        if ( media == null ) {
            return null;
        }

        MediaDTO.MediaDTOBuilder mediaDTO = MediaDTO.builder();

        mediaDTO.albumId( mediaAlbumId( media ) );
        mediaDTO.albumTitle( mediaAlbumName( media ) );
        mediaDTO.createdById( mediaCreatedById( media ) );
        mediaDTO.createdByUsername( mediaCreatedByUsername( media ) );
        mediaDTO.category( media.getCategory() );
        mediaDTO.createdAt( media.getCreatedAt() );
        mediaDTO.description( media.getDescription() );
        mediaDTO.displayOrder( media.getDisplayOrder() );
        mediaDTO.downloadCount( media.getDownloadCount() );
        mediaDTO.duration( media.getDuration() );
        mediaDTO.fileSize( media.getFileSize() );
        mediaDTO.fileUrl( media.getFileUrl() );
        mediaDTO.height( media.getHeight() );
        mediaDTO.id( media.getId() );
        mediaDTO.isPublic( media.getIsPublic() );
        mediaDTO.mediaType( media.getMediaType() );
        mediaDTO.mimeType( media.getMimeType() );
        mediaDTO.tags( media.getTags() );
        mediaDTO.thumbnailUrl( media.getThumbnailUrl() );
        mediaDTO.title( media.getTitle() );
        mediaDTO.updatedAt( media.getUpdatedAt() );
        mediaDTO.viewCount( media.getViewCount() );
        mediaDTO.width( media.getWidth() );

        return mediaDTO.build();
    }

    @Override
    public List<MediaDTO> toDtoList(List<Media> mediaList) {
        if ( mediaList == null ) {
            return null;
        }

        List<MediaDTO> list = new ArrayList<MediaDTO>( mediaList.size() );
        for ( Media media : mediaList ) {
            list.add( toDto( media ) );
        }

        return list;
    }

    @Override
    public Media toEntity(MediaDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Media media = new Media();

        media.setId( dto.getId() );
        media.setTitle( dto.getTitle() );
        media.setDescription( dto.getDescription() );
        media.setFileUrl( dto.getFileUrl() );
        media.setThumbnailUrl( dto.getThumbnailUrl() );
        media.setMediaType( dto.getMediaType() );
        media.setCategory( dto.getCategory() );
        media.setTags( dto.getTags() );
        media.setIsPublic( dto.getIsPublic() );
        media.setDisplayOrder( dto.getDisplayOrder() );
        media.setViewCount( dto.getViewCount() );
        media.setDownloadCount( dto.getDownloadCount() );
        media.setFileSize( dto.getFileSize() );
        media.setMimeType( dto.getMimeType() );
        media.setDuration( dto.getDuration() );
        media.setWidth( dto.getWidth() );
        media.setHeight( dto.getHeight() );

        return media;
    }

    @Override
    public void updateEntityFromDto(MediaDTO dto, Media entity) {
        if ( dto == null ) {
            return;
        }

        if ( dto.getTitle() != null ) {
            entity.setTitle( dto.getTitle() );
        }
        if ( dto.getDescription() != null ) {
            entity.setDescription( dto.getDescription() );
        }
        if ( dto.getFileUrl() != null ) {
            entity.setFileUrl( dto.getFileUrl() );
        }
        if ( dto.getThumbnailUrl() != null ) {
            entity.setThumbnailUrl( dto.getThumbnailUrl() );
        }
        if ( dto.getMediaType() != null ) {
            entity.setMediaType( dto.getMediaType() );
        }
        if ( dto.getCategory() != null ) {
            entity.setCategory( dto.getCategory() );
        }
        if ( dto.getTags() != null ) {
            entity.setTags( dto.getTags() );
        }
        if ( dto.getIsPublic() != null ) {
            entity.setIsPublic( dto.getIsPublic() );
        }
        if ( dto.getDisplayOrder() != null ) {
            entity.setDisplayOrder( dto.getDisplayOrder() );
        }
        if ( dto.getViewCount() != null ) {
            entity.setViewCount( dto.getViewCount() );
        }
        if ( dto.getDownloadCount() != null ) {
            entity.setDownloadCount( dto.getDownloadCount() );
        }
        if ( dto.getFileSize() != null ) {
            entity.setFileSize( dto.getFileSize() );
        }
        if ( dto.getMimeType() != null ) {
            entity.setMimeType( dto.getMimeType() );
        }
        if ( dto.getDuration() != null ) {
            entity.setDuration( dto.getDuration() );
        }
        if ( dto.getWidth() != null ) {
            entity.setWidth( dto.getWidth() );
        }
        if ( dto.getHeight() != null ) {
            entity.setHeight( dto.getHeight() );
        }
    }

    private Long mediaAlbumId(Media media) {
        Album album = media.getAlbum();
        if ( album == null ) {
            return null;
        }
        return album.getId();
    }

    private String mediaAlbumName(Media media) {
        Album album = media.getAlbum();
        if ( album == null ) {
            return null;
        }
        return album.getName();
    }

    private Long mediaCreatedById(Media media) {
        User createdBy = media.getCreatedBy();
        if ( createdBy == null ) {
            return null;
        }
        return createdBy.getId();
    }

    private String mediaCreatedByUsername(Media media) {
        User createdBy = media.getCreatedBy();
        if ( createdBy == null ) {
            return null;
        }
        return createdBy.getUsername();
    }
}
