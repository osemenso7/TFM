import { useContext } from 'react';
import { ImportContext } from '../../Context/ImportContext';

import useTableManager from '../UseTableManager';

const useSketchTable  = (importData) => {

    const context = useContext(ImportContext);

    if (!context) {
        throw new Error('useSketchTable  debe utilizarse dentro de ImportProvider');
    }

    const { expandedCategories, setExpandedCategories } = context;

    const transactions = importData?.transactions ?? [];

    return useTableManager(transactions, expandedCategories, setExpandedCategories);
};

export default useSketchTable ;