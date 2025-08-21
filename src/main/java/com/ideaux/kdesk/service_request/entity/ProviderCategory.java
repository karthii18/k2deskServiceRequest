package com.ideaux.kdesk.service_request.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ProviderCategory extends AuditEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.CHAR)
    private UUID providerCategoryId;

    private UUID providerId;

//    @ManyToOne
//    @JoinColumn(name = "service_category_id")
//    private ServiceCategoryEntity serviceCategory;

    private UUID serviceCategoryId;

    @ElementCollection
    @CollectionTable(name = "provider_category_zip_codes",
            joinColumns = @JoinColumn(name = "provider_category_id"))
    @Column(name = "zip_code")
    private List<String> zipCodes = new ArrayList<>();
}
