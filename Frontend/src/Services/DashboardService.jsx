import { BASE_API_URL } from '../Config/ApiConfig';

const API_URL = `${BASE_API_URL}/dashboard`;

export const requestSelectedImports = async (token) => {
    const response = await fetch(`${API_URL}/imports`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({ targetMethod: 'GET' })
    });

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(data?.message || 'Error al obtener las importaciones seleccionadas');
    }

    return data;
};

export const requestSaveSelectedImports = async (token, importIds) => {
    const response = await fetch(`${API_URL}/imports`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
            targetMethod: 'PUT',
            body: {
                importIds
            }
        })
    });

    if (!response.ok) {
        const data = await response.json().catch(() => null);
        throw new Error(data?.message || 'Error al guardar las importaciones seleccionadas');
    }
};