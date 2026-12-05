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
import '../Styles/Errors.css';

const Sketch = () => {

    const { token } = useAuth();

    const { categories, globalCategories, userCategories, savedCategories, processingCategories, errorCategories, handleCreateCategory, handleDeleteCategory } = useCategories(token);
    const { categoriesMarked, categoriesReady, handleCategoriesSelected } = useCategoriesMarked(savedCategories);

    const { rules, processingRules, errorRules, errorRuleForm, handleCreateRule, handleUpdateRule, handleDeleteRule, handleReorderRules, handleRefreshRules, handleClearRuleFormError } = useRules(token);
    const { rulesMarked, rulesReady, handleRulesSelected } = useRulesMarked(rules);

    const { fileInputRef, importData, processingImport, errorImport, handleImport, handleFileSelected, handleRefreshImport, handleUpdateTransactionCategory } = useImport(token);
    const { processingSave, errorSave, handleSave } = useSave(token, categoriesMarked, rulesMarked, categoriesReady, rulesReady);

    const handleExport = () => {
        // Aquí puedes implementar la lógica para exportar los datos de las categorías seleccionadas
        console.log('Exportando categorías:', categoriesMarked);
    }

    const processing = processingCategories || processingRules || processingImport || processingSave;
    const canSave = categoriesReady && rulesReady && !processing;

    return (
        <div className="sketch">
            <CategoriesPanel
                processing={processing || !categoriesReady}
                errorCategories={errorCategories}
                globalCategories={globalCategories}
                userCategories={userCategories}
                categoriesMarked={categoriesMarked}
                handleCategoriesSelected={handleCategoriesSelected}
                handleCreateCategory={handleCreateCategory}
                handleDeleteCategory={handleDeleteCategory}
                handleRefreshImport={handleRefreshImport}
                handleRefreshRules={handleRefreshRules}
            />

            <div className="sketch__workspace">
                <SketchHeader
                    processing={processing}
                    fileInputRef={fileInputRef}
                    canSave={canSave}
                    errorSave={errorSave}
                    handleImport={handleImport}
                    handleFileSelected={handleFileSelected}
                    handleSave={handleSave}
                    handleExport={handleExport}
                />

                <div className="workspace__content">
                    <SketchTable
                        processing={processing || !categoriesReady}
                        categories={categories}
                        categoriesMarked={categoriesMarked}
                        importData={importData}
                        errorImport={errorImport}
                        handleUpdateTransactionCategory={handleUpdateTransactionCategory}
                    />
                    
                    <RulesPanel
                        processing={processing || !rulesReady || !categoriesReady}
                        errorRules={errorRules}
                        errorRuleForm={errorRuleForm}
                        rules={rules}
                        rulesMarked={rulesMarked}
                        categories={categories}
                        handleRulesSelected={handleRulesSelected}
                        handleCreateRule={handleCreateRule}
                        handleUpdateRule={handleUpdateRule}
                        handleDeleteRule={handleDeleteRule}
                        handleReorderRules={handleReorderRules}
                        handleClearRuleFormError={handleClearRuleFormError}
                    />
                </div>
            </div>
        </div>
    );
};

export default Sketch;