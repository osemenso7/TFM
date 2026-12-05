import { useContext, useEffect } from 'react';
import { CategoriesContext } from '../Context/CategoriesContext';

const useCategoriesMarked = (savedCategories) => {
    const context = useContext(CategoriesContext);

    if (!context) {
        throw new Error('useCategoriesMarked debe utilizarse dentro de CategoriesProvider');
    }

    const { categoriesMarked, setCategoriesMarked } = context;

    useEffect(() => {
        if (savedCategories === null) return;

        setCategoriesMarked((currentCategoriesMarked) => {
            if (currentCategoriesMarked === null) {
                return savedCategories;
            }

            return currentCategoriesMarked;
        });
    }, [savedCategories, setCategoriesMarked]);

    const handleCategoriesSelected = (categoryId, isChecked) => {
        setCategoriesMarked((currentCategoriesMarked) =>
            isChecked
                ? [...(currentCategoriesMarked ?? []), categoryId]
                : (currentCategoriesMarked ?? []).filter((id) => id !== categoryId)
        );
    };

    const categoriesReady = savedCategories !== null && categoriesMarked !== null;

    return { categoriesMarked: categoriesMarked ?? [], categoriesReady, handleCategoriesSelected };
};

export default useCategoriesMarked;