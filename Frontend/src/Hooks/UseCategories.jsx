import { useEffect, useState } from 'react';
import { requestCategories, requestSavedCategories } from '../Services/CategoriesService';

const useCategories = (token) => {
    const [categories, setCategories] = useState([]);
    const [savedCategories, setSavedCategories] = useState(null);
    const [categoriesError, setCategoriesError] = useState('');

    useEffect(() => {
        if (!token) return;

        const loadCategories = async () => {
            try {
                const categories = await requestCategories(token);
                const savedCategoriesIds = await requestSavedCategories(token);

                setCategories(categories);
                setSavedCategories(savedCategoriesIds);
            } catch (error) {
                setCategoriesError(error.message);
            }
        };

        loadCategories();
    }, [token]);

    return { categories, savedCategories, categoriesError };
};

export default useCategories;