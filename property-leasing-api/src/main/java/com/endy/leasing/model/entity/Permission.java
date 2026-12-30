package com.endy.leasing.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "permission")
public class Permission extends BaseEntity {

    /** Format RESOURCE:ACTION, for example LEASE:CREATE. */
    @Column(nullable = false, unique = true, length = 60)
    private String code;
}
