package com.finantialWeb.FinantialWeb.module_rules.data.model;

import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.RuleField;
import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.RuleOperator;
import com.finantialWeb.FinantialWeb.module_rules.utils.Consts;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rule_conditions")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RuleCondition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = Consts.RULE_ID, nullable = false)
    private Rule rule;

    @Enumerated(EnumType.STRING)
    @Column(name = Consts.FIELD, nullable = false, length = 30)
    private RuleField field;

    @Enumerated(EnumType.STRING)
    @Column(name = Consts.OPERATOR, nullable = false, length = 30)
    private RuleOperator operator;

    @Column(name = Consts.VALUE, nullable = false, length = Consts.MAX_CONDITION_VALUE_LENGTH)
    private String value;
}