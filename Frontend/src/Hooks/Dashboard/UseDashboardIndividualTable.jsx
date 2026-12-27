import { useContext } from 'react';
import { DashboardContext } from '../../Context/DashboardContext';

import * as TableUtils from '../../Utils/TableUtils';

const useDashboardIndividualTable = () => {

    const dashboardContext = useContext(DashboardContext);

    if (!dashboardContext) {
        throw new Error('useDashboardIndividualTable debe utilizarse dentro de DashboardProvider');
    }

    const { individualImport, expandedCategories, setExpandedCategories } = dashboardContext;

    const transactions = individualImport?.transactions ?? [];

    const getCategoryTransactions = (categoryId) => {
        return TableUtils.getCategoryTransactions(transactions, categoryId);
    };

    const getCategoryTotal = (categoryId) => {
        return TableUtils.getCategoryTotal(transactions, categoryId);
    };

    const hasTransactions = (categoryId) => {
        return TableUtils.hasTransactions(transactions, categoryId);
    };

    const getTotal = (categoriesMarked) => {
        return TableUtils.getTotal(transactions, categoriesMarked);
    };

    const isCategoryExpanded = (categoryId) => {
        return expandedCategories.includes(categoryId);
    };

    const handleToggleCategory = (categoryId) => {
        setExpandedCategories(current =>
            current.includes(categoryId)
                ? current.filter(id => id !== categoryId)
                : [...current, categoryId]
        );
    };

    return {
        individualImport,
        getCategoryTransactions,
        getCategoryTotal,
        hasTransactions,
        isCategoryExpanded,
        getTotal,
        handleToggleCategory
    };
};

export default useDashboardIndividualTable;