import { useContext, useEffect, useRef, useState } from 'react';
import { requestImportCsv, requestLatestImport, requestUpdateTransactionCategory, requestApplyManualRules, requestUndoManualRules } from '../Services/ImportService';
import { ImportContext } from '../Context/ImportContext';
import useTemporaryMessage from './UseTemporaryMessage';

const useImport = (token) => {

    const context = useContext(ImportContext);

    if (!context) {
        throw new Error('useImport debe utilizarse dentro de ImportProvider');
    }

    const fileInputRef = useRef(null);
    const { importData, setImportData, setExpandedCategories } = context;
    const [processingImport, setProcessingImport] = useState(false);
    const [errorImport, setErrorImport] = useTemporaryMessage();

    useEffect(() => {

        if (importData !== undefined) return;

        const loadLatestImport = async () => {
            setErrorImport('');
            setProcessingImport(true);

            try {
                const data = await requestLatestImport(token);
                setImportData(data);
            } catch (error) {
                setErrorImport(error.message);
            } finally {
                setProcessingImport(false);
            }
        };

        loadLatestImport();

    }, [token, importData, setImportData]);

    const handleImport = () => {
        fileInputRef.current.click();
    };

    const handleFileSelected = async (event) => {
        setErrorImport('');
        setProcessingImport(true);

        const file = event.target.files?.[0];

        if (!file) {
            setProcessingImport(false);
            return;
        }

        try {
            const data = await requestImportCsv(file, token);
            setImportData(data);
            setExpandedCategories([]);
            setErrorImport(data.warning ?? '');
        } catch (error) {
            setErrorImport(error.message || 'Archivo no válido');
        } finally {
            setProcessingImport(false);
            event.target.value = '';
        }
    };

    const handleRefreshImport = async () => {
        const data = await requestLatestImport(token);
        setImportData(data);
    };

    const handleUpdateTransactionCategory = async (transactionId, categoryId) => {
        setErrorImport('');
        setProcessingImport(true);

        try {
            await requestUpdateTransactionCategory(token, transactionId, categoryId);
            await handleRefreshImport();
        } catch (error) {
            setErrorImport(error.message);
        } finally {
            setProcessingImport(false);
        }
    };

    const handleApplyManualRules = async () => {
        setErrorImport('');
        setProcessingImport(true);

        try {
            const data = await requestApplyManualRules(token, importData.id);
            setImportData(data);
        } catch (error) {
            setErrorImport(error.message);
        } finally {
            setProcessingImport(false);
        }
    };

    const handleUndoManualRules = async () => {
        setErrorImport('');
        setProcessingImport(true);

        try {
            const data = await requestUndoManualRules(token, importData.id);
            setImportData(data);
        } catch (error) {
            setErrorImport(error.message);
        } finally {
            setProcessingImport(false);
        }
    };

    return { 
        fileInputRef,
        importData,
        processingImport,
        errorImport,
        handleImport,
        handleFileSelected,
        handleRefreshImport,
        handleUpdateTransactionCategory,
        handleApplyManualRules,
        handleUndoManualRules
    };
};

export default useImport;