import { createContext, useState } from 'react';

export const ImportContext = createContext();

export const ImportProvider = ({ children }) => {

    const [importData, setImportData] = useState(undefined);
    const [expandedCategories, setExpandedCategories] = useState([]);

    const importContextValue = { importData, setImportData, expandedCategories, setExpandedCategories };

    return (
        <ImportContext.Provider value={importContextValue}>
            {children}
        </ImportContext.Provider>
    );
};