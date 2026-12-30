package com.harucourse.sample.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.harucourse.common.entity.BaseEntity;
import com.harucourse.sample.type.SampleStatus;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 공통 시각과 enum 변환 시험용 Entity */
@Getter
@Entity
@Table(name = "samples")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Sample extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private SampleStatus status;

    /** 상태를 지정해 생성, null 허용 */
    public Sample(SampleStatus status) {

        this.status = status;
    }

    /** 완료 상태로 변경 */
    public void complete() {

        this.status = SampleStatus.DONE;
    }
}
