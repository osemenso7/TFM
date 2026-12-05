import { useEffect, useState } from 'react';
import { requestRules, requestCreateRule, requestUpdateRule, requestDeleteRule, requestReorderRules } from '../Services/RulesService';

const useRules = (token, setProcessing, setError) => {

    const [rules, setRules] = useState(null);

    useEffect(() => {
        if (!token) return;

        setError('');
        setProcessing(true);

        const loadRules = async () => {
            try {
                const rules = await requestRules(token);
                setRules(rules);
            } catch (error) {
                setError(error.message);
            } finally {
                setProcessing(false);
            }
        };

        loadRules();
    }, [token, setProcessing, setError]);

    const handleRefreshRules = async () => {
        const rules = await requestRules(token);
        setRules(rules);
    };

    const handleCreateRule = async (rule, handleRulesSelected) => {
        setError('');
        setProcessing(true);

        try {
            const createdRule = await requestCreateRule(token, rule);
            handleRulesSelected(createdRule.id, createdRule.enabled);
            setRules((currentRules) => [...currentRules, createdRule]);

            return true;
        } catch (error) {
            setError(error.message);

            return false;
        } finally {
            setProcessing(false);
        }
    };

    const handleUpdateRule = async (ruleId, rule) => {
        setError('');
        setProcessing(true);

        try {
            await requestUpdateRule(token, ruleId, rule);
            await handleRefreshRules();

            return true;
        } catch (error) {
            setError(error.message);

            return false;
        } finally {
            setProcessing(false);
        }
    };

    const handleDeleteRule = async (ruleId, handleRulesSelected) => {
        if (!window.confirm('¿Eliminar esta regla?')) return;

        setError('');
        setProcessing(true);

        try {
            await requestDeleteRule(token, ruleId);

            setRules((currentRules) => currentRules.filter(
                (rule) => rule.id !== ruleId
            ));

            handleRulesSelected(ruleId, false);
        } catch (error) {
            setError(error.message);
        } finally {
            setProcessing(false);
        }
    };

    const handleReorderRules = async (ruleIds) => {
        setError('');
        setProcessing(true);

        try {
            await requestReorderRules(token, ruleIds);
            await handleRefreshRules();
        } catch (error) {
            setError(error.message);
        } finally {
            setProcessing(false);
        }
    };

    return { rules, handleRefreshRules, handleCreateRule, handleUpdateRule, handleDeleteRule, handleReorderRules };
};

export default useRules;