package bf.gov.mtdpce.interf;

import bf.gov.mtdpce.dto.MediaDTO;
import bf.gov.mtdpce.entity.MediaKind;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MediaService {

    MediaDTO uploadMedia(MultipartFile file, MediaDTO metadata);


    Page<MediaDTO> getAllPublicMedia(Pageable pageable);

    Page<MediaDTO> getMediaByType(MediaKind mediaType, Pageable pageable);

    Page<MediaDTO> getMediaByAlbum(Long albumId, Pageable pageable);

    List<MediaDTO> getMediaByCategory(String category);

    Page<MediaDTO> searchMedia(String query, Pageable pageable);

    MediaDTO getMediaById(Long id);

    MediaDTO createMedia(MediaDTO mediaDTO);

    MediaDTO updateMedia(Long id, MediaDTO mediaDTO);

    void deleteMedia(Long id);

    void incrementViewCount(Long id);

    void incrementDownloadCount(Long id);

    long countByMediaType(MediaKind mediaType);
}