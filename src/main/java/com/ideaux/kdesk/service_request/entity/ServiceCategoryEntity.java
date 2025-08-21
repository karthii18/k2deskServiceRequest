package com.ideaux.kdesk.service_request.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ServiceCategoryEntity extends AuditEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.CHAR)
    private UUID categoryId;
    private String categoryName;
    private String description;
    private double commission;
    private Double totalValue;
    private Double gst;
    private UUID imageId;
    private List<String> tags;
    private boolean deleted = false;

}
