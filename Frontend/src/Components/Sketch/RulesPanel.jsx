import Rule from './Rule';
import RuleForm from './RuleForm';

import useRuleForm from '../../Hooks/Sketch/UseRuleForm';

import '../../Styles/Sketch/RulesPanel.css';

const RulesPanel = ({
    processing,
    canSaveRules,
    canApplyRules,
    canUndoRules,
    errorRules,
    errorRuleForm,
    errorSaveRules,
    rules,
    rulesMarked,
    categories,
    handleRulesSelected,
    handleCreateRule,
    handleUpdateRule,
    handleDeleteRule,
    handleReorderRules,
    handleClearRuleFormError,
    handleSaveOnlyRules,
    handleApplyManualRules,
    handleUndoManualRules
}) => {

    
    const { showRuleForm, editingRule, handleOpenCreateRule,  handleOpenEditRule, handleCloseRuleForm, handleSaveRule } = useRuleForm( handleCreateRule, handleUpdateRule, handleRulesSelected, handleClearRuleFormError );

    const handleMoveRule = (ruleId, direction) => {
        const ruleIds = rules.map(rule => rule.id);
        const index = ruleIds.indexOf(ruleId);
        const newIndex = index + direction;

        if (index === -1 || newIndex < 0 || newIndex >= ruleIds.length) return;

        [ruleIds[index], ruleIds[newIndex]] = [ruleIds[newIndex], ruleIds[index]];

        handleReorderRules(ruleIds);
    };

    return (
        <div className="workspace__rules">
            <div className="rules__header">
                <h2 className="rules__title">Reglas</h2>

                <button type="button" className="rules__addBtn" onClick={handleOpenCreateRule} disabled={processing}>
                    <i className="bi bi-plus"/>
                    <span>Añadir regla</span>
                </button>
            </div>

            <div className="rules__list">
                <div className="rules__columnHeaders">
                    <span>Condición</span>
                    <span>Categoría</span>
                    <span>Acciones</span>
                </div>
                {rules?.map((rule, index) => (
                    <Rule
                        key={rule.id}
                        rule={rule}
                        categoryName={categories.find(category => category.id === rule.categoryId)?.name}
                        isChecked={rulesMarked.includes(rule.id)}
                        isFirst={index === 0}
                        isLast={index === rules.length - 1}
                        processing={processing}
                        onMark={handleRulesSelected}
                        onMoveUp={(ruleId) => handleMoveRule(ruleId, -1)}
                        onMoveDown={(ruleId) => handleMoveRule(ruleId, 1)}
                        onEdit={handleOpenEditRule}
                        onDelete={(ruleId) => handleDeleteRule(ruleId, handleRulesSelected)}
                    />
                ))}
            </div>

            <div className="rules__actions">
                <button type="button" className="rules__applyBtn" onClick={handleApplyManualRules} disabled={!canApplyRules}>
                    Aplicar reglas
                </button>

                <button type="button" className="rules__undoBtn" onClick={handleUndoManualRules} disabled={!canUndoRules}>
                    Revertir reglas
                </button>

                <button type="button" className="rules__saveBtn" onClick={handleSaveOnlyRules} disabled={!canSaveRules}>
                    Guardar reglas
                </button>
            </div>

            {errorRules && (
                <p className="rules__error">{errorRules}</p>
            )}

            {errorSaveRules && (
                <p className="rules__error">{errorSaveRules}</p>
            )}

            {showRuleForm && (
                <RuleForm
                    processing={processing}
                    errorRuleForm={errorRuleForm}
                    rule={editingRule}
                    categories={categories}
                    onSave={handleSaveRule}
                    onClose={handleCloseRuleForm}
                />
            )}
        </div>
    );
};

export default RulesPanel;