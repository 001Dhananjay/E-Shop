package com.drinkmart.controller;

import com.drinkmart.dto.ApiResponse;
import com.drinkmart.dto.pos.PosSaleRequest;
import com.drinkmart.dto.pos.PosSaleResponse;
import com.drinkmart.service.PosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller exposing REST API endpoints for POS operations.
 * Requires ROLE_ADMIN authority.
 */
@RestController
@RequestMapping("/admin/pos")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Point of Sale", description = "Admin offline POS transaction APIs")
public class PosController {

    private final PosService posService;

    @PostMapping("/sale")
    @Operation(summary = "Process a new offline POS checkout transaction")
    public ResponseEntity<ApiResponse<PosSaleResponse>> createPosSale(@Valid @RequestBody PosSaleRequest request) {
        PosSaleResponse response = posService.createPosSale(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("POS sale processed successfully", response));
    }
}
