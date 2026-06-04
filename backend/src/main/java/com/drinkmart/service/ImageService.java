package com.drinkmart.service;

import com.drinkmart.entity.Product;
import com.drinkmart.entity.ProductImage;
import com.drinkmart.exception.FileStorageException;
import com.drinkmart.exception.ResourceNotFoundException;
import com.drinkmart.repository.ProductImageRepository;
import com.drinkmart.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Image upload service — handles multipart file uploads and
 * manages product image URLs.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ImageService {

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    /**
     * Upload a primary image for a product.
     */
    @Transactional
    public String uploadProductImage(Long productId, MultipartFile file) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        String imageUrl = storeFile(file);
        product.setImageUrl(imageUrl);
        productRepository.save(product);

        log.info("Primary image uploaded for product '{}': {}", product.getProductName(), imageUrl);
        return imageUrl;
    }

    /**
     * Upload additional images for a product (gallery).
     */
    @Transactional
    public List<String> uploadProductImages(Long productId, List<MultipartFile> files) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        List<String> urls = files.stream().map(file -> {
            String imageUrl = storeFile(file);
            ProductImage productImage = ProductImage.builder()
                    .product(product)
                    .imageUrl(imageUrl)
                    .build();
            productImageRepository.save(productImage);
            return imageUrl;
        }).collect(Collectors.toList());

        log.info("Uploaded {} additional images for product '{}'", urls.size(), product.getProductName());
        return urls;
    }

    /**
     * Delete a product image by its ID.
     */
    @Transactional
    public void deleteProductImage(Long imageId) {
        ProductImage image = productImageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("ProductImage", "id", imageId));
        productImageRepository.delete(image);
        log.info("Product image deleted (ID: {})", imageId);
    }

    /**
     * Store file on disk and return the relative URL path.
     */
    private String storeFile(MultipartFile file) {
        try {
            String originalFilename = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String storedFilename = UUID.randomUUID() + extension;

            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            Path targetLocation = uploadPath.resolve(storedFilename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            return "/uploads/" + storedFilename;
        } catch (IOException ex) {
            throw new FileStorageException("Failed to store file", ex);
        }
    }
}
