import { useState } from 'react';
import { saveSelectedCategories } from '../Services/CategoriesService';
import { saveEnabledRules } from '../Services/RulesService';

const useSave = (token, categoriesMarked, rulesMarked, categoriesReady, rulesReady) => {

    const [processingSave, setProcessingSave] = useState(false);
    const [errorSave, setErrorSave] = useState('');

    const handleSave = async () => {
        if (processingSave) return;

        if (!categoriesReady || !rulesReady) {
            return;
        }

        setErrorSave('');
        setProcessingSave(true);

        try {
            await handleSaveCategories();
            await handleSaveRules();

            // Pending: Save Import para dashboard
        } catch (error) {
            setErrorSave(error.message || 'Error al guardar los cambios');
        } finally {
            setProcessingSave(false);
        }
    };

    const handleSaveCategories = async () => {
        await saveSelectedCategories(token, categoriesMarked);
    };

    const handleSaveRules = async () => {
        await saveEnabledRules(token, rulesMarked);
    };

    return { processingSave, errorSave, handleSave };
};

export default useSave;