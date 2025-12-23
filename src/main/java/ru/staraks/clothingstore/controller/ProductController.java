package ru.staraks.clothingstore.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import ru.staraks.clothingstore.dto.ProductDto;
import ru.staraks.clothingstore.entity.Product;
import ru.staraks.clothingstore.entity.ProductParameter;
import ru.staraks.clothingstore.entity.ProductSize;
import ru.staraks.clothingstore.entity.Size;
import ru.staraks.clothingstore.service.ProductService;
import ru.staraks.clothingstore.repository.SizeRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private SizeRepository sizeRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private String convertGenderToDb(String gender) {
        String g = gender.toLowerCase();
        return switch (g) {
            case "women", "woman", "female", "f", "w" -> "FEMALE";
            case "men", "man", "male", "m" -> "MALE";
            default -> gender.toUpperCase();
        };
    }

// ===================== ПУБЛИЧНЫЕ ЭНДПОИНТЫ =====================

    @GetMapping("/public/bestsellers")
    public ResponseEntity<List<ProductDto>> getBestsellers() {
        return ResponseEntity.ok(productService.getBestsellers());
    }

    @GetMapping("/public/catalog")
    public ResponseEntity<List<ProductDto>> getCatalog() {
        return ResponseEntity.ok(productService.getAllProductsDto());
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(productService.getProductDtoById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/public/category/{category}")
    public ResponseEntity<List<ProductDto>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(productService.getProductsByCategoryDto(category));
    }

    @GetMapping("/public/brand/{brand}")
    public ResponseEntity<List<ProductDto>> getByBrand(@PathVariable String brand) {
        return ResponseEntity.ok(productService.getProductsByBrandDto(brand));
    }

    @GetMapping("/public/search")
    public ResponseEntity<List<ProductDto>> search(@RequestParam String name) {
        return ResponseEntity.ok(productService.searchProductsByNameDto(name));
    }

    @GetMapping("/public/categories/{gender}")
    public ResponseEntity<List<String>> getCategoriesByGender(@PathVariable String gender) {
        String dbGender = convertGenderToDb(gender);
        return ResponseEntity.ok(productService.getCategoriesByGender(dbGender));
    }

    @GetMapping("/public/brands/{gender}")
    public ResponseEntity<List<String>> getBrandsByGender(@PathVariable String gender) {
        String dbGender = convertGenderToDb(gender);
        return ResponseEntity.ok(productService.getBrandsByGender(dbGender));
    }

    @GetMapping("/public/brands/{gender}/{category}")
    public ResponseEntity<List<String>> getBrandsByGenderAndCategory(@PathVariable String gender, @PathVariable String category) {
        String dbGender = convertGenderToDb(gender);
        return ResponseEntity.ok(productService.getBrandsByGenderAndCategory(dbGender, category));
    }

    @GetMapping("/public/gender/{gender}")
    public ResponseEntity<List<ProductDto>> getByGender(@PathVariable String gender) {
        String dbGender = convertGenderToDb(gender);
        return ResponseEntity.ok(productService.getProductsByGender(dbGender));
    }

    @GetMapping("/public/category/{gender}/{category}")
    public ResponseEntity<List<ProductDto>> getByGenderAndCategory(@PathVariable String gender, @PathVariable String category) {
        String dbGender = convertGenderToDb(gender);
        return ResponseEntity.ok(productService.getProductsByGenderAndCategory(dbGender, category));
    }

    @GetMapping("/public/brand/{gender}/{brand}")
    public ResponseEntity<List<ProductDto>> getByGenderAndBrand(@PathVariable String gender, @PathVariable String brand) {
        String dbGender = convertGenderToDb(gender);
        return ResponseEntity.ok(productService.getProductsByGenderAndBrand(dbGender, brand));
    }

    @GetMapping("/public/filter")
    public ResponseEntity<List<ProductDto>> filter(
            @RequestParam String gender,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand) {
        String dbGender = convertGenderToDb(gender);

        if (category != null && brand != null && !category.isBlank() && !brand.isBlank()) {
            return ResponseEntity.ok(productService.getProductsByGenderCategoryBrand(dbGender, category, brand));
        }
        if (category != null && !category.isBlank()) {
            return ResponseEntity.ok(productService.getProductsByGenderAndCategory(dbGender, category));
        }
        if (brand != null && !brand.isBlank()) {
            return ResponseEntity.ok(productService.getProductsByGenderAndBrand(dbGender, brand));
        }
        return ResponseEntity.ok(productService.getProductsByGender(dbGender));
    }

// ===================== АДМИН: СОЗДАНИЕ =====================

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(value = "/admin", consumes = "multipart/form-data")
    public ResponseEntity<Product> createProduct(
            MultipartHttpServletRequest request, // ИЗМЕНЕНО: Сразу используем Multipart запрос
            @RequestParam(value = "genderIds", required = false) List<Long> genderIds,
            @RequestPart(value = "image", required = false) MultipartFile image) throws IOException {

        // Удалена строка кастинга (MultipartHttpServletRequest multipartRequest = ...)

// 1. Product JSON
        MultipartFile productPart = request.getFile("product");
        Product product = objectMapper.readValue(productPart.getInputStream(), Product.class);

// 2. Parameters (цвета)
        List<ProductParameter> parameters = new ArrayList<>();
        List<MultipartFile> paramParts = request.getFiles("parameters");
        for (MultipartFile part : paramParts) {
            ProductParameter param = objectMapper.readValue(part.getInputStream(), ProductParameter.class);
            parameters.add(param);
        }

// 3. Sizes + stock
        List<ProductSize> sizesWithStock = new ArrayList<>();
        List<MultipartFile> sizeParts = request.getFiles("sizesWithStock");
        for (MultipartFile part : sizeParts) {
            ProductSize ps = objectMapper.readValue(part.getInputStream(), ProductSize.class);
            sizesWithStock.add(ps);
        }

// 4. Изображение
        if (image != null && !image.isEmpty()) {
            Path uploadDir = Paths.get("src/main/resources/static/uploads/");
            Files.createDirectories(uploadDir);
            String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
            Files.copy(image.getInputStream(), uploadDir.resolve(fileName));

            if (!parameters.isEmpty()) {
                parameters.get(0).setImagePath(fileName);
            } else {
                parameters.add(new ProductParameter(null, fileName));
            }
        }

// 5. Подмена размеров на существующие
        for (ProductSize ps : sizesWithStock) {
            String sizeName = ps.getSize().getSizeName();
            if (sizeName == null || sizeName.isBlank()) continue;
            Size existing = sizeRepository.findBySizeNameIgnoreCase(sizeName.trim())
                    .orElseThrow(() -> new RuntimeException("Размер '" + sizeName + "' не найден"));
            ps.setSize(existing);
        }

        Product created = productService.createProduct(
                product,
                genderIds != null ? genderIds : List.of(),
                parameters,
                sizesWithStock
        );

        return ResponseEntity.status(201).body(created);
    }

// ===================== АДМИН: ПОЛНОЕ РЕДАКТИРОВАНИЕ =====================

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(value = "/admin/{id}", consumes = "multipart/form-data")
    public ResponseEntity<Product> updateProductFull(
            @PathVariable Long id,
            MultipartHttpServletRequest request, // ИЗМЕНЕНО
            @RequestParam(value = "genderIds", required = false) List<Long> genderIds,
            @RequestPart(value = "image", required = false) MultipartFile image) throws IOException {

// 1. Product JSON
        MultipartFile productPart = request.getFile("product");
        Product updatedData = objectMapper.readValue(productPart.getInputStream(), Product.class);

// 2. Parameters
        List<ProductParameter> parameters = new ArrayList<>();
        List<MultipartFile> paramParts = request.getFiles("parameters");
        for (MultipartFile part : paramParts) {
            ProductParameter param = objectMapper.readValue(part.getInputStream(), ProductParameter.class);
            parameters.add(param);
        }

// 3. Sizes + stock
        List<ProductSize> sizesWithStock = new ArrayList<>();
        List<MultipartFile> sizeParts = request.getFiles("sizesWithStock");
        for (MultipartFile part : sizeParts) {
            ProductSize ps = objectMapper.readValue(part.getInputStream(), ProductSize.class);
            sizesWithStock.add(ps);
        }

// 4. Новое изображение (если загружено)
        String newImagePath = null;
        if (image != null && !image.isEmpty()) {
            Path uploadDir = Paths.get("src/main/resources/static/uploads/");
            Files.createDirectories(uploadDir);
            String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
            Files.copy(image.getInputStream(), uploadDir.resolve(fileName));
            newImagePath = fileName;
        }

// 5. Подмена размеров
        for (ProductSize ps : sizesWithStock) {
            String sizeName = ps.getSize().getSizeName();
            if (sizeName == null || sizeName.isBlank()) continue;
            Size existing = sizeRepository.findBySizeNameIgnoreCase(sizeName.trim())
                    .orElseThrow(() -> new RuntimeException("Размер '" + sizeName + "' не найден"));
            ps.setSize(existing);
        }

// 6. Обновление через сервис
        Product updated = productService.updateProductFull(
                id, updatedData, genderIds, parameters, sizesWithStock, newImagePath);

        return ResponseEntity.ok(updated);
    }

// ===================== АДМИН: УДАЛЕНИЕ =====================

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}