import { useContext, useState } from 'react';

import { CategoriesContext } from '../../Context/CategoriesContext';
import { saveSelectedCategories } from '../../Services/CategoriesService';
import { saveEnabledRules } from '../../Services/RulesService';

import useTemporaryMessage from '../UseTemporaryMessage';

const useSave = (token, categoriesMarked, rulesMarked, categoriesReady, rulesReady, handleSyncEnabledRules) => {

    const context = useContext(CategoriesContext);

    if (!context) {
        throw new Error('useSave debe utilizarse dentro de CategoriesProvider');
    }

    const { setSavedCategories } = context;

    const [processingSave, setProcessingSave] = useState(false);
    const [errorSave, setErrorSave] = useTemporaryMessage();
    const [errorSaveRules, setErrorSaveRules] = useTemporaryMessage();

    const handleSave = async () => {
        if (processingSave || !categoriesReady || !rulesReady) {
            return;
        }

        setErrorSave('');
        setProcessingSave(true);

        try {
            await handleSaveCategories();
            await handleSaveRules();
        } catch (error) {
            setErrorSave(error.message || 'Error al guardar los cambios');
        } finally {
            setProcessingSave(false);
        }
    };

    const handleSaveOnlyRules = async () => {
        if (processingSave || !rulesReady) {
            return;
        }

        setErrorSaveRules('');
        setProcessingSave(true);

        try {
            await handleSaveRules();
        } catch (error) {
            setErrorSaveRules(error.message || 'Error al guardar las reglas');
        } finally {
            setProcessingSave(false);
        }
    };

    const handleSaveCategories = async () => {
        await saveSelectedCategories(token, categoriesMarked);
        setSavedCategories([...categoriesMarked]);
    };

    const handleSaveRules = async () => {
        await saveEnabledRules(token, rulesMarked);
        handleSyncEnabledRules(rulesMarked);
    };

    return { processingSave, errorSave, errorSaveRules, handleSave, handleSaveOnlyRules };
};

export default useSave;