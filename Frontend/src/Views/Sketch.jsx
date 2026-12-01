import { useState } from 'react';

import useAuth from '../Hooks/UseAuth';
import useCategories from '../Hooks/UseCategories';
import useCategoriesMarked from '../Hooks/UseCategoriesMarked';
import useImport from '../Hooks/UseImport';
import useSave from '../Hooks/UseSave';

import CategoriesPanel from '../Components/CategoriesPanel';
import SketchHeader from '../Components/SketchHeader';
import SketchTable from '../Components/SketchTable';

import '../Styles/Sketch.css';

const Sketch = () => {

    const [processing, setProcessing] = useState(false);
    const [error, setError] = useState('');

    const { token } = useAuth();

    const { categories, globalCategories, userCategories, savedCategories, creatingCategory, handleToggleCreateCategory, handleCreateCategory, handleDeleteCategory } = useCategories(token, setProcessing, setError);
    const { categoriesMarked, handleCategoriesSelected } = useCategoriesMarked(savedCategories);

    const { fileInputRef, importData, handleImport, handleFileSelected, handleRefreshImport, handleUpdateTransactionCategory } = useImport(token, setProcessing, setError);
    const { handleSave } = useSave(token, categoriesMarked, setProcessing, setError);

    const handleExport = () => {
        // Aquí puedes implementar la lógica para exportar los datos de las categorías seleccionadas
        console.log('Exportando categorías:', categoriesMarked);
    }

    return (
        <div className="sketch">
            <CategoriesPanel
                processing={processing}
                globalCategories={globalCategories}
                userCategories={userCategories}
                categoriesMarked={categoriesMarked}
                creatingCategory={creatingCategory}
                handleCategoriesSelected={handleCategoriesSelected}
                handleToggleCreateCategory={handleToggleCreateCategory}
                handleCreateCategory={handleCreateCategory}
                handleDeleteCategory={handleDeleteCategory}
                handleRefreshImport={handleRefreshImport}
            />

            <div className="sketch__workspace">
                <SketchHeader
                    processing={processing}
                    fileInputRef={fileInputRef}
                    handleImport={handleImport}
                    handleFileSelected={handleFileSelected}
                    handleSave={handleSave}
                    handleExport={handleExport}
                />

                <SketchTable
                    processing={processing}
                    categories={categories}
                    categoriesMarked={categoriesMarked}
                    importData={importData}
                    error={error}
                    handleUpdateTransactionCategory={handleUpdateTransactionCategory}
                />
            </div>
        </div>
    );
};

export default Sketch;