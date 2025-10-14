package com.challenge.brokerapp.domain.model.entity;


import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@MappedSuperclass
@EqualsAndHashCode(of = "id")
@SuperBuilder
@NoArgsConstructor
@Getter
@Setter
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false, columnDefinition = "UUID")
    private UUID customerId;

    @Column(nullable = false)
    private String assetName;

    @CreationTimestamp
    @Column(updatable = false)
    private OffsetDateTime createDate;

    @UpdateTimestamp
    private OffsetDateTime updateDate;
}
