import * as TableUtils from './TableUtils';

export const getCategoryColor = (categoryId) => {
    const hue = (categoryId * 137.508) % 360;
    return `hsl(${hue}, 55%, 60%)`;
};

export const getChartData = (imports, categories, categoriesMarked) => {
    const expenses = categories
        .filter(category => categoriesMarked.includes(category.id))
        .map(category => ({
            id: category.id,
            name: category.name,
            amount: TableUtils.getCategoryGlobalTotal(imports, category.id)
        }))
        .filter(category => category.amount < 0)
        .map(category => ({
            ...category,
            amount: Math.abs(category.amount)
        }));

    const totalExpenses = expenses.reduce((total, category) => total + category.amount, 0);

    return expenses.map(category => ({
        ...category,
        percentage: category.amount / totalExpenses * 100,
        fill: getCategoryColor(category.id)
    }));
};