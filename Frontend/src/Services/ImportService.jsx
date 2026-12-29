import { BASE_API_URL } from '../Config/ApiConfig';

const API_URL = `${BASE_API_URL}/imports`;

export const requestImportFile  = async (file, bank, token) => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('bank', bank);

    const response = await fetch(`${API_URL}`, {
        method: 'POST',
        headers: {
            'Authorization': `Bearer ${token}`,
            'Target-Method': 'POST'
        },
        body: formData
    });

    if (!response.ok) {
        const data = await response.json().catch(() => null);
        throw new Error(data?.message || 'Error al importar el archivo CSV');
    }
    
    return await response.json();
};

export const requestAllImports = async (token) => {
    const response = await fetch(`${API_URL}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({ targetMethod: 'GET' })
    });

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(data?.message || 'Error al obtener las importaciones');
    }

    return data;
};

export const requestLatestImport = async (token) => {

    const response = await fetch(`${API_URL}/latest`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({ targetMethod: 'GET' })
    });

    if (response.status === 204) {
        return null;
    }

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(data?.message || 'Error al obtener la última importación');
    }

    return data;
};

export const requestImport = async (token, importId) => {
    const response = await fetch(`${API_URL}/${importId}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({ targetMethod: 'GET' })
    });

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(data?.message || 'Error al obtener la importación');
    }

    return data;
};

export const requestUpdateTransactionCategory = async (token, transactionId, categoryId) => {
    const response = await fetch(
        `${API_URL}/transactions/${transactionId}/category`,
        {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify({
                targetMethod: 'PATCH',
                body: {
                    categoryId
                }
            })
        }
    );

    if (!response.ok) {
        const data = await response.json().catch(() => null);
        throw new Error(data?.message || 'Error al actualizar la categoría');
    }
};

export const requestApplyManualRules = async (token, importId) => {
    const response = await fetch(`${API_URL}/${importId}/rules/apply`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({ targetMethod: 'POST' })
    });

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(data?.message || 'Error al aplicar las reglas');
    }

    return data;
};

export const requestUndoManualRules = async (token, importId) => {
    const response = await fetch(`${API_URL}/${importId}/rules/undo`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({ targetMethod: 'POST' })
    });

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(data?.message || 'Error al revertir los cambios');
    }

    return data;
};

export const requestDeleteImport = async (token, importId) => {
    const response = await fetch(`${API_URL}/${importId}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({ targetMethod: 'DELETE' })
    });

    if (!response.ok) {
        const data = await response.json().catch(() => null);
        throw new Error(data?.message || 'Error al eliminar la importación');
    }
};