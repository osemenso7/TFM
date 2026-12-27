import * as TableUtils from '../Utils/TableUtils';

const useTableManager = (transactions, expandedCategories, setExpandedCategories) => {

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
        setExpandedCategories(current =>
            current.includes(categoryId)
                ? current.filter(id => id !== categoryId)
                : [...current, categoryId]
        );
    };

    const getTotal = (categoriesMarked) => {
        return TableUtils.getTotal(transactions, categoriesMarked);
    };

    return {
        getCategoryTransactions,
        getCategoryTotal,
        hasTransactions,
        isCategoryExpanded,
        handleToggleCategory,
        getTotal
    };
};

export default useTableManager;