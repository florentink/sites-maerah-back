package bf.gov.mtdpce.mapper;

import bf.gov.mtdpce.dto.MediaDTO;
import bf.gov.mtdpce.entity.Media;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface MediaMapper {

    @Mapping(target = "albumId", source = "album.id")
    @Mapping(target = "albumTitle", source = "album.name")
    @Mapping(target = "createdById", source = "createdBy.id")
    @Mapping(target = "createdByUsername", source = "createdBy.username")
    MediaDTO toDto(Media media);

    List<MediaDTO> toDtoList(List<Media> mediaList);

    @Mapping(target = "album", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Media toEntity(MediaDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "album", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(MediaDTO dto, @MappingTarget Media entity);
}