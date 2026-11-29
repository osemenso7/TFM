const API_URL = 'http://localhost:8081/finantialweb';

export const requestImportCsv = async (file, token) => {
    const formData = new FormData();
    formData.append('file', file);

    const response = await fetch(`${API_URL}/imports`, {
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

    const response = await fetch(`${API_URL}/imports`, {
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