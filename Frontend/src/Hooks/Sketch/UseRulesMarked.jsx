import { useContext, useEffect } from 'react';
import { RulesContext } from '../../Context/RulesContext';

const useRulesMarked = (rules) => {

    const context = useContext(RulesContext);

    if (!context) {
        throw new Error('useRulesMarked debe utilizarse dentro de RulesProvider');
    }

    const { rulesMarked, setRulesMarked } = context;

    useEffect(() => {
        if (rules === null) return;

        setRulesMarked((currentRulesMarked) => {
            if (currentRulesMarked === null) {
                return rules.filter(rule => rule.enabled).map(rule => rule.id);
            }

            const availableRuleIds = new Set(rules.map(rule => rule.id));

            return currentRulesMarked.filter(id => availableRuleIds.has(id));
        });

    }, [rules, setRulesMarked]);

    const handleRulesSelected = (ruleId, isChecked) => {
        setRulesMarked((currentRulesMarked) =>
            isChecked
                ? [...(currentRulesMarked ?? []), ruleId]
                : (currentRulesMarked ?? []).filter((id) => id !== ruleId)
        );
    };

    const rulesReady = rules !== null && rulesMarked !== null;
    const rulesChanged = rulesReady && rules.some(rule => rule.enabled !== rulesMarked.includes(rule.id));

    return { rulesMarked: rulesMarked ?? [], rulesReady, rulesChanged, handleRulesSelected };
};

export default useRulesMarked;