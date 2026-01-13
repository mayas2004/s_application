package com.appointment.system.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ServiceResponse {
    private Long id;
    private String name;
    private String description;
    private Integer duration;
    private Double price;
}