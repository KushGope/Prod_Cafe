package com.floras.cafe.service;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.floras.cafe.model.MenuItem;
import com.floras.cafe.repository.MenuRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MenuImageService {

    public final MenuRepository menuRepository;
    public final CloudinaryService cloudinaryService;

    @Value("${application.upload.dir:uploads/images}")
    private String uploadDir;

    @Transactional
    public MenuItem uploadImage(Long menuId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please select an image");
        }

        MenuItem menuItem = menuRepository.findById(menuId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item not found"));

        try {

            Map<?, ?> result = cloudinaryService.uploadImage(file);
            // String secureUrl = result.get("secure_url").toString();
            String publicId = (String) result.get("public_id");

            if (publicId == null) {
                throw new IllegalStateException("Cloudinary response missing 'publicId': " + result);
            }

            String imageUrl = cloudinaryService.getOptimizedUrl(publicId);
            // System.out.println("Uploaded URL: " + imageUrl);

            menuItem.setImageUrl(imageUrl);
            return menuRepository.save(menuItem);

        } catch (ResponseStatusException e) {
            throw e;

        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to upload image to Cloudinary" + e.getMessage(),
                    e);
        }
    }
}
