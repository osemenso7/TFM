import { BASE_API_URL } from '../Config/ApiConfig';

const API_URL = `${BASE_API_URL}/rules`;

export const requestRules = async (token) => {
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
        throw new Error(data?.message || 'Error al obtener las reglas');
    }

    return data;
};

export const requestCreateRule = async (token, rule) => {
    const response = await fetch(`${API_URL}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
            targetMethod: 'POST',
            body: rule
        })
    });

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(data?.message || 'Error al crear la regla');
    }

    return data;
};

export const requestUpdateRule = async (token, ruleId, rule) => {
    const response = await fetch(`${API_URL}/${ruleId}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
            targetMethod: 'PUT',
            body: rule
        })
    });

    if (!response.ok) {
        const data = await response.json().catch(() => null);
        throw new Error(data?.message || 'Error al actualizar la regla');
    }
};

export const requestDeleteRule = async (token, ruleId) => {
    const response = await fetch(`${API_URL}/${ruleId}`, {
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
        throw new Error(data?.message || 'Error al eliminar la regla');
    }
};

export const requestReorderRules = async (token, ruleIds) => {
    const response = await fetch(`${API_URL}/order`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
            targetMethod: 'PUT',
            body: {
                ruleIds: ruleIds
            }
        })
    });

    if (!response.ok) {
        const data = await response.json().catch(() => null);
        throw new Error(data?.message || 'Error al reordenar las reglas');
    }
};

export const saveEnabledRules = async (token, ruleIds) => {
    const response = await fetch(`${API_URL}/enabled`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
            targetMethod: 'PUT',
            body: {
                ruleIds: ruleIds
            }
        })
    });

    if (!response.ok) {
        const data = await response.json().catch(() => null);
        throw new Error(data?.message || 'Error al guardar las reglas habilitadas');
    }
};