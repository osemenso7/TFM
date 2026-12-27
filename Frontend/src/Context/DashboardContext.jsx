import { createContext, useState } from 'react';

export const DashboardContext = createContext();

export const DashboardProvider = ({ children }) => {

    const [selectedImports, setSelectedImports] = useState(undefined);
    const [individualImport, setIndividualImport] = useState(undefined);
    const [expandedCategories, setExpandedCategories] = useState([]);

    const dashboardContextValue = { selectedImports, setSelectedImports, individualImport, setIndividualImport, expandedCategories, setExpandedCategories };

    return (
        <DashboardContext.Provider value={dashboardContextValue}>
            {children}
        </DashboardContext.Provider>
    );
};