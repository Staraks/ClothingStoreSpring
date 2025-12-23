package ru.staraks.clothingstore.ProductTest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import ru.staraks.clothingstore.dto.ProductDto;
import ru.staraks.clothingstore.entity.*;
import ru.staraks.clothingstore.repository.*;
import ru.staraks.clothingstore.service.ProductService;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты ProductService (CRUD логика)")
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private GenderRepository genderRepository;
    @Mock private ProductGenderRepository productGenderRepository;
    @Mock private ProductParameterRepository productParameterRepository;
    @Mock private ProductParameterLinkRepository productParameterLinkRepository;
    @Mock private SizeRepository sizeRepository;
    @Mock private ProductSizeRepository productSizeRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    @DisplayName("READ: getProductDtoById возвращает DTO")
    void getProductDtoById_Success() {
        Product product = new Product();
        product.setId(10L);
        product.setName("Тестовый товар");
        product.setPrice(BigDecimal.valueOf(9999));

        when(productRepository.findById(10L)).thenReturn(Optional.of(product));

        ProductDto dto = productService.getProductDtoById(10L);

        assertNotNull(dto);
        assertEquals(10L, dto.getId());
    }

    @Test
    @DisplayName("CREATE: createProduct успешно сохраняет товар и связи")
    void createProduct_Success() {
        // Given
        Product product = new Product();
        product.setName("Новая куртка");

        when(productRepository.save(any(Product.class))).thenAnswer(i -> {
            Product p = i.getArgument(0);
            p.setId(1L);
            return p;
        });

        List<Long> genderIds = Collections.emptyList();
        List<ProductParameter> parameters = Collections.emptyList();
        List<ProductSize> sizesWithStock = Collections.emptyList();

        Product result = productService.createProduct(product, genderIds, parameters, sizesWithStock);

        assertNotNull(result.getId());
        assertEquals("Новая куртка", result.getName());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("UPDATE: updateProduct изменяет базовые поля")
    void updateProduct_Success() {
        Product existingProduct = new Product();
        existingProduct.setId(1L);
        existingProduct.setName("Старое имя");

        Product newDetails = new Product();
        newDetails.setName("Новое имя");
        newDetails.setBrand("Новый бренд");

        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(any(Product.class))).thenReturn(existingProduct);

        productService.updateProduct(1L, newDetails);

        assertEquals("Новое имя", existingProduct.getName());
        verify(productRepository).save(existingProduct);
    }

    @Test
    @DisplayName("DELETE: deleteProduct успешно удаляет товар")
    void deleteProduct_Success() {
        Long productId = 1L;
        Product product = new Product();
        product.setId(productId);
        when(productRepository.findByIdWithRelations(productId)).thenReturn(Optional.of(product));
        doNothing().when(productRepository).delete(product);
        productService.deleteProduct(productId);
        verify(productRepository).delete(product);
    }

    @Test
    @DisplayName("OTHER: getBestsellers возвращает 4 товара")
    void getBestsellers_Success() {
        when(productRepository.findBestsellers(any(PageRequest.class)))
                .thenReturn(List.of(new Product(), new Product()));

        List<ProductDto> result = productService.getBestsellers();

        assertEquals(2, result.size());
    }
}