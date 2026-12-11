package com.abed.perfumeshop.branding.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Vendor-owned branding for a single deployment.
 *
 * <p>Loaded from an external {@code branding.yml} (local: {@code ./config/branding.yml},
 * production: {@code /etc/secrets/branding.yml}). It is intentionally not editable
 * through any admin endpoint or UI.</p>
 */
@Data
@ConfigurationProperties(prefix = "branding")
public class BrandingProperties {

    private LocalizedText name = new LocalizedText();
    private LocalizedText tagline = new LocalizedText();
    private String logoUrl;
    private String faviconUrl;
    private String ogImage;
    private Colors colors = new Colors();
    private Contact contact = new Contact();
    private Social social = new Social();
    private Seo seo = new Seo();
    private Notification notification = new Notification();

    @Data
    public static class LocalizedText {
        private String ar;
        private String en;

        public boolean isEmpty() {
            return isBlank(ar) && isBlank(en);
        }
    }

    @Data
    public static class Colors {
        private String primary;
        private String primaryContrast;
        private String secondary;
        private String accent;
        private String background;
        private String surface;
        private String text;
        private String textMuted;
        private String border;
        /** Darker accent used for headings on light backgrounds (emails). */
        private String primaryDark;
        /** Base colour of the light pages (auth, checkout, profile) that hold dark cards. */
        private String lightBackground;
    }

    @Data
    public static class Contact {
        private String email;
        private String phone;
        private LocalizedText address = new LocalizedText();
    }

    @Data
    public static class Social {
        private String facebook;
        private String instagram;
        private String whatsapp;
    }

    @Data
    public static class Seo {
        private LocalizedText title = new LocalizedText();
        private LocalizedText description = new LocalizedText();
        private String ogImage;
    }

    @Data
    public static class Notification {
        private String newOrderImage;
        private String cancelledImage;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
