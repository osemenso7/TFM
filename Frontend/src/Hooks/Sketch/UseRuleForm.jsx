import { useState } from 'react';

const useRuleForm = ( handleCreateRule, handleUpdateRule, handleRulesSelected, handleClearRuleFormError ) => {

    const [showRuleForm, setShowRuleForm] = useState(false);
    const [editingRule, setEditingRule] = useState(null);

    const handleOpenCreateRule = () => {
        handleClearRuleFormError();
        setEditingRule(null);
        setShowRuleForm(true);
    };

    const handleOpenEditRule = (rule) => {
        handleClearRuleFormError();
        setEditingRule(rule);
        setShowRuleForm(true);
    };

    const handleCloseRuleForm = () => {
        handleClearRuleFormError();
        setShowRuleForm(false);
        setEditingRule(null);
    };

    const handleSaveRule = async (ruleData) => {
        if (editingRule) {
            return await handleUpdateRule(editingRule.id, ruleData);
        }

        return await handleCreateRule(ruleData, handleRulesSelected);
    };

    return {
        showRuleForm,
        editingRule,
        handleOpenCreateRule,
        handleOpenEditRule,
        handleCloseRuleForm,
        handleSaveRule
    };
};

export default useRuleForm;