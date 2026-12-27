import { useContext } from 'react';
import { ImportContext } from '../../Context/ImportContext';

import * as TableUtils from '../../Utils/TableUtils';

const useTableManager = (importData) => {

    const context = useContext(ImportContext);

    if (!context) {
        throw new Error('useTableManager debe utilizarse dentro de ImportProvider');
    }

    const { expandedCategories, setExpandedCategories } = context;

    const transactions = importData?.transactions ?? [];

    const getCategoryTransactions = (categoryId) => {
        return TableUtils.getCategoryTransactions(transactions, categoryId);
    };

    const getCategoryTotal = (categoryId) => {
        return TableUtils.getCategoryTotal(transactions, categoryId);
    };

    const hasTransactions = (categoryId) => {
        return TableUtils.hasTransactions(transactions, categoryId);
    };

    const isCategoryExpanded = (categoryId) => {
        return expandedCategories.includes(categoryId);
    };

    const handleToggleCategory = (categoryId) => {
        setExpandedCategories((currentExpandedCategories) =>
            currentExpandedCategories.includes(categoryId)
                ? currentExpandedCategories.filter((id) => id !== categoryId)
                : [...currentExpandedCategories, categoryId]
        );
    };

    const getTotal = (categoriesMarked) => {
        return TableUtils.getTotal(transactions, categoriesMarked);
    };

    return { getCategoryTransactions, getCategoryTotal, hasTransactions, isCategoryExpanded, handleToggleCategory, getTotal };
};

export default useTableManager;