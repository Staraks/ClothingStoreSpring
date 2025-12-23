package ru.staraks.clothingstore.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.staraks.clothingstore.dto.ProductDto;
import ru.staraks.clothingstore.entity.*;
import ru.staraks.clothingstore.repository.*;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private GenderRepository genderRepository;

    @Autowired
    private ProductGenderRepository productGenderRepository;

    @Autowired
    private ProductParameterRepository productParameterRepository;

    @Autowired
    private ProductParameterLinkRepository productParameterLinkRepository;

    @Autowired
    private SizeRepository sizeRepository;

    @Autowired
    private ProductSizeRepository productSizeRepository;

    // ==============================
    // GETTERS
    // ==============================

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<ProductDto> getAllProductsDto() {
        return getAllProducts().stream()
                .map(ProductDto::new)
                .collect(Collectors.toList());
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public ProductDto getProductDtoById(Long id) {
        return getProductById(id)
                .map(ProductDto::new)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByProductCategory(category);
    }

    public List<ProductDto> getProductsByCategoryDto(String category) {
        return getProductsByCategory(category).stream()
                .map(ProductDto::new)
                .collect(Collectors.toList());
    }

    public List<Product> getProductsByBrand(String brand) {
        return productRepository.findByBrand(brand);
    }

    public List<ProductDto> getProductsByBrandDto(String brand) {
        return getProductsByBrand(brand).stream()
                .map(ProductDto::new)
                .collect(Collectors.toList());
    }

    public List<Product> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    public List<ProductDto> searchProductsByNameDto(String name) {
        return searchProductsByName(name).stream()
                .map(ProductDto::new)
                .collect(Collectors.toList());
    }

    public List<String> getCategoriesByGender(String gender) {
        return productRepository.findCategoriesByGender(gender);
    }

    public List<String> getBrandsByGender(String gender) {
        return productRepository.findBrandsByGender(gender);
    }

    public List<String> getBrandsByGenderAndCategory(String gender, String category) {
        return productRepository.findBrandsByGenderAndCategory(gender, category);
    }

    public List<ProductDto> getProductsByGenderAndCategory(String gender, String category) {
        return productRepository.findByGenderAndCategory(gender, category)
                .stream()
                .map(ProductDto::new)
                .collect(Collectors.toList());
    }

    public List<ProductDto> getProductsByGender(String gender) {
        return productRepository.findByGender(gender)
                .stream()
                .map(ProductDto::new)
                .collect(Collectors.toList());
    }

    public List<ProductDto> getProductsByGenderAndBrand(String gender, String brand) {
        return productRepository.findByGenderAndBrand(gender, brand)
                .stream()
                .map(ProductDto::new)
                .collect(Collectors.toList());
    }

    public List<ProductDto> getProductsByGenderCategoryBrand(String gender, String category, String brand) {
        return productRepository.findByGenderCategoryBrand(gender, category, brand)
                .stream()
                .map(ProductDto::new)
                .collect(Collectors.toList());
    }

    // ==============================
    // БЕСТСЕЛЛЕРЫ ДЛЯ ГЛАВНОЙ СТРАНИЦЫ
    // ==============================

    public List<ProductDto> getBestsellers() {
        Pageable topFour = PageRequest.of(0, 4);
        List<Product> bestsellers = productRepository.findBestsellers(topFour);
        return bestsellers.stream()
                .map(ProductDto::new)
                .collect(Collectors.toList());
    }

    // ==============================
    // CREATE
    // ==============================

    @Transactional
    public Product createProduct(
            Product product,
            List<Long> genderIds,
            List<ProductParameter> parameters,
            List<ProductSize> sizesWithStock
    ) {
        Product savedProduct = productRepository.save(product);

        // GENDERS
        for (Long genderId : genderIds) {
            Gender gender = genderRepository.findById(genderId)
                    .orElseThrow(() -> new RuntimeException("Gender not found: " + genderId));
            ProductGender pg = new ProductGender(savedProduct, gender);
            productGenderRepository.save(pg);
        }

        // PARAMETERS
        for (ProductParameter param : parameters) {
            ProductParameter savedParam = productParameterRepository.save(param);
            ProductParameterLink link = new ProductParameterLink(savedProduct, savedParam);
            productParameterLinkRepository.save(link);
        }

        // SIZES
        for (ProductSize ps : sizesWithStock) {
            if (ps.getSize().getId() == null) {
                sizeRepository.save(ps.getSize());
            }
            ps.setProduct(savedProduct);
            productSizeRepository.save(ps);
        }

        return savedProduct;
    }

    // ==============================
    // UPDATE (простое — оставлено для совместимости)
    // ==============================

    @Transactional
    public Product updateProduct(Long id, Product updatedProduct) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));

        product.setName(updatedProduct.getName());
        product.setDescription(updatedProduct.getDescription());
        product.setMaterial(updatedProduct.getMaterial());
        product.setProductCategory(updatedProduct.getProductCategory());
        product.setPrice(updatedProduct.getPrice());
        product.setBrand(updatedProduct.getBrand());

        return productRepository.save(product);
    }

    // ==============================
    // FULL UPDATE — ИСПРАВЛЕННЫЙ МЕТОД
    // ==============================

    @Transactional
    public Product updateProductFull(
            Long id,
            Product updatedProduct,
            List<Long> genderIds,
            List<ProductParameter> parameters,
            List<ProductSize> sizesWithStock,
            String newImagePath) {  // может быть null

        Product product = productRepository.findByIdWithRelations(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));

        // 1. Обновляем основные поля
        product.setName(updatedProduct.getName());
        product.setDescription(updatedProduct.getDescription());
        product.setMaterial(updatedProduct.getMaterial());
        product.setProductCategory(updatedProduct.getProductCategory());
        product.setPrice(updatedProduct.getPrice());
        product.setBrand(updatedProduct.getBrand());

        // 2. Полы — перезаписываем
        productGenderRepository.deleteAll(product.getProductGenders());
        product.getProductGenders().clear();

        if (genderIds != null && !genderIds.isEmpty()) {
            for (Long genderId : genderIds) {
                Gender gender = genderRepository.findById(genderId)
                        .orElseThrow(() -> new RuntimeException("Gender not found: " + genderId));
                product.getProductGenders().add(new ProductGender(product, gender));
            }
        }

        // 3. Сохраняем старые ссылки для очистки
        Set<ProductParameterLink> oldLinks = new HashSet<>(product.getParameterLinks());
        product.getParameterLinks().clear();

        // Сохраняем путь к текущему изображению (если было)
        String currentImagePath = null;
        if (!oldLinks.isEmpty()) {
            currentImagePath = oldLinks.iterator().next().getParameters().getImagePath();
        }

        boolean hasNewImage = newImagePath != null;

        // 4. Обновляем/создаём параметры
        for (int i = 0; i < parameters.size(); i++) {
            ProductParameter param = parameters.get(i);
            ProductParameter targetParam;

            if (param.getId() != null) {
                targetParam = productParameterRepository.findById(param.getId())
                        .orElseThrow(() -> new RuntimeException("Parameter not found: " + param.getId()));
                targetParam.setColor(param.getColor());
            } else {
                targetParam = productParameterRepository.save(param);
            }

            // Устанавливаем изображение:
            // - Если есть новое — ставим первому
            // - Если нет нового, но было старое — сохраняем его первому
            if (hasNewImage && i == 0) {
                targetParam.setImagePath(newImagePath);
            } else if (!hasNewImage && currentImagePath != null && i == 0) {
                targetParam.setImagePath(currentImagePath);
            }

            product.getParameterLinks().add(new ProductParameterLink(product, targetParam));
        }

        // Если параметров стало 0, но было изображение — создаём пустой параметр с изображением
        if (parameters.isEmpty() && currentImagePath != null && !hasNewImage) {
            ProductParameter emptyParam = new ProductParameter();
            emptyParam.setImagePath(currentImagePath);
            ProductParameter saved = productParameterRepository.save(emptyParam);
            product.getParameterLinks().add(new ProductParameterLink(product, saved));
        }

        // 5. Удаляем старые неиспользуемые параметры
        for (ProductParameterLink oldLink : oldLinks) {
            ProductParameter oldParam = oldLink.getParameters();
            if (productParameterLinkRepository.countByParametersId(oldParam.getId()) == 0) {
                productParameterRepository.delete(oldParam);
            }
        }

        // 6. Размеры — перезаписываем
        productSizeRepository.deleteAll(product.getProductSizes());
        product.getProductSizes().clear();

        for (ProductSize ps : sizesWithStock) {
            ps.setProduct(product);
            product.getProductSizes().add(ps);
        }

        return productRepository.save(product);
    }

    // ==============================
    // DELETE
    // ==============================

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findByIdWithRelations(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));

        List<Long> paramIds = product.getParameterLinks().stream()
                .map(link -> link.getParameters().getId())
                .toList();

        productRepository.delete(product);

        for (Long paramId : paramIds) {
            if (productParameterLinkRepository.countByParametersId(paramId) == 0) {
                productParameterRepository.deleteById(paramId);
            }
        }
    }

    // ==============================
    // UTILS
    // ==============================

    public boolean isProductInStock(Long productId, Long sizeId) {
        Optional<ProductSize> ps = productSizeRepository.findByProductIdAndSizeId(productId, sizeId);
        return ps.isPresent() && ps.get().getStockQuantity() > 0;
    }
}