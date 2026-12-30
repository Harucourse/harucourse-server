package com.harucourse.common.entity;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import lombok.Getter;

/** 만든 시각과 바꾼 시각을 자동 기록하는 Entity의 부모 */
@Getter
@MappedSuperclass
public abstract class BaseEntity {

    @Column(updatable = false)
    private Instant createdAt;

    private Instant updatedAt;

    // 처음 저장할 때 두 시각을 같은 값으로 기록
    @PrePersist
    void recordCreation() {

        this.createdAt = now();
        this.updatedAt = createdAt;
    }

    // Entity 변경 저장 시각, 직접 실행한 UPDATE 쿼리에는 적용 안 됨
    @PreUpdate
    void recordUpdate() {

        this.updatedAt = now();
    }

    // DB의 소수점 6자리에 맞춘 현재 시각
    private static Instant now() {

        return Instant
                .now()
                .truncatedTo(ChronoUnit.MICROS);
    }
}
