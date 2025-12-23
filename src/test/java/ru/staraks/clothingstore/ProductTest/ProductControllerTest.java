package ru.staraks.clothingstore.ProductTest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.staraks.clothingstore.config.SecurityConfig;
import ru.staraks.clothingstore.controller.ProductController;
import ru.staraks.clothingstore.dto.ProductDto;
import ru.staraks.clothingstore.entity.Product;
import ru.staraks.clothingstore.entity.Size;
import ru.staraks.clothingstore.repository.SizeRepository;
import ru.staraks.clothingstore.security.JwtUtil;
import ru.staraks.clothingstore.service.ProductService;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
@DisplayName("Тесты рабочего контроллера товаров")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private SizeRepository sizeRepository;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsService userDetailsService;

    // ==========================================
    // ПУБЛИЧНЫЕ ЭНДПОИНТЫ
    // ==========================================

    @Test
    @WithMockUser
    @DisplayName("GET /public/bestsellers — Успех")
    void getBestsellers_Success() throws Exception {
        ProductDto dto = new ProductDto();
        dto.setId(1L);
        dto.setName("Хит");
        when(productService.getBestsellers()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/products/public/bestsellers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Хит"));
    }

    // ==========================================
    // АДМИН: СОЗДАНИЕ (Имитация работы фронтенда)
    // ==========================================

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /admin — Успешное создание (имитация Blob из JS)")
    void createProduct_Admin_Success() throws Exception {
        // Создаем JSON-файлы (как Blob в api.js)
        MockMultipartFile productPart = new MockMultipartFile(
                "product", "", "application/json", "{\"name\": \"Тест\", \"price\": 100}".getBytes());

        MockMultipartFile paramPart = new MockMultipartFile(
                "parameters", "", "application/json", "{\"color\": \"Red\"}".getBytes());

        MockMultipartFile sizePart = new MockMultipartFile(
                "sizesWithStock", "", "application/json", "{\"size\": {\"sizeName\": \"XL\"}, \"stockQuantity\": 5}".getBytes());

        MockMultipartFile imagePart = new MockMultipartFile(
                "image", "img.jpg", "image/jpeg", "data".getBytes());

        // Мокаем БД размеров
        Size size = new Size();
        size.setSizeName("XL");
        when(sizeRepository.findBySizeNameIgnoreCase("XL")).thenReturn(Optional.of(size));

        // Мокаем результат сервиса
        Product p = new Product();
        p.setId(1L);
        when(productService.createProduct(any(), any(), any(), any())).thenReturn(p);

        mockMvc.perform(multipart("/api/products/admin")
                        .file(productPart)
                        .file(paramPart)
                        .file(sizePart)
                        .file(imagePart)
                        .param("genderIds", "1")
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("POST /admin — Ошибка доступа (400 из-за вашего ExceptionHandler)")
    void createProduct_User_Forbidden() throws Exception {
        // Минимальный набор файлов, чтобы не упало по структуре
        MockMultipartFile productPart = new MockMultipartFile("product", "", "application/json", "{}".getBytes());

        mockMvc.perform(multipart("/api/products/admin")
                        .file(productPart)
                        .with(csrf()))
                .andExpect(status().isBadRequest()) // Твой Global Handler выдает 400 на Access Denied
                .andExpect(jsonPath("$.error").value("Access Denied"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PUT /admin/{id} — Успешное обновление")
    void updateProduct_Success() throws Exception {
        MockMultipartFile productPart = new MockMultipartFile("product", "", "application/json", "{}".getBytes());

        mockMvc.perform(multipart("/api/products/admin/1")
                        .file(productPart)
                        .with(csrf())
                        .with(request -> { request.setMethod("PUT"); return request; }))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DELETE /admin/{id} — Удаление")
    void deleteProduct_Success() throws Exception {
        mockMvc.perform(delete("/api/products/admin/1").with(csrf()))
                .andExpect(status().isNoContent());
    }
}