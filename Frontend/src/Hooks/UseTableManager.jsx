import { useContext } from 'react';
import { ImportContext } from '../Context/ImportContext';

const useTableManager = (importData) => {

    const context = useContext(ImportContext);

    if (!context) {
        throw new Error('useTableManager debe utilizarse dentro de ImportProvider');
    }

    const { expandedCategories, setExpandedCategories } = context;

    const transactions = importData?.transactions ?? [];

    const getCategoryTransactions = (categoryId) => {
        return transactions.filter(
            (transaction) => transaction.categoryId === categoryId
        );
    };

    const getCategoryTotal = (categoryId) => {
        return getCategoryTransactions(categoryId)
            .reduce((total, transaction) => total + transaction.amount, 0);
    };

    const hasTransactions = (categoryId) => {
        return getCategoryTransactions(categoryId).length > 0;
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
        return categoriesMarked.reduce((total, categoryId) => total + getCategoryTotal(categoryId), 0);
    };

    return { getCategoryTransactions, getCategoryTotal, hasTransactions, isCategoryExpanded, handleToggleCategory, getTotal };
};

export default useTableManager;