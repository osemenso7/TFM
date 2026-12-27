import { createContext, useState } from 'react';

export const CategoriesContext = createContext();

export const CategoriesProvider = ({ children }) => {

    const [categories, setCategories] = useState(null);
    const [savedCategories, setSavedCategories] = useState(null);
    const [categoriesMarked, setCategoriesMarked] = useState(null);

    const categoriesContextValue = {
        categories,
        setCategories,
        savedCategories,
        setSavedCategories,
        categoriesMarked,
        setCategoriesMarked
    };

    return (
        <CategoriesContext.Provider value={categoriesContextValue}>
            {children}
        </CategoriesContext.Provider>
    );
};