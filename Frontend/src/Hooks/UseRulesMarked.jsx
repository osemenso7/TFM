import { useContext, useEffect } from 'react';
import { RulesContext } from '../Context/RulesContext';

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

            return currentRulesMarked;
        });

    }, [rules, setRulesMarked]);

    const handleRulesSelected = (ruleId, isChecked) => {
        setRulesMarked((currentRulesMarked) =>
            isChecked
                ? [...(currentRulesMarked ?? []), ruleId]
                : (currentRulesMarked ?? []).filter((id) => id !== ruleId)
        );
    };

    return { rulesMarked: rulesMarked ?? [], handleRulesSelected };
};

export default useRulesMarked;