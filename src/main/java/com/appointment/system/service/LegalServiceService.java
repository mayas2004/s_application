package com.appointment.system.service;

import com.appointment.system.dto.response.ServiceResponse;
import com.appointment.system.entity.LegalService;
import com.appointment.system.repository.LegalServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class LegalServiceService {
    
    private final LegalServiceRepository legalServiceRepository;
    
    public List<ServiceResponse> getAllServices() {
        List<LegalService> services = legalServiceRepository.findAll();
        
        return services.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    private ServiceResponse convertToResponse(LegalService service) {
        return ServiceResponse.builder()
            .id(service.getId())
            .name(service.getName())
            .description(service.getDescription())
            .duration(service.getDuration())
            .price(service.getPrice())
            .build();
    }
}