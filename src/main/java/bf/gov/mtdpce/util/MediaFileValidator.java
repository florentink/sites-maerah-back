package bf.gov.mtdpce.util;

import bf.gov.mtdpce.entity.MediaKind;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Set;

public class MediaFileValidator {

    private static final long MAX_IMAGE_SIZE = 10L * 1024 * 1024;   // 10 Mo
    private static final long MAX_AUDIO_SIZE = 50L * 1024 * 1024;   // 50 Mo
    private static final long MAX_VIDEO_SIZE = 500L * 1024 * 1024;  // 500 Mo

    private static final Map<MediaKind, Set<String>> ALLOWED_EXTENSIONS = Map.of(
            MediaKind.IMAGE, Set.of("jpg", "jpeg", "png", "gif", "webp"),
            MediaKind.VIDEO, Set.of("mp4", "mov", "avi", "mkv", "webm"),
            MediaKind.AUDIO, Set.of("mp3", "wav", "ogg", "m4a", "aac")
    );

    private static final Map<MediaKind, String> MIME_PREFIX = Map.of(
            MediaKind.IMAGE, "image/",
            MediaKind.VIDEO, "video/",
            MediaKind.AUDIO, "audio/"
    );

    private static final Map<MediaKind, Long> MAX_SIZE = Map.of(
            MediaKind.IMAGE, MAX_IMAGE_SIZE,
            MediaKind.VIDEO, MAX_VIDEO_SIZE,
            MediaKind.AUDIO, MAX_AUDIO_SIZE
    );

    private MediaFileValidator() {
    }

    /**
     * Valide qu'un fichier correspond bien au type de média déclaré.
     * Lève une IllegalArgumentException si le fichier est invalide.
     */
    public static void validate(MediaKind mediaType, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier est vide ou absent.");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.contains(".")) {
            throw new IllegalArgumentException("Nom de fichier invalide.");
        }

        String extension = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
        Set<String> allowedExtensions = ALLOWED_EXTENSIONS.get(mediaType);

        if (allowedExtensions == null || !allowedExtensions.contains(extension)) {
            throw new IllegalArgumentException(
                    "Extension ." + extension + " non autorisée pour le type " + mediaType +
                    ". Extensions acceptées : " + allowedExtensions);
        }

        String contentType = file.getContentType();
        String expectedPrefix = MIME_PREFIX.get(mediaType);
        if (contentType == null || !contentType.startsWith(expectedPrefix)) {
            throw new IllegalArgumentException(
                    "Le type MIME (" + contentType + ") ne correspond pas au type de média " + mediaType);
        }

        long maxSize = MAX_SIZE.get(mediaType);
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException(
                    "Fichier trop volumineux (" + (file.getSize() / (1024 * 1024)) + " Mo). " +
                    "Taille maximale pour " + mediaType + " : " + (maxSize / (1024 * 1024)) + " Mo");
        }
    }

    public static String extractExtension(String filename) {
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }
}