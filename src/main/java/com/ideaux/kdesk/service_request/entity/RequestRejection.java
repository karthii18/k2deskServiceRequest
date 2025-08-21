package com.ideaux.kdesk.service_request.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "request_rejections")
public class RequestRejection {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.CHAR)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "request_id")
    private ServiceRequestEntity serviceRequest;

    @Column(name = "provider_id")
    private UUID providerId;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;
}

