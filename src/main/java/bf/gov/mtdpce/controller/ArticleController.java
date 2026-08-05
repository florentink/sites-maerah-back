package bf.gov.mtdpce.controller;

import bf.gov.mtdpce.dto.ApiResponse;
import bf.gov.mtdpce.dto.ArticleDTO;
import bf.gov.mtdpce.entity.ArticleCategory;
import bf.gov.mtdpce.security.UserDetailsImpl;
import bf.gov.mtdpce.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/articles")
@Tag(name = "Articles", description = "API de gestion des articles et actualités")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @Value("${app.upload.base-path}")
    private String uploadBasePath;

    /*
     * =========================
     * PUBLIC ENDPOINTS
     * =========================
     */

    @GetMapping("/published")
    public ResponseEntity<ApiResponse<Page<ArticleDTO>>> getPublishedArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        return ResponseEntity.ok(ApiResponse.success(articleService.getPublishedArticles(pageable)));
    }

    @GetMapping("/published/latest")
    public ResponseEntity<ApiResponse<List<ArticleDTO>>> getLatestArticles() {
        return ResponseEntity.ok(ApiResponse.success(articleService.getLatestArticles()));
    }

    @GetMapping("/published/featured")
    public ResponseEntity<ApiResponse<List<ArticleDTO>>> getFeaturedArticles() {
        return ResponseEntity.ok(ApiResponse.success(articleService.getFeaturedArticles()));
    }

    @GetMapping("/published/{id}")
    public ResponseEntity<ApiResponse<ArticleDTO>> getPublishedArticleById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(articleService.getPublishedArticleById(id)));
    }

    /*
     * =========================
     * PROTECTED ENDPOINTS
     * =========================
     */

    @GetMapping
    @PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Page<ArticleDTO>>> getAllArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(ApiResponse.success(articleService.getAllArticles(pageable)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<ArticleDTO>> getArticleById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(articleService.getArticleById(id)));
    }

    /*
     * =========================
     * CREATE ARTICLE
     * =========================
     */

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ArticleDTO> createArticle(
            @RequestPart("article") ArticleDTO articleDTO,
            @RequestParam Long authorId,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestPart(value = "files", required = false) List<MultipartFile> files
    ) {

        try {
            List<String> images = new ArrayList<>();

            if (file != null && !file.isEmpty()) {
                images.add(saveFile(file));
            }

            images.addAll(uploadMultipleFiles(files));

            ArticleDTO saved = articleService.createArticle(articleDTO, authorId, images, images);

            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la création de l'article : " + e.getMessage(), e);
        }
    }

    /*
     * =========================
     * UPDATE ARTICLE
     * =========================
     */

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ArticleDTO> updateArticle(
            @PathVariable Long id,
            @RequestPart("article") ArticleDTO articleDTO,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestPart(value = "files", required = false) List<MultipartFile> files
    ) {

        try {
            List<String> images = new ArrayList<>();

            if (file != null && !file.isEmpty()) {
                images.add(saveFile(file));
            }

            images.addAll(uploadMultipleFiles(files));

            ArticleDTO updated = articleService.updateArticle(id, articleDTO, images, images);

            return ResponseEntity.ok(updated);

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la mise à jour : " + e.getMessage(), e);
        }
    }

    /*
     * =========================
     * DELETE
     * =========================
     */

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteArticle(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return ResponseEntity.ok(ApiResponse.success("Article supprimé", null));
    }

    /*
     * =========================
     * UPLOAD METHODS
     * =========================
     */

    private List<String> uploadMultipleFiles(List<MultipartFile> files) {

        List<String> paths = new ArrayList<>();

        if (files == null || files.isEmpty()) {
            return paths;
        }

        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                paths.add(saveFile(file));
            }
        }

        return paths;
    }

    private String saveFile(MultipartFile file) {

        try {
            if (file == null || file.isEmpty()) {
                return null;
            }

            String contentType = file.getContentType();

            if (contentType == null) {
                throw new RuntimeException("Type de fichier invalide");
            }

            boolean isImage = contentType.startsWith("image/");
            boolean isDocument = List.of(
                    "application/pdf",
                    "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "application/vnd.ms-excel",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            ).contains(contentType);

            if (!isImage && !isDocument) {
                throw new RuntimeException("Type de fichier non supporté : " + contentType);
            }

            String folder = isImage ? "images" : "documents";

            String year = String.valueOf(LocalDate.now().getYear());
            String month = String.format("%02d", LocalDate.now().getMonthValue());

            Path uploadDir = Paths.get(uploadBasePath, folder, year, month);
            Files.createDirectories(uploadDir);

            String extension = getExtension(file.getOriginalFilename());
            String fileName = UUID.randomUUID() + extension;

            Path filePath = uploadDir.resolve(fileName);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return "/uploads/" + folder + "/" + year + "/" + month + "/" + fileName;

        } catch (Exception e) {
            throw new RuntimeException("Erreur upload fichier : " + e.getMessage(), e);
        }
    }

    private String getExtension(String filename) {
        if (filename == null) return "";
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1) return "";
        return filename.substring(lastDot).toLowerCase();
    }
}