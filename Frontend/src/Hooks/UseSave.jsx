import { saveSelectedCategories } from '../Services/CategoriesService';

const useSave = (token, categoriesMarked, setProcessing, setError) => {

    const handleSave = async () => {
        setError('');
        setProcessing(true);

        try {
            await handleSaveCategories();

            // Pending: Save Import para dashboard
        } catch (error) {
            setError(error.message || 'Save error');
        } finally {
            setProcessing(false);
        }
    };

    const handleSaveCategories = async () => {
        await saveSelectedCategories(token, categoriesMarked);
    };

    return { handleSave };
};

export default useSave;