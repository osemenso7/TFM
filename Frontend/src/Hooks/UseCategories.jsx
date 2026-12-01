import { useEffect, useState } from 'react';
import { requestCategories, requestSavedCategories, requestCreateCategory, requestDeleteCategory } from '../Services/CategoriesService';

const useCategories = (token, setProcessing, setError) => {
    const [categories, setCategories] = useState([]);
    const [creatingCategory, setCreatingCategory] = useState(false);
    const [savedCategories, setSavedCategories] = useState(null);

    useEffect(() => {
        if (!token) return;

        const loadCategories = async () => {
            try {
                const categories = await requestCategories(token);
                const savedCategoriesIds = await requestSavedCategories(token);

                setCategories(categories);
                setSavedCategories(savedCategoriesIds);
            } catch (error) {
                setError(error.message);
            }
        };

        loadCategories();
    }, [token]);

    const handleCreateCategory = async (event, handleCategoriesSelected) => {
        event.preventDefault();
        setError('');
        setProcessing(true);

        const formData = new FormData(event.currentTarget);
        const categoryName = formData.get('categoryName');

        try {
            const category = await requestCreateCategory(token, categoryName);

            handleCategoriesSelected(category.id, true);

            setCategories((currentCategories) => [
                ...currentCategories,
                category
            ]);

            setCreatingCategory(false);
        } catch (error) {
            setError(error.message);
        } finally {
            setProcessing(false);
        }
    };

    const handleDeleteCategory = async (categoryId, handleCategoriesSelected, handleRefreshImport) => {
        if (!window.confirm('¿Eliminar esta categoría?')) return;
        
        setError('');
        setProcessing(true);

        try {
            await requestDeleteCategory(token, categoryId);

            setCategories((currentCategories) =>
                currentCategories.filter((category) => category.id !== categoryId)
            );

            handleCategoriesSelected(categoryId, false);

            await handleRefreshImport();
        } catch (error) {
            setError(error.message);
        } finally {
            setProcessing(false);
        }
    };

    const handleToggleCreateCategory = () => {
        setCreatingCategory((current) => !current);
    };

    const globalCategories = categories.filter((category) => category.isGlobal);
    const userCategories = categories.filter((category) => !category.isGlobal);

    return { 
        categories,
        globalCategories,
        userCategories,
        savedCategories,
        creatingCategory,
        handleToggleCreateCategory,
        handleCreateCategory,
        handleDeleteCategory
    };
};

export default useCategories;