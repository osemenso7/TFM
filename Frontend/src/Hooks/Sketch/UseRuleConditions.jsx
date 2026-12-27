import { useState } from 'react';

import { RULE_OPERATORS } from '../../Consts/RuleConsts';

const createEmptyCondition = () => ({
    field: 'CONCEPT',
    operator: 'CONTAINS',
    value: ''
});

const useRuleConditions = (rule) => {

    const [conditions, setConditions] = useState(rule?.conditions ?? [createEmptyCondition()]);

    const handleAddCondition = () => {
        setConditions((currentConditions) => [
            ...currentConditions,
            createEmptyCondition()
        ]);
    };

    const handleFieldChange = (index, field) => {
        setConditions((currentConditions) =>
            currentConditions.map((condition, currentIndex) =>
                currentIndex === index
                    ? {
                        ...condition,
                        field: field,
                        operator: RULE_OPERATORS[field][0],
                        value: ''
                    }
                    : condition
            )
        );
    };

    const handleOperatorChange = (index, operator) => {
        setConditions((currentConditions) =>
            currentConditions.map((condition, currentIndex) =>
                currentIndex === index
                    ? { ...condition, operator: operator }
                    : condition
            )
        );
    };

    const handleValueChange = (index, value) => {
        setConditions((currentConditions) =>
            currentConditions.map((condition, currentIndex) =>
                currentIndex === index
                    ? { ...condition, value: value }
                    : condition
            )
        );
    };

    const handleDeleteCondition = (index) => {
        setConditions((currentConditions) =>
            currentConditions.length > 1
                ? currentConditions.filter((_, currentIndex) => currentIndex !== index)
                : currentConditions
        );
    };

    return {
        conditions,
        handleAddCondition,
        handleFieldChange,
        handleOperatorChange,
        handleValueChange,
        handleDeleteCondition
    };
};

export default useRuleConditions;