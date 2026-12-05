import { createContext, useState } from 'react';

export const RulesContext = createContext();

export const RulesProvider = ({ children }) => {
    const [rulesMarked, setRulesMarked] = useState(null);

    const rulesContextValue = { rulesMarked, setRulesMarked };

    return (
        <RulesContext.Provider value={rulesContextValue}>
            {children}
        </RulesContext.Provider>
    );
};