import { useState } from 'react';

import useAuth from '../Hooks/UseAuth';
import useCategories from '../Hooks/UseCategories';
import useCategoriesMarked from '../Hooks/UseCategoriesMarked';
import useImport from '../Hooks/UseImport';
import useSave from '../Hooks/UseSave';
import useRules from '../Hooks/UseRules';
import useRulesMarked from '../Hooks/UseRulesMarked';

import CategoriesPanel from '../Components/CategoriesPanel';
import SketchHeader from '../Components/SketchHeader';
import SketchTable from '../Components/SketchTable';
import RulesPanel from '../Components/RulesPanel';

import '../Styles/Sketch.css';

const Sketch = () => {

    const { token } = useAuth();

    const [processing, setProcessing] = useState(false);
    const [error, setError] = useState('');

    const { categories, globalCategories, userCategories, savedCategories, handleCreateCategory, handleDeleteCategory } = useCategories(token, setProcessing, setError);
    const { categoriesMarked, handleCategoriesSelected } = useCategoriesMarked(savedCategories);

    const { rules, handleCreateRule, handleUpdateRule, handleDeleteRule, handleReorderRules } = useRules(token, setProcessing, setError);
    const { rulesMarked, handleRulesSelected } = useRulesMarked(rules);

    const { fileInputRef, importData, handleImport, handleFileSelected, handleRefreshImport, handleUpdateTransactionCategory } = useImport(token, setProcessing, setError);
    const { handleSave } = useSave(token, categoriesMarked, rulesMarked, setProcessing, setError);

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
                handleCategoriesSelected={handleCategoriesSelected}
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

                <div className="workspace__content">
                    <SketchTable
                        processing={processing}
                        categories={categories}
                        categoriesMarked={categoriesMarked}
                        importData={importData}
                        error={error}
                        handleUpdateTransactionCategory={handleUpdateTransactionCategory}
                    />
                    
                    <RulesPanel
                        processing={processing}
                        rules={rules}
                        rulesMarked={rulesMarked}
                        categories={categories}
                        handleRulesSelected={handleRulesSelected}
                        handleCreateRule={handleCreateRule}
                        handleUpdateRule={handleUpdateRule}
                        handleDeleteRule={handleDeleteRule}
                        handleReorderRules={handleReorderRules}
                    />
                </div>
            </div>
        </div>
    );
};

export default Sketch;