package ru.staraks.clothingstore.dto;

import java.math.BigDecimal;

public record ProductSalesRow(
        String productName,
        String category,
        Long quantity,
        BigDecimal revenue
) {}
