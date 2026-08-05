package bf.gov.mtdpce.controller;

import bf.gov.mtdpce.dto.MediaDTO;
import bf.gov.mtdpce.entity.MediaKind;
import bf.gov.mtdpce.interf.MediaService;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/medias")
@RequiredArgsConstructor
public class MediaController {

    private final MediaService mediaService;


    // ==========================
    // ENDPOINTS PUBLICS
    // ==========================

    @GetMapping
    public ResponseEntity<Page<MediaDTO>> getAllPublicMedia(
            @PageableDefault(size = 20) Pageable pageable) {

        return ResponseEntity.ok(
                mediaService.getAllPublicMedia(pageable)
        );
    }


    @GetMapping("/type/{mediaType}")
    public ResponseEntity<Page<MediaDTO>> getMediaByType(
            @PathVariable MediaKind mediaType,
            @PageableDefault(size = 20) Pageable pageable) {

        return ResponseEntity.ok(
                mediaService.getMediaByType(mediaType, pageable)
        );
    }


    @GetMapping("/album/{albumId}")
    public ResponseEntity<Page<MediaDTO>> getMediaByAlbum(
            @PathVariable Long albumId,
            @PageableDefault(size = 20) Pageable pageable) {

        return ResponseEntity.ok(
                mediaService.getMediaByAlbum(albumId, pageable)
        );
    }


    @GetMapping("/category/{category}")
    public ResponseEntity<List<MediaDTO>> getMediaByCategory(
            @PathVariable String category) {

        return ResponseEntity.ok(
                mediaService.getMediaByCategory(category)
        );
    }


    @GetMapping("/search")
    public ResponseEntity<Page<MediaDTO>> searchMedia(
            @RequestParam String query,
            @PageableDefault(size = 20) Pageable pageable) {

        return ResponseEntity.ok(
                mediaService.searchMedia(query, pageable)
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<MediaDTO> getMediaById(
            @PathVariable Long id) {

        MediaDTO media = mediaService.getMediaById(id);

        mediaService.incrementViewCount(id);

        return ResponseEntity.ok(media);
    }


    @PostMapping("/{id}/download")
    public ResponseEntity<Void> registerDownload(
            @PathVariable Long id) {

        mediaService.incrementDownloadCount(id);

        return ResponseEntity.noContent().build();
    }


    @GetMapping("/count")
    public ResponseEntity<Long> countByMediaType(
            @RequestParam MediaKind mediaType) {

        return ResponseEntity.ok(
                mediaService.countByMediaType(mediaType)
        );
    }



    // ==========================
    // ENDPOINTS ADMIN
    // ==========================


    @PostMapping(
            value = "/upload",
            consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MediaDTO> uploadMedia(

            @RequestPart("file")
            MultipartFile file,

            @RequestPart("metadata")
            String metadataJson

    ) throws Exception {


        ObjectMapper mapper = new ObjectMapper();

        mapper.registerModule(new JavaTimeModule());


        MediaDTO metadata =
                mapper.readValue(metadataJson, MediaDTO.class);


        MediaDTO created =
                mediaService.uploadMedia(file, metadata);


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }



    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MediaDTO> createMedia(
            @Valid @RequestBody MediaDTO mediaDTO) {


        MediaDTO created =
                mediaService.createMedia(mediaDTO);


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }



    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MediaDTO> updateMedia(
            @PathVariable Long id,
            @Valid @RequestBody MediaDTO mediaDTO) {


        return ResponseEntity.ok(
                mediaService.updateMedia(id, mediaDTO)
        );
    }



    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMedia(
            @PathVariable Long id) {


        mediaService.deleteMedia(id);


        return ResponseEntity.noContent().build();
    }
}