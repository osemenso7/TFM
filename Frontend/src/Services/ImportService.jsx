const API_URL = 'http://localhost:8081/finantialweb/imports';

export const requestImportCsv = async (file, token) => {
    const formData = new FormData();
    formData.append('file', file);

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

export const requestLatestImport = async (token) => {

    const response = await fetch(`${API_URL}`, {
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