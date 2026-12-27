import { useEffect, useState } from 'react';
import { requestRules, requestCreateRule, requestUpdateRule, requestDeleteRule, requestReorderRules } from '../../Services/RulesService';
import useTemporaryMessage from '../UseTemporaryMessage';

const useRules = (token) => {

    const [rules, setRules] = useState(null);
    const [processingRules, setProcessingRules] = useState(false);
    const [errorRules, setErrorRules] = useTemporaryMessage();
    const [errorRuleForm, setErrorRuleForm] = useTemporaryMessage();

    useEffect(() => {
        if (!token) return;

        setErrorRules('');
        setProcessingRules(true);

        const loadRules = async () => {
            try {
                const rules = await requestRules(token);
                setRules(rules);
            } catch (error) {
                setErrorRules(error.message);
            } finally {
                setProcessingRules(false);
            }
        };

        loadRules();
    }, [token]);

    const handleRefreshRules = async () => {
        const rules = await requestRules(token);
        setRules(rules);
    };

    const handleCreateRule = async (rule, handleRulesSelected) => {
        setErrorRuleForm('');
        setProcessingRules(true);

        try {
            const createdRule = await requestCreateRule(token, rule);
            handleRulesSelected(createdRule.id, createdRule.enabled);
            setRules((currentRules) => [...currentRules, createdRule]);

            return true;
        } catch (error) {
            setErrorRuleForm(error.message);

            return false;
        } finally {
            setProcessingRules(false);
        }
    };

    const handleUpdateRule = async (ruleId, rule) => {
        setErrorRuleForm('');
        setProcessingRules(true);

        try {
            await requestUpdateRule(token, ruleId, rule);
            await handleRefreshRules();

            return true;
        } catch (error) {
            setErrorRuleForm(error.message);

            return false;
        } finally {
            setProcessingRules(false);
        }
    };

    const handleDeleteRule = async (ruleId, handleRulesSelected) => {
        if (!window.confirm('¿Eliminar esta regla?')) return;

        setErrorRules('');
        setProcessingRules(true);

        try {
            await requestDeleteRule(token, ruleId);

            setRules((currentRules) => currentRules.filter(
                (rule) => rule.id !== ruleId
            ));

            handleRulesSelected(ruleId, false);
        } catch (error) {
            setErrorRules(error.message);
        } finally {
            setProcessingRules(false);
        }
    };

    const handleReorderRules = async (ruleIds) => {
        setErrorRules('');
        setProcessingRules(true);

        try {
            await requestReorderRules(token, ruleIds);
            await handleRefreshRules();
        } catch (error) {
            setErrorRules(error.message);
        } finally {
            setProcessingRules(false);
        }
    };

    const handleClearRuleFormError = () => {
        setErrorRuleForm('');
    };

    const handleSyncEnabledRules = (ruleIds) => {
        setRules((currentRules) =>
            currentRules.map(rule => ({
                ...rule,
                enabled: ruleIds.includes(rule.id)
            }))
        );
    };

    return { rules, processingRules, errorRules, errorRuleForm, handleRefreshRules, handleCreateRule, handleUpdateRule, handleDeleteRule, handleReorderRules, handleClearRuleFormError, handleSyncEnabledRules };
};

export default useRules;