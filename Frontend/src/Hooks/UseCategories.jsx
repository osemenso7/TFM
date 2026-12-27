import { useContext, useEffect, useState } from 'react';

import { CategoriesContext } from '../Context/CategoriesContext';
import { requestCategories, requestSavedCategories, requestCreateCategory, requestDeleteCategory } from '../Services/CategoriesService';

import useTemporaryMessage from './UseTemporaryMessage';

const useCategories = (token) => {
    
    const context = useContext(CategoriesContext);

    if (!context) {
        throw new Error('useCategories debe utilizarse dentro de CategoriesProvider');
    }

    const { categories, setCategories, savedCategories, setSavedCategories } = context;

    const [processingCategories, setProcessingCategories] = useState(false);
    const [errorCategories, setErrorCategories] = useTemporaryMessage();

    useEffect(() => {
        if (!token || (categories !== null && savedCategories !== null)) return;

        let cancelled = false;

        const loadCategories = async () => {
            setErrorCategories('');
            setProcessingCategories(true);

            try {
                const [categoriesData, savedCategoriesIds] = await Promise.all([
                    requestCategories(token),
                    requestSavedCategories(token)
                ]);

                if (cancelled) return;

                setCategories(categoriesData);
                setSavedCategories(savedCategoriesIds);
            } catch (error) {
                 if (!cancelled) {
                    setErrorCategories(error.message);
                }
            } finally {
                if (!cancelled) {
                    setProcessingCategories(false);
                }
            }
        };

        loadCategories();

        return () => {
            cancelled = true;
        };
    }, [token, categories, savedCategories, setCategories, setSavedCategories, setErrorCategories]);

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

            setSavedCategories((currentSavedCategories) =>
                currentSavedCategories.filter(id => id !== categoryId)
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

    const availableCategories = categories ?? [];
    const uncategorizedCategory = availableCategories.find(category => category.isGlobal && category.name === 'Sin categorizar');
    const globalCategories = availableCategories.filter(category => category.isGlobal && category.id !== uncategorizedCategory?.id);
    const userCategories = availableCategories.filter(category => !category.isGlobal);

    return {
        categories: availableCategories,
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