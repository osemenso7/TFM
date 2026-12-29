import { BASE_API_URL } from '../Config/ApiConfig';

const API_URL = `${BASE_API_URL}/categories`;

export const requestCategories = async (token) => {
    const response = await fetch(`${API_URL}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
            targetMethod: 'GET'
        })
    });

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(data?.message || 'Error al obtener las categorías');
    }

    return data;
};

export const requestSavedCategories = async (token) => {
    const response = await fetch(`${API_URL}/selected`,
        {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({
                targetMethod: 'GET'
            })
        }
    );

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(data?.message || 'Error al obtener las categorías');
    }

    return data;
};

export const saveSelectedCategories = async (token, categoryIds) => {
    const response = await fetch(`${API_URL}`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": `Bearer ${token}`
        },
        body: JSON.stringify({
            targetMethod: "PUT",
            body: {
                categoryIds: categoryIds
            }
        })
    });

    if (!response.ok) {
        const data = await response.json().catch(() => null);
        throw new Error(data?.message || "Error al guardar las categorías");
    }
};

export const requestCreateCategory = async (token, name) => {
    const response = await fetch(`${API_URL}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
            targetMethod: 'POST',
            body: {
                name: name
            }
        })
    });

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(data?.message || 'Error al crear la categoría');
    }

    return data;
};

export const requestDeleteCategory = async (token, categoryId) => {
    const response = await fetch(`${API_URL}/${categoryId}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
            targetMethod: 'DELETE'
        })
    });

    if (!response.ok) {
        const data = await response.json().catch(() => null);
        throw new Error(data?.message || 'Error al eliminar la categoría');
    }
};