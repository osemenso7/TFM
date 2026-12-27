const useTableManager = (groupedTransactions, expandedCategories, setExpandedCategories) => {

    const getCategoryTransactions = (categoryId) => {
        return groupedTransactions.get(categoryId)?.transactions ?? [];
    };

    const getCategoryTotal = (categoryId) => {
        return groupedTransactions.get(categoryId)?.total ?? 0;
    };

    const hasTransactions = (categoryId) => {
        return groupedTransactions.has(categoryId);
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
        return categoriesMarked.reduce((total, categoryId) => total + getCategoryTotal(categoryId), 0);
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