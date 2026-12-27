import useAuth from '../Hooks/UseAuth';
import useCategories from '../Hooks/UseCategories';
import useCategoriesMarked from '../Hooks/UseCategoriesMarked';
import useImport from '../Hooks/Sketch/UseImport';
import useSave from '../Hooks/Sketch/UseSave';
import useRules from '../Hooks/Sketch/UseRules';
import useRulesMarked from '../Hooks/Sketch/UseRulesMarked';

import CategoriesPanel from '../Components/Sketch/CategoriesPanel';
import SearchBar from '../Components/SearchBar';
import SketchActions from '../Components/Sketch/SketchActions';
import SketchTable from '../Components/Sketch/SketchTable';
import RulesPanel from '../Components/Sketch/RulesPanel';

import '../Styles/Sketch/Sketch.css';
import '../Styles/Errors.css';

const Sketch = () => {

    const { token } = useAuth();

    const { categories, uncategorizedCategory, globalCategories, userCategories, savedCategories, processingCategories, errorCategories, handleCreateCategory, handleDeleteCategory } = useCategories(token);
    const { categoriesMarked, categoriesReady, handleCategoriesSelected } = useCategoriesMarked(savedCategories);

    const { rules, processingRules, errorRules, errorRuleForm, handleCreateRule, handleUpdateRule, handleDeleteRule, handleReorderRules, handleRefreshRules, handleClearRuleFormError, handleSyncEnabledRules } = useRules(token);
    const { rulesMarked, rulesReady, rulesChanged, handleRulesSelected } = useRulesMarked(rules);

    const { fileInputRef, supportedBanks, imports, importData, processingImport, errorImport, 
            handleSelectImport, handleImport, handleFileSelected, handleRefreshImport, handleUpdateTransactionCategory, handleApplyManualRules, handleUndoManualRules, handleDeleteImport } = useImport(token);
    const { processingSave, errorSave, errorSaveRules, handleSave, handleSaveOnlyRules  } = useSave(token, categoriesMarked, rulesMarked, categoriesReady, rulesReady, handleSyncEnabledRules);

    const processing = processingCategories || processingRules || processingImport || processingSave;
    const canSave = categoriesReady && rulesReady && !processing;
    const canSaveRules = rulesReady && rulesChanged && !processing;
    const canApplyRules = !!importData && categoriesReady && rulesReady && !rulesChanged && rulesMarked.length > 0 && !processing;
    const canUndoRules = !!importData?.canUndoRules && !processing;
    const canDeleteImport = !!importData && !processing;

    const visibleCategoryIds = uncategorizedCategory ? [...categoriesMarked, uncategorizedCategory.id] : categoriesMarked;
    const ruleCategories = categories.filter((category) => category.id !== uncategorizedCategory?.id);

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
                <div className="workspace__imports">
                    <SearchBar />

                    <SketchTable
                        processing={processing || !categoriesReady}
                        categories={categories}
                        categoriesMarked={visibleCategoryIds}
                        importData={importData}
                        errorImport={errorImport}
                        handleUpdateTransactionCategory={handleUpdateTransactionCategory}
                    />
                </div>

                <div className="workspace__management">
                    <SketchActions
                        processing={processing}
                        supportedBanks={supportedBanks}
                        imports={imports}
                        selectedImportId={importData?.id}
                        fileInputRef={fileInputRef}
                        canSave={canSave}
                        canDeleteImport={canDeleteImport}
                        errorSave={errorSave}
                        handleSelectImport={handleSelectImport}
                        handleImport={handleImport}
                        handleFileSelected={handleFileSelected}
                        handleSave={handleSave}
                        handleDeleteImport={handleDeleteImport}
                    />

                    <RulesPanel
                        processing={processing || !rulesReady || !categoriesReady}
                        canSaveRules={canSaveRules}
                        canApplyRules={canApplyRules}
                        canUndoRules={canUndoRules}
                        errorRules={errorRules}
                        errorRuleForm={errorRuleForm}
                        errorSaveRules={errorSaveRules}
                        rules={rules}
                        rulesMarked={rulesMarked}
                        categories={ruleCategories}
                        handleRulesSelected={handleRulesSelected}
                        handleCreateRule={handleCreateRule}
                        handleUpdateRule={handleUpdateRule}
                        handleDeleteRule={handleDeleteRule}
                        handleReorderRules={handleReorderRules}
                        handleClearRuleFormError={handleClearRuleFormError}
                        handleSaveOnlyRules={handleSaveOnlyRules}
                        handleApplyManualRules={handleApplyManualRules}
                        handleUndoManualRules={handleUndoManualRules}
                    />
                </div>
            </div>
        </div>
    );
};

export default Sketch;