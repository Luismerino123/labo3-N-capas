package com.sheikah.register.controllers;

import com.sheikah.register.dto.request.CreateSpecimenRequest;
import com.sheikah.register.dto.request.UpdateSpecimenRequest;
import com.sheikah.register.dto.response.GeneralResponse;
import com.sheikah.register.dto.response.PageableResponse;
import com.sheikah.register.dto.response.SpecimenResponse;
import com.sheikah.register.services.SpecimenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/specimens")
@RequiredArgsConstructor
public class SpecimenController {

    private final SpecimenService specimenService;

    // --- Utility ---

    private <T> ResponseEntity<GeneralResponse<T>> buildResponse(
            T data,
            String message,
            HttpStatus status,
            HttpServletRequest request) {

        return ResponseEntity.status(status).body(
                GeneralResponse.<T>builder()
                        .message(message)
                        .status(status.value())
                        .timestamp(LocalDateTime.now())
                        .path(request.getRequestURI())
                        .data(data)
                        .build()
        );
    }

    // --- Endpoints ---

    @PostMapping
    public ResponseEntity<GeneralResponse<SpecimenResponse>> createSpecimen(
            @Valid @RequestBody CreateSpecimenRequest request,
            HttpServletRequest httpRequest) {

        SpecimenResponse created = specimenService.createSpecimen(request);
        return buildResponse(created, "Specimen registered in the Sheikah Slate", HttpStatus.CREATED, httpRequest);
    }

    @GetMapping
    public ResponseEntity<GeneralResponse<PageableResponse<SpecimenResponse>>> getAllSpecimens(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder,
            HttpServletRequest httpRequest) {

        Sort sort = sortOrder.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<SpecimenResponse> pageResult = specimenService.getAllSpecimens(pageable);

        PageableResponse<SpecimenResponse> pageableResponse = PageableResponse.<SpecimenResponse>builder()
                .content(pageResult.getContent())
                .currentPage(pageResult.getNumber())
                .totalPages(pageResult.getTotalPages())
                .totalElements(pageResult.getTotalElements())
                .pageSize(pageResult.getSize())
                .isFirst(pageResult.isFirst())
                .isLast(pageResult.isLast())
                .build();

        return buildResponse(pageableResponse, "Specimens retrieved successfully", HttpStatus.OK, httpRequest);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GeneralResponse<SpecimenResponse>> getSpecimenById(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {

        SpecimenResponse specimen = specimenService.getSpecimenById(id);
        return buildResponse(specimen, "Specimen found in Sheikah Slate records", HttpStatus.OK, httpRequest);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GeneralResponse<SpecimenResponse>> updateSpecimen(
            @PathVariable UUID id,
            @RequestBody UpdateSpecimenRequest request,
            HttpServletRequest httpRequest) {

        SpecimenResponse updated = specimenService.updateSpecimen(id, request);
        return buildResponse(updated, "Specimen data updated successfully", HttpStatus.OK, httpRequest);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<GeneralResponse<SpecimenResponse>> deleteSpecimen(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {

        SpecimenResponse deleted = specimenService.deleteSpecimen(id);
        return buildResponse(deleted, "Specimen removed from Sheikah Slate records", HttpStatus.OK, httpRequest);
    }
}
