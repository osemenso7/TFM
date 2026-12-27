import { useState, useRef, useEffect } from 'react';

import '../../Styles/Sketch/SketchActions.css';

const SketchActions = ({
    processing,
    supportedBanks,
    imports,
    selectedImportId,
    canSave,
    canDeleteImport,
    errorSave,
    fileInputRef,
    handleSelectImport,
    handleImport,
    handleFileSelected,
    handleSave,
    handleDeleteImport
}) => {

    const [banksMenuOpen, setBanksMenuOpen] = useState(false);
    const banksMenuRef = useRef(null);

    const handleBankSelected = (bank) => {
        setBanksMenuOpen(false);
        handleImport(bank);
    };

    useEffect(() => {
        const handleClickOutside = (event) => {
            if (banksMenuRef.current && !banksMenuRef.current.contains(event.target)) {
                setBanksMenuOpen(false);
            }
        };

        document.addEventListener('mousedown', handleClickOutside);

        return () => {
            document.removeEventListener('mousedown', handleClickOutside);
        };
    }, []);

    return (
        <div className="workspace__actions">
            {errorSave && (
                <p className="actions__error">{errorSave}</p>
            )}

            <div className="actions__buttons">
                <select className="buttons__imports" value={selectedImportId ?? ''} onChange={(event) => handleSelectImport(Number(event.target.value))} disabled={processing || imports.length === 0}>
                    <option value="" disabled>
                        {imports.length === 0 ? 'Sin importaciones' : 'Seleccionar importación'}
                    </option>

                    {imports.map((importFile) => (
                        <option key={importFile.id} value={importFile.id}>
                            {importFile.filename}
                        </option>
                    ))}
                </select>

                <div className="importContainer__buttons" ref={banksMenuRef}>
                    <button type="button" className="buttons__import" onClick={() => setBanksMenuOpen(!banksMenuOpen)} disabled={processing}>
                        <span className="buttons__text">Importar</span>
                    </button>

                    {banksMenuOpen && !processing && (
                        <div className="buttons__banksMenu">
                            {supportedBanks.map((bank) => (
                                <button key={bank.id} type="button" className="banksMenu__option" onClick={() => handleBankSelected(bank.id)}>
                                    {bank.name}
                                </button>
                            ))}
                        </div>
                    )}
                </div>

                <button type="button" className="buttons__save" onClick={handleSave} disabled={!canSave}>
                    <span className="buttons__text">Guardar</span>
                </button>

                <button type="button" className="buttons__delete" onClick={handleDeleteImport} disabled={!canDeleteImport}>
                    <span className="buttons__text">Eliminar</span>
                </button>
            </div>

            <input type="file" className="importBtn__file" ref={fileInputRef} accept=".csv" onChange={handleFileSelected} hidden />
        </div>
    );
};

export default SketchActions;