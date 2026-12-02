package com.finantialWeb.FinantialWeb.module_rules.data.model;

import com.finantialWeb.FinantialWeb.module_categories.data.model.Category;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.MatchType;
import com.finantialWeb.FinantialWeb.module_rules.utils.Consts;
import com.finantialWeb.FinantialWeb.module_users.data.model.User;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rules")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Rule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = Consts.USERID, nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = Consts.CATEGORYID, nullable = false)
    private Category category;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = Consts.MATCH_TYPE, nullable = false, length = 10)
    private MatchType matchType = MatchType.AND;

    @Column(name = Consts.PRIORITY, nullable = false)
    private Integer priority;

    @Builder.Default
    @Column(name = Consts.ENABLED, nullable = false)
    private Boolean enabled = true;
}