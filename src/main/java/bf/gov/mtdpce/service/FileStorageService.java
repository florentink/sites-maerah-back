package bf.gov.mtdpce.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    /**
     * Stocke un fichier physiquement et retourne son URL publique d'accès.
     */
    String store(MultipartFile file, String subFolder);

    /**
     * Supprime un fichier à partir de son URL publique.
     */
    void delete(String fileUrl);
}