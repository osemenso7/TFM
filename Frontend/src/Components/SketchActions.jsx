import '../Styles/SketchActions.css';

const SketchActions = ({
    processing,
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

                <button type="button" className="buttons__import" onClick={handleImport} disabled={processing}>
                    <span className="buttons__text">Importar</span>
                </button>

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