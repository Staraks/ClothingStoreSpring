package ru.staraks.clothingstore.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderReportRow(
        Long orderId,
        LocalDateTime date,
        String customer,
        String status,
        BigDecimal total
) {}
