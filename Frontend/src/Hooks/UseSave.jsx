import { saveSelectedCategories } from '../Services/CategoriesService';
import { saveEnabledRules } from '../Services/RulesService';

const useSave = (token, categoriesMarked, rulesMarked, setProcessing, setError) => {

    const handleSave = async () => {
        setError('');
        setProcessing(true);

        try {
            await handleSaveCategories();
            await handleSaveRules();

            // Pending: Save Import para dashboard
        } catch (error) {
            setError(error.message || 'Error al guardar los cambios');
        } finally {
            setProcessing(false);
        }
    };

    const handleSaveCategories = async () => {
        await saveSelectedCategories(token, categoriesMarked);
    };

    const handleSaveRules = async () => {
        await saveEnabledRules(token, rulesMarked);
    };

    return { handleSave };
};

export default useSave;