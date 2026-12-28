package com.finantialWeb.FinantialWeb.module_rules.controller.model;

import java.util.List;

import com.finantialWeb.FinantialWeb.module_rules.data.model.RuleEnums.MatchType;
import com.finantialWeb.FinantialWeb.module_rules.utils.Consts;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RuleRequestDto {

    @NotNull
    @Positive
    private Long categoryId;

    @NotNull
    private MatchType matchType;

    @NotEmpty
    @Size(max = Consts.MAX_CONDITIONS)
    private List<@NotNull @Valid RuleConditionRequestDto> conditions;
}