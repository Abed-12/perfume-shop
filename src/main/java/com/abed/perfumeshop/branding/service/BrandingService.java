package com.abed.perfumeshop.branding.service;

import com.abed.perfumeshop.branding.config.BrandingProperties;
import com.abed.perfumeshop.branding.dto.BrandingDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Single source of truth for vendor branding across the public API, emails and push notifications.
 * Values are read from the external {@code branding.yml}. Invalid values fail soft to defaults,
 * so a typo in a client file can never break the shop.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class BrandingService {

    private static final Pattern HEX_COLOR = Pattern.compile("^#([0-9a-fA-F]{3}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8})$");

    private static final String DEFAULT_NAME_AR = "متجر العطور";
    private static final String DEFAULT_NAME_EN = "Perfume Shop";
    private static final String DEFAULT_TAGLINE_AR = "عطور فاخرة بثبات طويل";
    private static final String DEFAULT_TAGLINE_EN = "Luxury perfumes with lasting scents";

    private static final String DEFAULT_PRIMARY = "#D4AF37";
    private static final String DEFAULT_PRIMARY_CONTRAST = "#000000";
    private static final String DEFAULT_SECONDARY = "#F4D03F";
    private static final String DEFAULT_ACCENT = "#F4D03F";
    private static final String DEFAULT_BACKGROUND = "#000000";
    private static final String DEFAULT_SURFACE = "#1A1A1A";
    private static final String DEFAULT_TEXT = "#FFFFFF";
    private static final String DEFAULT_TEXT_MUTED = "rgba(255,255,255,0.65)";
    private static final String DEFAULT_BORDER = "rgba(212,175,55,0.35)";
    private static final String DEFAULT_PRIMARY_DARK = "#8B6F47";
    private static final String DEFAULT_LIGHT_BACKGROUND = "#FFFFFF";

    private static final String DEFAULT_NEW_ORDER_IMAGE = "https://cdn-icons-png.flaticon.com/512/4304/4304282.png";
    private static final String DEFAULT_CANCELLED_IMAGE = "https://cdn-icons-png.flaticon.com/512/17050/17050517.png";

    private final BrandingProperties properties;

    public BrandingDTO getBranding() {
        return getBranding(resolveLocale());
    }

    public BrandingDTO getBranding(Locale locale) {
        BrandingProperties.Colors colors = orDefault(properties.getColors(), new BrandingProperties.Colors());
        BrandingProperties.Contact contact = orDefault(properties.getContact(), new BrandingProperties.Contact());
        BrandingProperties.Social social = orDefault(properties.getSocial(), new BrandingProperties.Social());
        BrandingProperties.Seo seo = orDefault(properties.getSeo(), new BrandingProperties.Seo());

        String name = localized(properties.getName(), locale, DEFAULT_NAME_AR, DEFAULT_NAME_EN);
        String tagline = localized(properties.getTagline(), locale, DEFAULT_TAGLINE_AR, DEFAULT_TAGLINE_EN);

        return BrandingDTO.builder()
                .name(name)
                .translatedName(localizedMap(properties.getName(), DEFAULT_NAME_AR, DEFAULT_NAME_EN))
                .tagline(tagline)
                .translatedTagline(localizedMap(properties.getTagline(), DEFAULT_TAGLINE_AR, DEFAULT_TAGLINE_EN))
                .logoUrl(blankToNull(properties.getLogoUrl()))
                .faviconUrl(blankToNull(properties.getFaviconUrl()))
                .colors(BrandingDTO.Colors.builder()
                        .primary(color(colors.getPrimary(), DEFAULT_PRIMARY))
                        .primaryContrast(color(colors.getPrimaryContrast(), DEFAULT_PRIMARY_CONTRAST))
                        .secondary(color(colors.getSecondary(), DEFAULT_SECONDARY))
                        .accent(color(colors.getAccent(), DEFAULT_ACCENT))
                        .background(color(colors.getBackground(), DEFAULT_BACKGROUND))
                        .surface(color(colors.getSurface(), DEFAULT_SURFACE))
                        .text(color(colors.getText(), DEFAULT_TEXT))
                        .textMuted(text(colors.getTextMuted(), DEFAULT_TEXT_MUTED))
                        .border(text(colors.getBorder(), DEFAULT_BORDER))
                        .primaryDark(color(colors.getPrimaryDark(), DEFAULT_PRIMARY_DARK))
                        .lightBackground(color(colors.getLightBackground(), DEFAULT_LIGHT_BACKGROUND))
                        .build())
                .contact(BrandingDTO.Contact.builder()
                        .email(blankToNull(contact.getEmail()))
                        .phone(blankToNull(contact.getPhone()))
                        .address(blankToNull(localized(contact.getAddress(), locale, null, null)))
                        .translatedAddress(localizedMap(contact.getAddress(), null, null))
                        .build())
                .social(BrandingDTO.Social.builder()
                        .facebook(blankToNull(social.getFacebook()))
                        .instagram(blankToNull(social.getInstagram()))
                        .whatsapp(blankToNull(social.getWhatsapp()))
                        .build())
                .seo(BrandingDTO.Seo.builder()
                        .title(blankToNull(localized(seo.getTitle(), locale, null, null)))
                        .translatedTitle(localizedMap(seo.getTitle(), null, null))
                        .description(blankToNull(localized(seo.getDescription(), locale, null, null)))
                        .translatedDescription(localizedMap(seo.getDescription(), null, null))
                        .ogImage(blankToNull(firstNonBlank(seo.getOgImage(), properties.getOgImage())))
                        .build())
                .build();
    }

    public String getStoreName(Locale locale) {
        return localized(properties.getName(), locale, DEFAULT_NAME_AR, DEFAULT_NAME_EN);
    }

    public String getFaviconUrl() {
        return blankToNull(firstNonBlank(properties.getFaviconUrl(), properties.getLogoUrl()));
    }

    public String getNewOrderImage() {
        return firstNonBlank(notification().getNewOrderImage(), DEFAULT_NEW_ORDER_IMAGE);
    }

    public String getCancelledImage() {
        return firstNonBlank(notification().getCancelledImage(), DEFAULT_CANCELLED_IMAGE);
    }

    private Locale resolveLocale() {
        Locale locale = LocaleContextHolder.getLocale();
        return locale != null && "ar".equalsIgnoreCase(locale.getLanguage()) ? Locale.forLanguageTag("ar") : Locale.ENGLISH;
    }

    private String localized(BrandingProperties.LocalizedText text, Locale locale,
                             String defaultAr, String defaultEn) {
        if (text == null) {
            return isArabic(locale) ? defaultAr : defaultEn;
        }
        String value = isArabic(locale) ? text.getAr() : text.getEn();
        if (value == null || value.isBlank()) {
            value = isArabic(locale) ? defaultAr : defaultEn;
        }
        return value;
    }

    /**
     * Both locales in one response, so the frontend can switch language without another request.
     * Empty values are omitted and the client falls back to the localized field.
     */
    private Map<String, String> localizedMap(BrandingProperties.LocalizedText text,
                                             String defaultAr, String defaultEn) {
        Map<String, String> values = new LinkedHashMap<>();
        String ar = localized(text, Locale.forLanguageTag("ar"), defaultAr, defaultEn);
        String en = localized(text, Locale.ENGLISH, defaultAr, defaultEn);
        if (ar != null && !ar.isBlank()) {
            values.put("ar", ar);
        }
        if (en != null && !en.isBlank()) {
            values.put("en", en);
        }
        return values;
    }

    private boolean isArabic(Locale locale) {
        return locale != null && "ar".equalsIgnoreCase(locale.getLanguage());
    }

    private String color(String value, String fallback) {
        if (value != null && HEX_COLOR.matcher(value.trim()).matches()) {
            return value.trim();
        }
        if (value != null && !value.isBlank()) {
            log.warn("Invalid branding color '{}', using default '{}'", value, fallback);
        }
        return fallback;
    }

    private String text(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private BrandingProperties.Notification notification() {
        return orDefault(properties.getNotification(), new BrandingProperties.Notification());
    }

    private <T> T orDefault(T value, T fallback) {
        return value != null ? value : fallback;
    }

    private String firstNonBlank(String first, String second) {
        return first != null && !first.isBlank() ? first.trim() : second;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
