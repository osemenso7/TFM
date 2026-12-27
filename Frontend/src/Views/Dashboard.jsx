import useAuth from '../Hooks/UseAuth';
import useCategories from '../Hooks/UseCategories';
import useCategoriesMarked from '../Hooks/UseCategoriesMarked';
import useDashboard from '../Hooks/Dashboard/UseDashboard';

import DashboardGlobalPanel from '../Components/Dashboard/DashboardGlobalPanel';
import DashboardIndividualPanel from '../Components/Dashboard/DashboardIndividualPanel';

import '../Styles/Dashboard/Dashboard.css';

const Dashboard = () => {

    const { token } = useAuth();
    const { categories, savedCategories, processingCategories, errorCategories } = useCategories(token);
    const { categoriesMarked, categoriesReady } = useCategoriesMarked(savedCategories);

    const { imports, selectedImports, individualImport, availableImports, canAddImport, canRemoveImport, dashboardReady, processingDashboard, errorDashboard, handleAddImport, handleRemoveImport, handleSelectIndividualImport } = useDashboard(token);

    const processing = processingCategories || processingDashboard;

    return (
        <div className="dashboard">
            {processing && (!dashboardReady || !categoriesReady) && <p>Cargando datos...</p>}
            {errorCategories && <p>{errorCategories}</p>}
            {errorDashboard && <p>{errorDashboard}</p>}

            {dashboardReady && categoriesReady && ( 
                <div className="dashboard__panels">
                    <DashboardGlobalPanel
                        categories={categories}
                        categoriesMarked={categoriesMarked}
                        selectedImports={selectedImports}
                        availableImports={availableImports}
                        canAddImport={canAddImport}
                        canRemoveImport={canRemoveImport}
                        handleAddImport={handleAddImport}
                        handleRemoveImport={handleRemoveImport}
                    />

                    <DashboardIndividualPanel
                        categories={categories}
                        categoriesMarked={categoriesMarked}
                        imports={imports}
                        individualImport={individualImport}
                        processingDashboard={processingDashboard}
                        handleSelectIndividualImport={handleSelectIndividualImport}
                    />
                </div>
            )}
        </div>
    );
};

export default Dashboard;