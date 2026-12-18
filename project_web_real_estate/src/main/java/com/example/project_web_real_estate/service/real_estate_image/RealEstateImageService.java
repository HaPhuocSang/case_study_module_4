package com.example.project_web_real_estate.service.real_estate_image;

import com.example.project_web_real_estate.dto.RealEstateImageDto;
import com.example.project_web_real_estate.entity.RealEstate;
import com.example.project_web_real_estate.entity.RealEstateImage;
import com.example.project_web_real_estate.repository.IRealEstateImageRepository;
import com.example.project_web_real_estate.repository.IRealEstateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;


@Service
public class RealEstateImageService implements IRealEstateImageService {
    private static final long MAX_SIZE_BYTES = 5L * 1024 * 1024;
    private static final int MAX_IMAGES = 10;
    private static final String SOLD = "SOLD";
    private static final Map<String, String> ALLOWED = Map.of(
            "jpg", "image/jpeg", "jpeg", "image/jpeg", "png", "image/png", "webp", "image/webp");

    private final IRealEstateImageRepository imageRepository;
    private final IRealEstateRepository realEstateRepository;
    private final Path uploadRoot;

    public RealEstateImageService(IRealEstateImageRepository imageRepository, IRealEstateRepository realEstateRepository, @Value("${app.upload-dir:uploads}") String uploadDir) {
        this.imageRepository = imageRepository;
        this.realEstateRepository = realEstateRepository;
        this.uploadRoot = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RealEstateImageDto> findByRealEstateId(Long realEstateId) {
        return imageRepository.findByRealEstateId(realEstateId).stream()
                .sorted(Comparator.comparing(RealEstateImage::isPrimaryImage).reversed().thenComparing(RealEstateImage::getId))
                .map(image -> new RealEstateImageDto(image.getId(), image.getFilePath(), image.isPrimaryImage()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, String> findPrimaryImageUrls(Collection<Long> realEstateIds) {
        Map<Long, String> urls = new HashMap<>();
        if (realEstateIds == null || realEstateIds.isEmpty()) {
            return urls;
        }
        for (RealEstateImage image : imageRepository.findByRealEstateIdInAndPrimaryImageTrue(realEstateIds)) {
            urls.put(image.getRealEstate().getId(), image.getFilePath());
        }
        return urls;
    }

    @Override
    @Transactional
    public void upload(Long realEstateId, List<MultipartFile> files) {
        RealEstate realEstate = findEditableRealEstate(realEstateId);
        List<MultipartFile> valid = files == null ? List.of() : files.stream().filter(f -> f != null && !f.isEmpty()).toList();
        if (valid.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất một ảnh!");
        }
        long existing = imageRepository.countByRealEstateId(realEstateId);
        if (existing + valid.size() > MAX_IMAGES) {
            throw new IllegalArgumentException("Mỗi bất động sản tối đa " + MAX_IMAGES + " ảnh (hiện có " + existing + " ảnh)!");
        }
        valid.forEach(this::validate);

        Path directory = uploadRoot.resolve("real-estates").resolve(String.valueOf(realEstateId)).normalize();
        try {
            Files.createDirectories(directory);
            boolean needPrimary = existing == 0;
            for (MultipartFile file : valid) {
                String extension = extensionOf(file.getOriginalFilename());
                String storedName = UUID.randomUUID() + "." + extension;
                try (InputStream in = file.getInputStream()) {
                    Files.copy(in, directory.resolve(storedName));
                }
                RealEstateImage image = new RealEstateImage();
                image.setRealEstate(realEstate);
                image.setFileName(storedName);
                image.setFilePath("/uploads/real-estates/" + realEstateId + "/" + storedName);
                image.setContentType(ALLOWED.get(extension));
                image.setFileSize(file.getSize());
                image.setPrimaryImage(needPrimary);
                needPrimary = false;
                imageRepository.save(image);
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Không lưu được ảnh, vui lòng thử lại!");
        }
    }

    @Override
    @Transactional
    public void setPrimary(Long realEstateId, Long imageId) {
        findEditableRealEstate(realEstateId);
        RealEstateImage target = findImage(realEstateId, imageId);
        for (RealEstateImage image : imageRepository.findByRealEstateId(realEstateId)) {
            image.setPrimaryImage(image.getId().equals(target.getId()));
        }
    }

    @Override
    @Transactional
    public void delete(Long realEstateId, Long imageId) {
        findEditableRealEstate(realEstateId);
        RealEstateImage image = findImage(realEstateId, imageId);
        boolean wasPrimary = image.isPrimaryImage();
        String storedName = image.getFileName();
        imageRepository.delete(image);
        imageRepository.flush();
        try {
            Files.deleteIfExists(uploadRoot.resolve("real-estates").resolve(String.valueOf(realEstateId)).resolve(storedName));
        } catch (IOException ignored) {
        }
        if (wasPrimary) {
            imageRepository.findByRealEstateId(realEstateId).stream()
                    .min(Comparator.comparing(RealEstateImage::getId))
                    .ifPresent(first -> first.setPrimaryImage(true));
        }
    }

    private RealEstate findEditableRealEstate(Long realEstateId) {
        RealEstate realEstate = realEstateRepository.findByIdAndIsDeletedFalse(realEstateId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bất động sản này!"));
        if (SOLD.equals(realEstate.getStatus().getCode())) {
            throw new IllegalArgumentException("Bất động sản đã bán, chỉ được xem, không được sửa ảnh!");
        }
        return realEstate;
    }

    private RealEstateImage findImage(Long realEstateId, Long imageId) {
        RealEstateImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy ảnh này!"));
        if (!image.getRealEstate().getId().equals(realEstateId)) {
            throw new IllegalArgumentException("Ảnh không thuộc bất động sản này!");
        }
        return image;
    }

    private void validate(MultipartFile file) {
        String name = file.getOriginalFilename() == null ? "(không tên)" : file.getOriginalFilename();
        String extension = extensionOf(file.getOriginalFilename());
        if (!ALLOWED.containsKey(extension)) {
            throw new IllegalArgumentException("Ảnh \"" + name + "\" không hợp lệ: chỉ nhận JPG, PNG hoặc WEBP!");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new IllegalArgumentException("Ảnh \"" + name + "\" vượt quá 5MB!");
        }
        try (InputStream in = file.getInputStream()) {
            byte[] h = in.readNBytes(12);
            boolean jpg = h.length >= 3 && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF;
            boolean png = h.length >= 8 && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G';
            boolean webp = h.length >= 12 && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                    && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P';
            boolean ok = switch (ALLOWED.get(extension)) {
                case "image/jpeg" -> jpg;
                case "image/png" -> png;
                default -> webp;
            };
            if (!ok) {
                throw new IllegalArgumentException("Ảnh \"" + name + "\" không đúng định dạng thật của tệp!");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Không đọc được ảnh \"" + name + "\"!");
        }
    }

    private String extensionOf(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        return dot < 0 ? "" : filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
