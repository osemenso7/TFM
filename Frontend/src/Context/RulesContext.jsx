import { createContext, useState } from 'react';

export const RulesContext = createContext();

export const RulesProvider = ({ children }) => {

    const [rules, setRules] = useState(null);
    const [rulesMarked, setRulesMarked] = useState(null);

    const rulesContextValue = {
        rules,
        setRules,
        rulesMarked,
        setRulesMarked
    };

    return (
        <RulesContext.Provider value={rulesContextValue}>
            {children}
        </RulesContext.Provider>
    );
};