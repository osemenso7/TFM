export const getCategoryTransactions = (transactions, categoryId) => {
    return transactions.filter(transaction => transaction.categoryId === categoryId);
};

export const getCategoryTotal = (transactions, categoryId) => {
    return getCategoryTransactions(transactions, categoryId).reduce((total, transaction) => total + transaction.amount, 0);
};

export const hasTransactions = (transactions, categoryId) => {
    return getCategoryTransactions(transactions, categoryId).length > 0;
};

export const getTotal = (transactions, categoriesMarked) => {
    return categoriesMarked.reduce((total, categoryId) => total + getCategoryTotal(transactions, categoryId), 0);
};

export const getCategoryGlobalTotal = (imports, categoryId) => {
    return imports.reduce((total, importData) =>
        total + getCategoryTotal(importData.transactions, categoryId), 0
    );
};

export const getGlobalTotal = (imports, categoriesMarked) => {
    return imports.reduce((total, importData) =>
        total + getTotal(importData.transactions, categoriesMarked), 0
    );
};