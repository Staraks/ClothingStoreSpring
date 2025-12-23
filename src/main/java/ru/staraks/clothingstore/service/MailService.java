package ru.staraks.clothingstore.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import ru.staraks.clothingstore.entity.Order;
import ru.staraks.clothingstore.entity.OrderDetail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.math.BigDecimal;

@Service
public class MailService {

    @Autowired
    private JavaMailSender mailSender;

    private static final String FROM_EMAIL = "aksyonove2025@mail.ru";

    // ================== ПИСЬМО ПРИ РЕГИСТРАЦИИ ==================
    public void sendRegistrationConfirmation(String toEmail, String userName) {
        String subject = "Добро пожаловать в Clothing Store!";

        String htmlBody = String.format("""
                <h2>Здравствуйте, %s!</h2>
                <p>Спасибо за регистрацию в нашем интернет-магазине одежды.</p>
                <p>Теперь вы можете просматривать каталог, добавлять товары в корзину и оформлять заказы.</p>
                <p>Приятных покупок!</p>
                <hr>
                <p style="color: #777; font-size: 12px;">Clothing Store</p>
                """,
                userName == null || userName.isBlank()
                        ? "дорогой покупатель"
                        : escapeHtml(userName)
        );

        sendHtmlEmail(toEmail, subject, htmlBody);
    }

    // ================== ПИСЬМО С ЧЕКОМ ЗАКАЗА ==================
    public void sendOrderConfirmation(String toEmail, Order order) {
        String subject = "Заказ #" + order.getId() + " подтверждён";

        // ---------- Строка товара (теперь с брендом) ----------
        final String ROW_TEMPLATE = """
                <tr>
                    <td style="padding: 8px; border: 1px solid #ddd;">%s</td>
                    <td style="padding: 8px; border: 1px solid #ddd; text-align: center;">%s</td>
                    <td style="padding: 8px; border: 1px solid #ddd; text-align: center;">%s</td>
                    <td style="padding: 8px; border: 1px solid #ddd; text-align: center;">%d шт.</td>

                    <!-- Цена за 1 шт -->
                    <td style="padding: 8px; border: 1px solid #ddd; text-align: right; color: #555;">
                        %.2f ₽<br>
                        <span style="font-size: 11px; color: #888;">за 1 шт.</span>
                    </td>

                    <!-- Сумма -->
                    <td style="padding: 8px; border: 1px solid #ddd; text-align: right; font-weight: bold;">
                        %.2f ₽<br>
                        <span style="font-size: 11px; color: #888;">
                            %.2f × %d
                        </span>
                    </td>
                </tr>
                """;

        StringBuilder itemsHtml = new StringBuilder();

        for (OrderDetail item : order.getOrderDetails()) {
            String productName = item.getProductSize().getProduct().getName();
            String brand = item.getProductSize().getProduct().getBrand();
            String brandDisplay = (brand != null && !brand.isBlank()) ? escapeHtml(brand) : "—";
            String sizeName = item.getProductSize().getSize().getSizeName();

            BigDecimal lineTotal = item.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            itemsHtml.append(String.format(
                    ROW_TEMPLATE,
                    escapeHtml(productName),
                    brandDisplay,                    // ← Бренд
                    escapeHtml(sizeName),
                    item.getQuantity(),
                    item.getPrice().doubleValue(),   // цена за 1 шт
                    lineTotal.doubleValue(),         // сумма
                    item.getPrice().doubleValue(),   // цена
                    item.getQuantity()               // количество
            ));
        }

        // ---------- Основное тело письма ----------
        String htmlBody = String.format("""
                <h2>Спасибо за ваш заказ!</h2>

                <p>Ваш заказ <strong>#%d</strong> успешно оформлен и принят в обработку.</p>

                <p><strong>Адрес доставки:</strong> %s</p>

                <h3>Состав заказа:</h3>

                <table style="width: 100%%; border-collapse: collapse; margin-top: 10px;">
                    <thead style="background-color: #f4f4f4;">
                        <tr>
                            <th style="padding: 10px; border: 1px solid #ddd;">Товар</th>
                            <th style="padding: 10px; border: 1px solid #ddd;">Бренд</th>
                            <th style="padding: 10px; border: 1px solid #ddd;">Размер</th>
                            <th style="padding: 10px; border: 1px solid #ddd;">Кол-во</th>
                            <th style="padding: 10px; border: 1px solid #ddd;">Цена за 1 шт.</th>
                            <th style="padding: 10px; border: 1px solid #ddd;">Сумма</th>
                        </tr>
                    </thead>
                    <tbody>
                        %s
                    </tbody>
                    <tfoot>
                        <tr>
                            <td colspan="5"
                                style="padding: 10px; text-align: right; font-weight: bold;">
                                Итого:
                            </td>
                            <td style="padding: 10px; font-weight: bold;">
                                %.2f ₽
                            </td>
                        </tr>
                    </tfoot>
                </table>

                <p>Статус заказа: <strong>%s</strong></p>

                <p>Мы свяжемся с вами в ближайшее время для уточнения деталей доставки.</p>

                <hr>
                <p style="color: #777; font-size: 12px;">
                    Clothing Store — ваш надёжный магазин одежды
                </p>
                """,
                order.getId(),
                order.getShippingAddress() != null
                        ? escapeHtml(order.getShippingAddress())
                        : "не указан",
                itemsHtml.toString(),
                order.getTotalAmount().doubleValue(),
                escapeHtml(order.getStatus())
        );

        sendHtmlEmail(toEmail, subject, htmlBody);
    }

    // ================== HTML ESCAPE ==================
    private String escapeHtml(String input) {
        if (input == null) return "";
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    // ================== ОТПРАВКА ПИСЬМА ==================
    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(FROM_EMAIL);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException(
                    "Ошибка отправки email: " + e.getMessage(), e
            );
        }
    }
}