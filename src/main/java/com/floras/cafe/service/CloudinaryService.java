package com.floras.cafe.service;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public Map<?, ?> uploadImage(MultipartFile file) {
        try {
            return cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "cafe",
                            "resource_type", "image"));

        } catch (Exception e) {
            throw new RuntimeException(
                    "Cloudinary upload failed" + e.getMessage(), e);
        }
    }

    public String getOptimizedUrl(String publicId) {

        String url = cloudinary.url()
                .transformation(new Transformation()
                        .width(800)
                        .height(800)
                        .crop("limit")
                        .quality("auto:good")
                        .fetchFormat("auto"))
                .generate(publicId);
        return url;
    }

}