import '../Styles/SketchActions.css';

const SketchActions = ({
    processing,
    canSave,
    errorSave,
    fileInputRef,
    handleImport,
    handleFileSelected,
    handleSave,
    handleExport
}) => {

    return (
        <div className="workspace__actions">
            {errorSave && (
                <p className="actions__error">{errorSave}</p>
            )}

            <div className="actions__buttons">
                <button type="button" className="buttons__export" onClick={handleExport} disabled={processing}>
                    <span className="buttons__text">Exportar</span>
                </button>

                <button type="button" className="buttons__import" onClick={handleImport} disabled={processing}>
                    <span className="buttons__text">Importar</span>
                </button>

                <button type="button" className="buttons__save" onClick={handleSave} disabled={!canSave}>
                    <span className="buttons__text">Guardar</span>
                </button>
            </div>

            <input type="file" className="importBtn__file" ref={fileInputRef} accept=".csv" onChange={handleFileSelected} hidden />
        </div>
    );
};

export default SketchActions;