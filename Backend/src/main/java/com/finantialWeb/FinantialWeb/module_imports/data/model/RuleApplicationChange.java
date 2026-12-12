package com.finantialWeb.FinantialWeb.module_imports.data.model;

import com.finantialWeb.FinantialWeb.module_categories.data.model.Category;
import com.finantialWeb.FinantialWeb.module_imports.utils.Consts;
import com.finantialWeb.FinantialWeb.module_users.data.model.User;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rule_application_changes")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RuleApplicationChange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = Consts.USERID, nullable = false)
    private User user;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = Consts.TRANSACTIONID, nullable = false, unique = true)
    private Transaction transaction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = Consts.PREVIOUS_CATEGORY_ID)
    private Category previousCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = Consts.PREVIOUS_CLASSIFICATION_SOURCE, nullable = false, length = 20)
    private ClassificationSource previousClassificationSource;
}