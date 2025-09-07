package com.example.f1.provider.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExternalSession {
    private String id;
    private String sessionType;
    private Integer year;
    private String country;
    private String name;
    private String circuit;
    private String startTime;
}
