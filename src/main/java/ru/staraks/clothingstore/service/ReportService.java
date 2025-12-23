package ru.staraks.clothingstore.service;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.staraks.clothingstore.dto.OrderReportRow;
import ru.staraks.clothingstore.dto.ProductSalesRow;
import ru.staraks.clothingstore.entity.Product;
import ru.staraks.clothingstore.repository.OrderRepository;
import ru.staraks.clothingstore.repository.ProductRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    // ================= FT9.1: ВЫРУЧКА =================
    public BigDecimal getRevenueReport(LocalDateTime from, LocalDateTime to) {
        BigDecimal revenue = orderRepository.getTotalRevenueBetween(from, to);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    // ================= FT9.3: КОЛ-ВО ЗАКАЗОВ =================
    public Long getSalesCount(LocalDateTime from, LocalDateTime to) {
        Long count = orderRepository.getOrderCountBetween(from, to);
        return count != null ? count : 0L;
    }

    // ================= FT9.2: ТОП ТОВАРОВ =================
    public List<Product> getTopProducts(LocalDateTime from, LocalDateTime to) {
        return productRepository.findTopProductsBySales(from, to);
    }

    // ================= FT9.4: EXCEL ОТЧЁТ =================
    public byte[] exportRevenueToExcel(LocalDateTime from, LocalDateTime to) throws IOException {

        BigDecimal revenue = getRevenueReport(from, to);
        Long salesCount = getSalesCount(from, to);
        List<OrderReportRow> orders = orderRepository.findOrdersForReport(from, to);
        List<ProductSalesRow> productSales = productRepository.getProductSalesReport(from, to);

        Workbook workbook = new XSSFWorkbook();

        // ========== Лист 1: Сводка ==========
        Sheet summarySheet = workbook.createSheet("Сводка");

        Row header = summarySheet.createRow(0);
        header.createCell(0).setCellValue("Период отчёта");
        header.createCell(1).setCellValue(from + " — " + to);

        Row revRow = summarySheet.createRow(2);
        revRow.createCell(0).setCellValue("Общая выручка");
        revRow.createCell(1).setCellValue(revenue.doubleValue());

        Row countRow = summarySheet.createRow(3);
        countRow.createCell(0).setCellValue("Количество заказов");
        countRow.createCell(1).setCellValue(salesCount);

        summarySheet.autoSizeColumn(0);
        summarySheet.autoSizeColumn(1);

        // ========== Лист 2: Заказы ==========
        Sheet ordersSheet = workbook.createSheet("Заказы");

        // Заголовки
        Row orderHeader = ordersSheet.createRow(0);
        orderHeader.createCell(0).setCellValue("ID заказа");
        orderHeader.createCell(1).setCellValue("Дата");
        orderHeader.createCell(2).setCellValue("Клиент");
        orderHeader.createCell(3).setCellValue("Статус");
        orderHeader.createCell(4).setCellValue("Сумма (₽)");

        // Данные заказов
        int orderRowNum = 1;
        for (OrderReportRow row : orders) {
            Row r = ordersSheet.createRow(orderRowNum++);
            r.createCell(0).setCellValue(row.orderId());
            r.createCell(1).setCellValue(row.date().toString());
            r.createCell(2).setCellValue(row.customer());
            r.createCell(3).setCellValue(row.status());
            r.createCell(4).setCellValue(row.total().doubleValue());
        }

        // Авторазмер колонок
        for (int i = 0; i < 5; i++) {
            ordersSheet.autoSizeColumn(i);
        }

        // ========== Лист 3: Продажи товаров ==========
        Sheet productsSheet = workbook.createSheet("Продажи товаров");

        // Заголовки
        Row prodHeader = productsSheet.createRow(0);
        prodHeader.createCell(0).setCellValue("Товар");
        prodHeader.createCell(1).setCellValue("Категория");
        prodHeader.createCell(2).setCellValue("Количество продано");
        prodHeader.createCell(3).setCellValue("Выручка от товара (₽)");

        // Данные по товарам
        int prodRowNum = 1;
        for (ProductSalesRow row : productSales) {
            Row r = productsSheet.createRow(prodRowNum++);
            r.createCell(0).setCellValue(row.productName());
            r.createCell(1).setCellValue(row.category());
            r.createCell(2).setCellValue(row.quantity());
            r.createCell(3).setCellValue(row.revenue().doubleValue());
        }

        // Авторазмер колонок
        for (int i = 0; i < 4; i++) {
            productsSheet.autoSizeColumn(i);
        }

        // Запись в байтовый поток
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();

        return out.toByteArray();
    }
}