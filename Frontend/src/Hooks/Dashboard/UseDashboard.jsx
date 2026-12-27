import { useContext, useEffect, useRef, useState } from 'react';
import { DashboardContext } from '../../Context/DashboardContext';
import { ImportContext } from '../../Context/ImportContext';
import { requestSelectedImports, requestSaveSelectedImports } from '../../Services/DashboardService';
import { requestAllImports, requestImport } from '../../Services/ImportService';

import useTemporaryMessage from '../UseTemporaryMessage';

const MAX_SELECTED_IMPORTS = 12;

const useDashboard = (token) => {

    const dashboardContext = useContext(DashboardContext);
    const importContext = useContext(ImportContext);

    if (!dashboardContext) {
        throw new Error('useDashboard debe utilizarse dentro de DashboardProvider');
    }

    if (!importContext) {
        throw new Error('useDashboard debe utilizarse dentro de ImportProvider');
    }

    const { selectedImports, setSelectedImports, individualImport, setIndividualImport, setExpandedCategories } = dashboardContext;
    const { imports, setImports } = importContext;

    const [processingDashboard, setProcessingDashboard] = useState(false);
    const [errorDashboard, setErrorDashboard] = useTemporaryMessage();

    const individualImportIdRef = useRef(individualImport?.id);
    const dashboardReady = selectedImports !== undefined;
    const availableImports = (imports ?? []).filter(importData => !(selectedImports ?? []).some(selectedImport => selectedImport.id === importData.id));
    const canAddImport = !processingDashboard && (selectedImports ?? []).length < MAX_SELECTED_IMPORTS && availableImports.length > 0;
    const canRemoveImport = !processingDashboard && (selectedImports ?? []).length > 0;

    useEffect(() => {
        if (!token) return;

        let cancelled = false;

        const loadDashboard = async () => {
            setErrorDashboard('');
            setProcessingDashboard(true);

            try {
                const [importsData, selectedImportIds] = await Promise.all([
                    requestAllImports(token),
                    requestSelectedImports(token)
                ]);

                const individualImportId = importsData.find(importData =>
                    importData.id === individualImportIdRef.current
                )?.id ?? importsData[0]?.id;

                const importIdsToLoad = [...new Set([
                    ...selectedImportIds,
                    ...(individualImportId !== undefined ? [individualImportId] : [])
                ])];

                const importsDetails = await Promise.all(
                    importIdsToLoad.map(importId => requestImport(token, importId))
                );

                const importsById = new Map(
                    importsDetails.map(importData => [importData.id, importData])
                );

                if (cancelled) return;

                setImports(importsData);
                setSelectedImports(selectedImportIds.map(importId => importsById.get(importId)));
                setIndividualImport(importsById.get(individualImportId) ?? null);
                setExpandedCategories([]);

                individualImportIdRef.current = individualImportId;
            } catch (error) {
                if (!cancelled) {
                    setErrorDashboard(error.message);
                }
            } finally {
                if (!cancelled) {
                    setProcessingDashboard(false);
                }
            }
        };

        loadDashboard();

        return () => {
            cancelled = true;
        };

    }, [token, setImports, setSelectedImports, setIndividualImport, setExpandedCategories, setErrorDashboard]);

    const handleAddImport = async (importId) => {
        if (!canAddImport || !availableImports.some(importData => importData.id === importId)) return;

        setErrorDashboard('');
        setProcessingDashboard(true);

        try {
            const importData = await requestImport(token, importId);
            const updatedImports = [...(selectedImports ?? []), importData];
            const selectedImportIds = updatedImports.map(importData => importData.id);

            await requestSaveSelectedImports(token, selectedImportIds);
            setSelectedImports(updatedImports);
        } catch (error) {
            setErrorDashboard(error.message);
        } finally {
            setProcessingDashboard(false);
        }
    };

    const handleRemoveImport = async (importId) => {
        if (!canRemoveImport || !selectedImports.some(importData => importData.id === importId)) return;

        setErrorDashboard('');
        setProcessingDashboard(true);

        try {
            const updatedImports = selectedImports.filter(importData => importData.id !== importId);
            const selectedImportIds = updatedImports.map(importData => importData.id);

            await requestSaveSelectedImports(token, selectedImportIds);
            setSelectedImports(updatedImports);
        } catch (error) {
            setErrorDashboard(error.message);
        } finally {
            setProcessingDashboard(false);
        }
    };

    const handleSelectIndividualImport = async (importId) => {
        if (processingDashboard || individualImport?.id === importId ||
            !imports?.some(importData => importData.id === importId)) return;

        setErrorDashboard('');
        setProcessingDashboard(true);

        try {
            const importData = selectedImports?.find(importData => importData.id === importId) ?? await requestImport(token, importId);

            setIndividualImport(importData);
            setExpandedCategories([]);

            individualImportIdRef.current = importId;
        } catch (error) {
            setErrorDashboard(error.message);
        } finally {
            setProcessingDashboard(false);
        }
    };

    return {
        imports: imports ?? [],
        selectedImports: selectedImports ?? [],
        individualImport,
        availableImports,
        canAddImport,
        canRemoveImport,
        dashboardReady,
        processingDashboard,
        errorDashboard,
        handleAddImport,
        handleRemoveImport,
        handleSelectIndividualImport
    };
};

export default useDashboard;