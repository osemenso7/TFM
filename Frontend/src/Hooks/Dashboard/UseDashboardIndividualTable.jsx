import { useContext } from 'react';
import { DashboardContext } from '../../Context/DashboardContext';

import useTableManager from '../UseTableManager';

const useDashboardIndividualTable = () => {

    const dashboardContext = useContext(DashboardContext);

    if (!dashboardContext) {
        throw new Error('useDashboardIndividualTable debe utilizarse dentro de DashboardProvider');
    }

    const { individualImport, expandedCategories, setExpandedCategories } = dashboardContext;

    const transactions = individualImport?.transactions ?? [];

    const tableManager = useTableManager(transactions, expandedCategories, setExpandedCategories);

    return {
        individualImport,
        ...tableManager
    }
};

export default useDashboardIndividualTable;