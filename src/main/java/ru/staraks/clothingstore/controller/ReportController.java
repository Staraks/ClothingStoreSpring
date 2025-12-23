package ru.staraks.clothingstore.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.staraks.clothingstore.entity.Product;
import ru.staraks.clothingstore.service.ReportService;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    @Autowired
    private ReportService reportService;

    // ================= FT9.1: ВЫРУЧКА =================

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/revenue")
    public ResponseEntity<BigDecimal> getRevenue(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to
    ) {
        return ResponseEntity.ok(
                reportService.getRevenueReport(from, to)
        );
    }

    // ================= FT9.3: КОЛ-ВО ЗАКАЗОВ =================

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/sales-count")
    public ResponseEntity<Long> getSalesCount(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to
    ) {
        return ResponseEntity.ok(
                reportService.getSalesCount(from, to)
        );
    }

    // ================= FT9.2: ТОП ТОВАРОВ =================

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/top-products")
    public ResponseEntity<List<Product>> getTopProducts(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to
    ) {
        return ResponseEntity.ok(
                reportService.getTopProducts(from, to)
        );
    }

    // ================= FT9.4: EXCEL ОТЧЁТ =================

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/export/excel")
    public ResponseEntity<byte[]> exportRevenueExcel(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to
    ) throws IOException {

        byte[] excel = reportService.exportRevenueToExcel(from, to);

        String filename = String.format(
                "sales_report_%s_to_%s.xlsx",
                from.toLocalDate(),
                to.toLocalDate()
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(
                MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                )
        );
        headers.setContentDispositionFormData("attachment", filename);
        headers.setContentLength(excel.length);

        return ResponseEntity.ok()
                .headers(headers)
                .body(excel);
    }
}
