package com.abed.perfumeshop.branding.controller;

import com.abed.perfumeshop.branding.dto.BrandingDTO;
import com.abed.perfumeshop.branding.service.BrandingService;
import com.abed.perfumeshop.common.res.Response;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public, read-only branding. There is deliberately no admin endpoint to change it:
 * branding is vendor-owned deployment configuration, not shop data.
 */
@RestController
@RequestMapping("/api/public/branding")
@RequiredArgsConstructor
public class PublicBrandingController {

    private final BrandingService brandingService;

    @GetMapping
    public ResponseEntity<Response<BrandingDTO>> getBranding() {
        return ResponseEntity.ok(
                Response.<BrandingDTO>builder()
                        .statusCode(HttpStatus.OK.value())
                        .message("branding.retrieved.successfully")
                        .data(brandingService.getBranding())
                        .build()
        );
    }

}
