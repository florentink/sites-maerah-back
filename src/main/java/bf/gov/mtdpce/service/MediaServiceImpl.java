package bf.gov.mtdpce.service;

import bf.gov.mtdpce.dto.MediaDTO;
import bf.gov.mtdpce.entity.Album;
import bf.gov.mtdpce.entity.Media;
import bf.gov.mtdpce.entity.MediaKind;
import bf.gov.mtdpce.entity.User;
import bf.gov.mtdpce.mapper.MediaMapper;
import bf.gov.mtdpce.repository.AlbumRepository;
import bf.gov.mtdpce.repository.MediaRepository;
import bf.gov.mtdpce.repository.UserRepository;
import bf.gov.mtdpce.interf.MediaService;
import bf.gov.mtdpce.util.MediaFileValidator;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MediaServiceImpl implements MediaService {

    private final MediaRepository mediaRepository;
    private final AlbumRepository albumRepository;
    private final UserRepository userRepository;
    private final MediaMapper mediaMapper;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public MediaDTO uploadMedia(MultipartFile file, MediaDTO metadata) {
        if (metadata.getMediaType() == null) {
            throw new IllegalArgumentException("Le type de média (mediaType) est obligatoire.");
        }

        // Validation stricte : extension, mimeType et taille selon IMAGE/VIDEO/AUDIO
        MediaFileValidator.validate(metadata.getMediaType(), file);

        String subFolder = metadata.getMediaType().name().toLowerCase(); // images/videos/audios
        String fileUrl = fileStorageService.store(file, subFolder);

        Media media = mediaMapper.toEntity(metadata);
        media.setFileUrl(fileUrl);
        media.setMimeType(file.getContentType());
        media.setFileSize(file.getSize());

        if (metadata.getAlbumId() != null) {
            media.setAlbum(findAlbumOrThrow(metadata.getAlbumId()));
        }
        if (metadata.getCreatedById() != null) {
            media.setCreatedBy(findUserOrThrow(metadata.getCreatedById()));
        }

        Media saved = mediaRepository.save(media);
        return mediaMapper.toDto(saved);
    }

    @Override
    public Page<MediaDTO> getAllPublicMedia(Pageable pageable) {
        return mediaRepository.findByIsPublicTrueOrderByCreatedAtDesc(pageable)
                .map(mediaMapper::toDto);
    }

    @Override
    public Page<MediaDTO> getMediaByType(MediaKind mediaType, Pageable pageable) {
        return mediaRepository.findByMediaTypeAndIsPublicTrueOrderByCreatedAtDesc(mediaType, pageable)
                .map(mediaMapper::toDto);
    }

    @Override
    public Page<MediaDTO> getMediaByAlbum(Long albumId, Pageable pageable) {
        return mediaRepository.findByAlbumIdAndIsPublicTrueOrderByDisplayOrderAsc(albumId, pageable)
                .map(mediaMapper::toDto);
    }

    @Override
    public List<MediaDTO> getMediaByCategory(String category) {
        return mediaRepository.findByCategoryAndIsPublicTrueOrderByDisplayOrderAsc(category)
                .stream()
                .map(mediaMapper::toDto)
                .toList();
    }

    @Override
    public Page<MediaDTO> searchMedia(String query, Pageable pageable) {
        return mediaRepository.searchMedia(query, pageable)
                .map(mediaMapper::toDto);
    }

    @Override
    public MediaDTO getMediaById(Long id) {
        Media media = findMediaOrThrow(id);
        return mediaMapper.toDto(media);
    }

    @Override
    @Transactional
    public MediaDTO createMedia(MediaDTO mediaDTO) {
        Media media = mediaMapper.toEntity(mediaDTO);

        if (mediaDTO.getAlbumId() != null) {
            media.setAlbum(findAlbumOrThrow(mediaDTO.getAlbumId()));
        }
        if (mediaDTO.getCreatedById() != null) {
            media.setCreatedBy(findUserOrThrow(mediaDTO.getCreatedById()));
        }

        Media saved = mediaRepository.save(media);
        return mediaMapper.toDto(saved);
    }

    @Override
    @Transactional
    public MediaDTO updateMedia(Long id, MediaDTO mediaDTO) {
        Media existing = findMediaOrThrow(id);

        mediaMapper.updateEntityFromDto(mediaDTO, existing);

        if (mediaDTO.getAlbumId() != null) {
            existing.setAlbum(findAlbumOrThrow(mediaDTO.getAlbumId()));
        }

        Media updated = mediaRepository.save(existing);
        return mediaMapper.toDto(updated);
    }

    @Override
    @Transactional
    public void deleteMedia(Long id) {
        if (!mediaRepository.existsById(id)) {
            throw new EntityNotFoundException("Media introuvable avec l'id : " + id);
        }
        mediaRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void incrementViewCount(Long id) {
        mediaRepository.incrementViewCount(id);
    }

    @Override
    @Transactional
    public void incrementDownloadCount(Long id) {
        mediaRepository.incrementDownloadCount(id);
    }

    @Override
    public long countByMediaType(MediaKind mediaType) {
        return mediaRepository.countByMediaType(mediaType);
    }

    // Méthodes utilitaires privées

    private Media findMediaOrThrow(Long id) {
        return mediaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Media introuvable avec l'id : " + id));
    }

    private Album findAlbumOrThrow(Long id) {
        return albumRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Album introuvable avec l'id : " + id));
    }

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable avec l'id : " + id));
    }
}