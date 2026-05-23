package com.sheikah.register.services;

import com.sheikah.register.dto.request.CreateSpecimenRequest;
import com.sheikah.register.dto.request.UpdateSpecimenRequest;
import com.sheikah.register.dto.response.SpecimenResponse;
import com.sheikah.register.entities.Specimen;
import com.sheikah.register.exceptions.ResourceNotFoundException;
import com.sheikah.register.mappers.SpecimenMapper;
import com.sheikah.register.repositories.SpecimenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SpecimenServiceImpl implements SpecimenService {

    private final SpecimenRepository specimenRepository;
    private final SpecimenMapper specimenMapper;

    @Override
    @Transactional
    public SpecimenResponse createSpecimen(CreateSpecimenRequest request) {
        return specimenMapper.toDto(
                specimenRepository.save(specimenMapper.toEntityCreate(request))
        );
    }

    @Override
    public Page<SpecimenResponse> getAllSpecimens(Pageable pageable) {
        Page<Specimen> specimens = specimenRepository.findAll(pageable);
        if (specimens.isEmpty())
            throw new ResourceNotFoundException("No specimens are registered in Hyrule");
        return specimenMapper.toPageDto(specimens);
    }

    @Override
    public SpecimenResponse getSpecimenById(UUID id) {
        return specimenMapper.toDto(
                specimenRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Specimen not found in Sheikah Slate records"))
        );
    }

    @Override
    @Transactional
    public SpecimenResponse updateSpecimen(UUID id, UpdateSpecimenRequest request) {
        this.getSpecimenById(id);
        return specimenMapper.toDto(
                specimenRepository.save(specimenMapper.toEntityUpdate(request, id))
        );
    }

    @Override
    @Transactional
    public SpecimenResponse deleteSpecimen(UUID id) {
        SpecimenResponse existing = this.getSpecimenById(id);
        specimenRepository.deleteById(id);
        return existing;
    }
}
