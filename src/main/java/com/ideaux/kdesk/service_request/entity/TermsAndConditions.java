package com.ideaux.kdesk.service_request.entity;


import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "terms_conditions")
@Data
public class TermsAndConditions {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.CHAR)
    private UUID id;

    private String fileName;

    private String fileType;

    @Lob
    private byte[] data;

    private LocalDateTime uploadedAt;


}
