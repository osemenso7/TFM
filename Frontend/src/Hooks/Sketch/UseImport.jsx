import { useContext, useEffect, useRef, useState } from 'react';
import { requestImportFile, requestAllImports, requestLatestImport, requestImport, requestUpdateTransactionCategory, requestApplyManualRules, requestUndoManualRules, requestDeleteImport } from '../../Services/ImportService';
import { ImportContext } from '../../Context/ImportContext';
import useTemporaryMessage from '../UseTemporaryMessage';

const SUPPORTED_BANKS = [
    { id: 'CAIXABANK', name: 'CaixaBank' },
    { id: 'SABADELL', name: 'Sabadell' }
]

const useImport = (token) => {

    const context = useContext(ImportContext);

    if (!context) {
        throw new Error('useImport debe utilizarse dentro de ImportProvider');
    }

    const fileInputRef = useRef(null);
    const selectedBankRef = useRef(null);

    const { imports, setImports, importData, setImportData, setExpandedCategories } = context;

    const [processingImport, setProcessingImport] = useState(false);
    const [errorImport, setErrorImport] = useTemporaryMessage();

    useEffect(() => {
        if (!token || (imports !== undefined && importData !== undefined)) return;

        let cancelled = false;

        const loadImports = async () => {
            setErrorImport('');
            setProcessingImport(true);

            try {
                const [importsData, latestImport] = await Promise.all([
                    requestAllImports(token),
                    requestLatestImport(token)
                ]);

                if (cancelled) return;

                setImports(importsData);
                setImportData(latestImport);
            } catch (error) {
                if (!cancelled) {
                    setErrorImport(error.message);
                }
            } finally {
                if (!cancelled) {
                    setProcessingImport(false);
                }
            }
        };

        loadImports();

        return () => {
            cancelled = true;
        };

    }, [token, imports, importData, setImports, setImportData, setErrorImport]);

    const handleSelectImport = async (importId) => {
        if (importId === importData?.id) return;

        setErrorImport('');
        setProcessingImport(true);

        try {
            const data = await requestImport(token, importId);
            setImportData(data);
            setExpandedCategories([]);
        } catch (error) {
            setErrorImport(error.message);
        } finally {
            setProcessingImport(false);
        }
    };

    const handleImport = (bank) => {
        selectedBankRef.current = bank;
        fileInputRef.current.click();
    };

    const handleFileSelected = async (event) => {
        const file = event.target.files?.[0];
        const bank = selectedBankRef.current;

        if (!file || !bank) return;

        setErrorImport('');
        setProcessingImport(true);

        try {
            const data = await requestImportFile(file, bank, token);
            setImportData(data);
            setExpandedCategories([]);

            const importsData = await requestAllImports(token);
            setImports(importsData);

            setErrorImport(data.warning ?? '');
        } catch (error) {
            setErrorImport(error.message || 'Archivo no válido');
        } finally {
            setProcessingImport(false);
            selectedBankRef.current = null;
            event.target.value = '';
        }
    };

    const handleRefreshImport = async () => {
        if (!importData) return;

        const data = await requestImport(token, importData.id);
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

    const handleDeleteImport = async () => {
        if (!importData) return;

        if (!window.confirm(`¿Eliminar la importación "${importData.filename}" y todos sus movimientos?`)) return;

        setErrorImport('');
        setProcessingImport(true);

        try {
            await requestDeleteImport(token, importData.id);

            setImportData(null);
            setExpandedCategories([]);
            setImports((currentImports) => currentImports.filter((importFile) => importFile.id !== importData.id));

            const [importsData, latestImport] = await Promise.all([
                requestAllImports(token),
                requestLatestImport(token)
            ]);

            setImports(importsData);
            setImportData(latestImport);
        } catch (error) {
            setErrorImport(error.message);
        } finally {
            setProcessingImport(false);
        }
    };

    return { 
        fileInputRef,
        supportedBanks: SUPPORTED_BANKS,
        imports: imports ?? [],
        importData,
        processingImport,
        errorImport,
        handleSelectImport,
        handleImport,
        handleFileSelected,
        handleRefreshImport,
        handleUpdateTransactionCategory,
        handleApplyManualRules,
        handleUndoManualRules,
        handleDeleteImport
    };
};

export default useImport;