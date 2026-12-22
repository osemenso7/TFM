import { useEffect, useState } from 'react';
import { requestCategories, requestSavedCategories, requestCreateCategory, requestDeleteCategory } from '../Services/CategoriesService';
import useTemporaryMessage from './UseTemporaryMessage';

const useCategories = (token) => {
    const [categories, setCategories] = useState([]);
    const [savedCategories, setSavedCategories] = useState(null);
    const [processingCategories, setProcessingCategories] = useState(false);
    const [errorCategories, setErrorCategories] = useTemporaryMessage();

    useEffect(() => {
        if (!token) return;

        const loadCategories = async () => {
            setErrorCategories('');
            setProcessingCategories(true);

            try {
                const categories = await requestCategories(token);
                const savedCategoriesIds = await requestSavedCategories(token);

                setCategories(categories);
                setSavedCategories(savedCategoriesIds);
            } catch (error) {
                setErrorCategories(error.message);
            } finally {
                setProcessingCategories(false);
            }
        };

        loadCategories();
    }, [token]);

    const handleCreateCategory = async (event, handleCategoriesSelected) => {
        event.preventDefault();
        setErrorCategories('');
        setProcessingCategories(true);

        const form = event.currentTarget;
        const formData = new FormData(form);
        const categoryName = formData.get('categoryName');

        try {
            const category = await requestCreateCategory(token, categoryName);

            handleCategoriesSelected(category.id, true);

            setCategories((currentCategories) => [
                ...currentCategories,
                category
            ]);

            form.reset();
        } catch (error) {
            setErrorCategories(error.message);
        } finally {
            setProcessingCategories(false);
        }
    };

    const handleDeleteCategory = async (categoryId, handleCategoriesSelected, handleRefreshImport, handleRefreshRules) => {
        if (!window.confirm('¿Eliminar esta categoría? Se eliminarán las reglas asociadas.')) return;
        
        setErrorCategories('');
        setProcessingCategories(true);

        try {
            await requestDeleteCategory(token, categoryId);

            setCategories((currentCategories) =>
                currentCategories.filter((category) => category.id !== categoryId)
            );

            handleCategoriesSelected(categoryId, false);

            await Promise.all([
                handleRefreshImport(),
                handleRefreshRules()
            ]);
        } catch (error) {
            setErrorCategories(error.message);
        } finally {
            setProcessingCategories(false);
        }
    };

    const uncategorizedCategory = categories.find((category) => category.isGlobal && category.name === 'Sin categorizar');
    const globalCategories = categories.filter((category) => category.isGlobal && category.id !== uncategorizedCategory?.id);
    const userCategories = categories.filter((category) => !category.isGlobal);

    return { 
        categories,
        uncategorizedCategory,
        globalCategories,
        userCategories,
        savedCategories,
        processingCategories,
        errorCategories,
        handleCreateCategory,
        handleDeleteCategory
    };
};

export default useCategories;