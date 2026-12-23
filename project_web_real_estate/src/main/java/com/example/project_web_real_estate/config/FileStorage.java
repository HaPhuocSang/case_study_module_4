package com.example.project_web_real_estate.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Component
public class FileStorage {
    private static final long MAX_SIZE = 10L * 1024 * 1024;
    private static final Set<String> ALLOWED = Set.of("pdf", "doc", "docx", "xls", "xlsx");
    private final Path folder;

    public FileStorage(@Value("${app.upload.form-dir:uploads/forms}") String dir) throws IOException {
        this.folder = Path.of(dir).toAbsolutePath().normalize();
        Files.createDirectories(folder);
    }

    public String save(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Tệp tin không tồn tại");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException("Tệp tin vượt quá 10 MB");
        }
        String ext = extensionOf(file.getOriginalFilename());
        if (!ALLOWED.contains(ext)) {
            throw new IllegalArgumentException("Chỉ chấp nhận tệp PDF, DOC, DOCX, XLS, XLSX");
        }
        String newName = UUID.randomUUID() + "." + ext;
        file.transferTo(folder.resolve(newName));
        return newName;
    }

    public Resource load(String storedName) {
        Path path = folder.resolve(storedName).normalize();
        if (!path.startsWith(folder) || !Files.isReadable(path)) {
            throw new IllegalArgumentException("Tệp tin không tồn tại");
        }
        return new FileSystemResource(path);
    }

    public void delete(String storedName) {
        Path path = folder.resolve(storedName).normalize();
        if (!path.startsWith(folder) || !Files.isReadable(path)) {
            return;
        }
        try {
            Files.deleteIfExists(folder.resolve(storedName).normalize());
        } catch (IOException ignored) {

        }
    }

    private String extensionOf(String fileName) {
        String ext = StringUtils.getFilenameExtension(fileName);
        return ext == null ? "" : ext.toLowerCase(Locale.ROOT);
    }
}
