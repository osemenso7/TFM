import useSketchActions from '../../Hooks/Sketch/UseSketchActions';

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

    const { openMenu, menuRef, handleToggleMenu, handleBankSelected, handleImportSelected } = useSketchActions(handleImport, handleSelectImport);

    const selectedImport = imports.find(importFile => importFile.id === selectedImportId);

    return (
        <div className="workspace__actions">
            {errorSave && (
                <p className="actions__error">{errorSave}</p>
            )}

            <div className="actions__buttons">
                <div className="buttons__menus" ref={menuRef}>
                    <div className="menus__action">
                        <button type="button" className="action__selectImport" onClick={() => handleToggleMenu('imports')} disabled={processing || imports.length === 0}>
                            <span className="buttons__text">
                                {selectedImport?.filename ?? 'Sin importaciones'}
                            </span>
                            <i className="bi bi-chevron-down action__arrow" />
                        </button>

                        {openMenu === 'imports' && !processing && (
                            <div className="action__menu">
                                {imports.map(importFile => (
                                    <button key={importFile.id} className="menu__item" type="button" onClick={() => handleImportSelected(importFile.id)}>
                                        {importFile.filename}
                                    </button>
                                ))}
                            </div>
                        )}
                    </div>

                    <div className="menus__action">
                        <button type="button" className="action__import" onClick={() => handleToggleMenu('banks')} disabled={processing}>
                            <span className="buttons__text">Importar</span>
                        </button>

                        {openMenu === 'banks' && !processing && (
                            <div className="action__menu">
                                {supportedBanks.map(bank => (
                                    <button key={bank.id} className="menu__item" type="button" onClick={() => handleBankSelected(bank.id)}>
                                        {bank.name}
                                    </button>
                                ))}
                            </div>
                        )}
                    </div>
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