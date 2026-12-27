import useDashboardGlobalPanel from '../../Hooks/Dashboard/UseDashboardGlobalPanel';
import DashboardGlobalTable from './DashboardGlobalTable';
import DashboardChart from './DashboardChart';
import useDashboardSummary from '../../Hooks/Dashboard/UseDashboardSummary';

import '../../Styles/Dashboard/DashboardPanel.css';

const DashboardGlobalPanel = ({
    categories,
    categoriesMarked,
    selectedImports,
    availableImports,
    canAddImport,
    canRemoveImport,
    handleAddImport,
    handleRemoveImport
}) => {

    const { openMenu, menuRef, handleToggleMenu, handleAddSelected, handleRemoveSelected } = useDashboardGlobalPanel(handleAddImport, handleRemoveImport);

    const summary = useDashboardSummary(selectedImports, categoriesMarked);

    return (
        <div className="dashboard__globalPanel dashboardPanel">
            <div className="globalPanel__header dashboardPanel__header">
                <h3>Resumen global</h3>

                <div className="header__buttons" ref={menuRef}>
                    <div className="buttons__add buttons__action">
                        <button type="button" onClick={() => handleToggleMenu('add')} disabled={!canAddImport}>
                            Añadir
                        </button>

                        {openMenu === 'add' && canAddImport && (
                            <div className="buttons__importsMenu">
                                {availableImports.map(importData => (
                                    <button key={importData.id} type="button" className="importsMenu__option" onClick={() => handleAddSelected(importData.id)}>
                                        {importData.filename}
                                    </button>
                                ))}
                            </div>
                        )}
                    </div>

                    <div className="buttons__remove buttons__action">
                        <button type="button" disabled={!canRemoveImport} onClick={() => handleToggleMenu('remove')}>
                            Quitar
                        </button>

                        {openMenu === 'remove' && canRemoveImport && (
                            <div className="buttons__importsMenu">
                                {selectedImports.map(importData => (
                                    <button key={importData.id} type="button" className="importsMenu__option" onClick={() => handleRemoveSelected(importData.id)}>
                                        {importData.filename}
                                    </button>
                                ))}
                            </div>
                        )}
                    </div>
                </div>
            </div>

            <div className="globalPanel__content dashboardPanel__content">
                <DashboardGlobalTable
                    categories={categories}
                    categoriesMarked={categoriesMarked}
                    selectedImports={selectedImports}
                    summary={summary}
                />

                <DashboardChart
                    categories={categories}
                    categoriesMarked={categoriesMarked}
                    summary={summary}
                />
            </div>
        </div>
    );
};

export default DashboardGlobalPanel;