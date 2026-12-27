package com.finantialWeb.FinantialWeb.module_dashboard.data.model;

import com.finantialWeb.FinantialWeb.module_dashboard.utils.Consts;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_dashboard_imports")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDashboardImport {

    @EmbeddedId
    @AttributeOverride(
        name = "userId",
        column = @Column(name = Consts.USERID)
    )
    @AttributeOverride(
        name = "importId",
        column = @Column(name = Consts.IMPORTID)
    )
    private UserDashboardImportId id;

    @Column(nullable = false)
    private Integer position;

    public static UserDashboardImport createUserDashboardImport(Long userId, Long importId, Integer position) {
        return new UserDashboardImport(new UserDashboardImportId(userId, importId), position);
    }
}