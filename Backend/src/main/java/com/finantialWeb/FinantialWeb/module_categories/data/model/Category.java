package com.finantialWeb.FinantialWeb.module_categories.data.model;

import com.finantialWeb.FinantialWeb.module_categories.utils.Consts;
import com.finantialWeb.FinantialWeb.module_users.data.model.User;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categories")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = Consts.NAME, nullable = false)
    private String name;

    @Column(name = Consts.IS_GLOBAL, nullable = false)
    private boolean isGlobal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = Consts.USER_ID)
    private User user;

    public boolean isUncategorized() {
        return isGlobal && Consts.UNCATEGORIZED.equals(name);
    }
}
