package com.tienda.productservice.service;

import com.tienda.productservice.model.Product;
import com.tienda.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repository;

    @Value("${upload.dir}")
    private String uploadDir;

    /* =========================
       MÉTODOS EXISTENTES
       ========================= */

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    /* =========================
       CREATE (POST) CON IMAGEN
       ========================= */

    public Product saveWithImage(
            String code,
            String name,
            String description,
            Double price,
            Integer stock,
            String category,
            MultipartFile image
    ) throws IOException {

        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        image.transferTo(filePath.toFile());

        Product product = new Product();
        product.setCode(code);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);
        product.setCategory(category);
        product.setImageUrl("/uploads/" + fileName);

        return repository.save(product);
    }

    /* =========================
       UPDATE (PUT) CON IMAGEN OPCIONAL
       ========================= */

    public Product updateWithImage(
            Long id,
            String code,
            String name,
            String description,
            Double price,
            Integer stock,
            String category,
            MultipartFile image
    ) throws IOException {

        Product product = findById(id);

        product.setCode(code);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);
        product.setCategory(category);

        // 🔑 Si viene imagen nueva, se reemplaza
        if (image != null && !image.isEmpty()) {

            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            image.transferTo(filePath.toFile());

            product.setImageUrl("/uploads/" + fileName);
        }

        return repository.save(product);
    }

    /* =========================
       MÉTODO LEGACY (ADMIN LOCAL)
       ========================= */

    public Product save(Product product) {
        return repository.save(product);
    }
}
