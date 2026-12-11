package com.abed.perfumeshop.notification.service.impl;

import com.abed.perfumeshop.branding.dto.BrandingDTO;
import com.abed.perfumeshop.branding.service.BrandingService;
import com.abed.perfumeshop.common.enums.NotificationType;
import com.abed.perfumeshop.notification.dto.response.EmailNotificationDTO;
import com.abed.perfumeshop.notification.dto.response.NotificationDTO;
import com.abed.perfumeshop.notification.entity.Notification;
import com.abed.perfumeshop.notification.repo.NotificationRepo;
import com.abed.perfumeshop.notification.service.NotificationSender;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class EmailNotificationSender implements NotificationSender {

    private final NotificationRepo notificationRepo;
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final BrandingService brandingService;

    @Override
    @Async
    public void send(NotificationDTO notificationDTO) {
        // Validate DTO type
        if (!(notificationDTO instanceof EmailNotificationDTO emailNotificationDTO)) {
            log.error("Invalid DTO type for EmailNotificationSender. Expected EmailNotificationDTO but got {}",
                    notificationDTO.getClass().getSimpleName());
            return;
        }

        try {
            // Send email to recipient
            sendEmail(emailNotificationDTO);

            // Save notification to database
            saveNotification(emailNotificationDTO);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    @Override
    public NotificationType getType() {
        return NotificationType.EMAIL;
    }

    // ========== Private Helper Methods ==========
    private void sendEmail(EmailNotificationDTO emailNotificationDTO) throws MessagingException {
        // Create and configure email message
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(
                mimeMessage,
                MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                StandardCharsets.UTF_8.name()
        );

        helper.setTo(emailNotificationDTO.getRecipient());
        helper.setSubject(brandedSubject(emailNotificationDTO));

        // Use template if provided
        if (emailNotificationDTO.getTemplateName() != null){
            Locale locale = templateLocale(emailNotificationDTO.getTemplateName());
            BrandingDTO brand = brandingService.getBranding(locale);

            Map<String, Object> variables = emailNotificationDTO.getTemplateVariables() != null
                    ? new HashMap<>(emailNotificationDTO.getTemplateVariables())
                    : new HashMap<>();
            variables.put("brand", brand);

            Context context = new Context();
            context.setVariables(variables);
            String htmlContent = templateEngine.process(emailNotificationDTO.getTemplateName(), context);
            helper.setText(htmlContent , true);
        } else {
            // If no template send text body directly
            helper.setText(emailNotificationDTO.getBody(), true);
        }

        // Send email
        mailSender.send(mimeMessage);
    }

    private String brandedSubject(EmailNotificationDTO emailNotificationDTO) {
        String subject = emailNotificationDTO.getSubject();
        if (subject == null) {
            return null;
        }
        String storeName = brandingService.getStoreName(templateLocale(emailNotificationDTO.getTemplateName()));
        return subject
                .replace("Perfume Shop", storeName)
                .replace("Perfume Store", storeName);
    }

    private Locale templateLocale(String templateName) {
        if (templateName != null && templateName.startsWith("ar/")) {
            return Locale.forLanguageTag("ar");
        }
        return Locale.ENGLISH;
    }

    private void saveNotification(EmailNotificationDTO emailNotificationDTO) {
        try {
            Notification notificationToSave = Notification.builder()
                    .subject(emailNotificationDTO.getSubject())
                    .recipient(emailNotificationDTO.getRecipient())
                    .body(emailNotificationDTO.getBody())
                    .type(NotificationType.EMAIL)
                    .order(emailNotificationDTO.getOrder())
                    .coupon(emailNotificationDTO.getCoupon())
                    .build();

            notificationRepo.save(notificationToSave);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

}
