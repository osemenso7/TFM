export const groupTransactionsByCategory = (transactions) => {
    const categories = new Map();

    for (const transaction of transactions) {
        const categoryId = transaction.categoryId;

        if (!categories.has(categoryId)) {
            categories.set(categoryId, {
                transactions: [],
                total: 0
            });
        }

        const category = categories.get(categoryId);

        category.transactions.push(transaction);
        category.total += transaction.amount;
    }

    return categories;
};

export const groupImportsByCategory = (imports) => {
    const groupedImports = new Map();

    for (const importData of imports) {
        groupedImports.set(
            importData.id,
            groupTransactionsByCategory(importData.transactions)
        );
    }

    return groupedImports;
};