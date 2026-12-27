import { useContext, useMemo } from 'react';
import { ImportContext } from '../../Context/ImportContext';

import useTableManager from '../UseTableManager';
import * as TableUtils from '../../Utils/TableUtils';

const useSketchTable = () => {

    const context = useContext(ImportContext);

    if (!context) {
        throw new Error('useSketchTable debe utilizarse dentro de ImportProvider');
    }

    const { importData, expandedCategories, setExpandedCategories } = context;

    const groupedTransactions = useMemo(() =>
        TableUtils.groupTransactionsByCategory(importData?.transactions ?? []),
        [importData?.transactions]
    );

    return useTableManager(groupedTransactions, expandedCategories, setExpandedCategories);
};

export default useSketchTable;