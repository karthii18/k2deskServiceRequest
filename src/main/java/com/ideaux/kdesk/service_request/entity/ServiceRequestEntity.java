package com.ideaux.kdesk.service_request.entity;

import com.ideaux.kdesk.service_request.customData.RequestStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ServiceRequestEntity extends AuditEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "request_id")
    private UUID requestId;

    @ManyToOne
    @JoinColumn(name = "service_category_id")
    private ServiceCategoryEntity serviceCategory;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "provider_id")
    private UUID providerId;

    @Column(name = "request_date")
    @Temporal(TemporalType.DATE)
    private LocalDate requestDate;

    @Column(name = "request_time")
    private LocalTime requestTime;

    @Column(name = "address")
    private String address;

    @Column(name = "status")
    private RequestStatus status;
    @Column(name = "pin_code")
    String pinCode;
    @Column(name = "city")
    String city;
    @Column(name = "land_mark")
    String landMark;
    @Column(name = "instructions")
    String instructions;



}
//@Entity
//@Getter
//@Setter
//@Builder
//@AllArgsConstructor
//@NoArgsConstructor
//public class ServiceRequestEntity extends AuditEntity {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    @JdbcTypeCode(SqlTypes.VARCHAR)
//    @Column(name = "request_id")
//    private UUID requestId;
//
//    @ManyToOne
//    @JoinColumn(name = "service_category_id")
//    private ServiceCategoryEntity serviceCategory;
//
//    @Column(name = "user_id", nullable = false)
//    private UUID userId;
//
//    @Column(name = "provider_id")
//    private UUID providerId;
//
//    @Column(name = "request_date", nullable = false)
//    private LocalDate requestDate;
//
//    @Column(name = "request_time")
//    private LocalTime requestTime;
//
//    @Column(name = "address", nullable = false)
//    private String address;
//
//    @Enumerated(EnumType.STRING)
//    @Column(name = "status", nullable = false)
//    private RequestStatus status;
//
//    @Column(name = "pin_code")
//    private String pinCode;
//
//    @Column(name = "city")
//    private String city;
//
//    @Column(name = "land_mark")
//    private String landMark;
//
//    @Column(name = "instructions")
//    private String instructions;
//}
