package com.finantialWeb.FinantialWeb.module_dashboard.data.model;

import java.io.Serializable;

import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class UserDashboardImportId implements Serializable {

    private Long userId;
    private Long importId;
}