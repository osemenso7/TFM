import { useMemo } from 'react';

import * as TableUtils from '../../Utils/TableUtils';

const useDashboardSummary = (imports, categoriesMarked) => {

    const groupedImports = useMemo(() => TableUtils.groupImportsByCategory(imports), [imports]);

    const summary = useMemo(() => {
        const categoryTotals = new Map();
        const importTotals = new Map();
        let total = 0;

        for (const [importId, groupedCategories] of groupedImports) {
            let importTotal = 0;

            for (const categoryId of categoriesMarked) {
                const categoryTotal = groupedCategories.get(categoryId)?.total ?? 0;
                categoryTotals.set(categoryId, (categoryTotals.get(categoryId) ?? 0) + categoryTotal);
                importTotal += categoryTotal;
            }

            importTotals.set(importId, importTotal);
            total += importTotal;
        }

        return {
            categoryTotals,
            importTotals,
            total
        };
    }, [groupedImports, categoriesMarked]);

    const getGroupedTransactions = (importId) => {
        return groupedImports.get(importId) ?? new Map();
    };

    const getCategoryTotal = (importId, categoryId) => {
        return groupedImports.get(importId)?.get(categoryId)?.total ?? 0;
    };

    const getCategoryGlobalTotal = (categoryId) => {
        return summary.categoryTotals.get(categoryId) ?? 0;
    };

    const getImportTotal = (importId) => {
        return summary.importTotals.get(importId) ?? 0;
    };

    return {
        getGroupedTransactions,
        getCategoryTotal,
        getCategoryGlobalTotal,
        getImportTotal,
        total: summary.total
    };
};

export default useDashboardSummary;