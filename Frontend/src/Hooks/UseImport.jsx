import { useContext, useEffect, useRef } from 'react';
import { requestImportCsv, requestLatestImport, requestUpdateTransactionCategory } from '../Services/ImportService';
import { ImportContext } from '../Context/ImportContext';

const useImport = (token, setProcessing, setError) => {

    const context = useContext(ImportContext);

    if (!context) {
        throw new Error('useImport debe utilizarse dentro de ImportProvider');
    }

    const fileInputRef = useRef(null);
    const { importData, setImportData, setExpandedCategories } = context;

    useEffect(() => {

        if (importData !== undefined) return;

        const loadLatestImport = async () => {
            setError('');
            setProcessing(true);

            try {
                const data = await requestLatestImport(token);
                setImportData(data);
            } catch (error) {
                setError(error.message);
            } finally {
                setProcessing(false);
            }
        };

        loadLatestImport();

    }, [token, importData, setImportData, setProcessing, setError]);

    const handleImport = () => {
        fileInputRef.current.click();
    };

    const handleFileSelected = async (event) => {
        setError('');
        setProcessing(true);

        const file = event.target.files?.[0];

        if (!file) {
            setProcessing(false);
            return;
        }

        try {
            const data = await requestImportCsv(file, token);
            setImportData(data);
            setExpandedCategories([]);
        } catch (error) {
            setError(error.message || 'Archivo no válido');
        } finally {
            setProcessing(false);
            event.target.value = '';
        }
    };

    const handleRefreshImport = async () => {
        const data = await requestLatestImport(token);
        setImportData(data);
    };

    const handleUpdateTransactionCategory = async (transactionId, categoryId) => {
        setError('');
        setProcessing(true);

        try {
            await requestUpdateTransactionCategory(token, transactionId, categoryId);
            await handleRefreshImport();
        } catch (error) {
            setError(error.message);
        } finally {
            setProcessing(false);
        }
    };

    return { fileInputRef, importData, handleImport, handleFileSelected, handleRefreshImport, handleUpdateTransactionCategory };
};

export default useImport;