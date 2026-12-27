import DashboardIndividualTable from './DashboardIndividualTable';
import DashboardChart from './DashboardChart';

import useDashboardIndividualPanel from '../../Hooks/Dashboard/UseDashboardIndividualPanel';

import '../../Styles/Dashboard/DashboardPanel.css';
import '../../Styles/Dashboard/DashboardIndividualTable.css';

const DashboardIndividualPanel = ({
    categories,
    categoriesMarked,
    imports,
    individualImport,
    processingDashboard,
    handleSelectIndividualImport
}) => {

    const { menuOpen, menuRef, handleToggleMenu, handleSelectImport } = useDashboardIndividualPanel(handleSelectIndividualImport);

    return (
        <div className="dashboard__individualPanel dashboardPanel">
            <div className="individualPanel__header dashboardPanel__header">
                <h3>Resumen individual</h3>

                <div className="header__buttons" ref={menuRef}>
                    <div className="buttons__select buttons__action">
                        <button type="button" onClick={handleToggleMenu} disabled={processingDashboard || imports.length === 0}>
                            Seleccionar
                        </button>

                        {menuOpen && (
                            <div className="buttons__importsMenu">
                                {imports.map(importData => (
                                    <button className="importsMenu__option" key={importData.id} type="button" onClick={() => handleSelectImport(importData.id)}>
                                        {importData.filename}
                                    </button>
                                ))}
                            </div>
                        )}
                    </div>
                </div>
            </div>

            <div className="individualPanel__content dashboardPanel__content">
                <DashboardIndividualTable
                    categories={categories}
                    categoriesMarked={categoriesMarked}
                />

                <DashboardChart
                    imports={individualImport ? [individualImport] : []}
                    categories={categories}
                    categoriesMarked={categoriesMarked}
                />
            </div>
        </div>
    );
};

export default DashboardIndividualPanel;