package com.sheikah.register.services;

import com.sheikah.register.dto.request.CreateSpecimenRequest;
import com.sheikah.register.dto.request.UpdateSpecimenRequest;
import com.sheikah.register.dto.response.SpecimenResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface SpecimenService {
    SpecimenResponse createSpecimen(CreateSpecimenRequest request);
    Page<SpecimenResponse> getAllSpecimens(Pageable pageable);
    SpecimenResponse getSpecimenById(UUID id);
    SpecimenResponse updateSpecimen(UUID id, UpdateSpecimenRequest request);
    SpecimenResponse deleteSpecimen(UUID id);
}
