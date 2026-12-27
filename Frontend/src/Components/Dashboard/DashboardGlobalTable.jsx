import '../../Styles/Dashboard/DashboardGlobalTable.css';

const DashboardGlobalTable = ({
    categories,
    categoriesMarked,
    selectedImports,
    summary
}) => {

    const visibleCategories = categories.filter(category => categoriesMarked.includes(category.id));
    const { getCategoryTotal, getCategoryGlobalTotal, getImportTotal, total } = summary;

    return (
        <div className="dashboard__globalTable">
            <table className="globalTable__table">
                <thead>
                    <tr>
                        <th>Categorías</th>

                        {selectedImports.map(importData => (
                            <th key={importData.id}>
                                {importData.filename}
                            </th>
                        ))}

                        <th>Total</th>
                    </tr>
                </thead>

                <tbody>
                    {visibleCategories.map(category => (
                        <tr key={category.id} className="table__categoryRow">
                            <td>{category.name}</td>

                            {selectedImports.map(importData => (
                                <td key={importData.id}>
                                    {getCategoryTotal(importData.id, category.id).toFixed(2)} €
                                </td>
                            ))}

                            <td>
                                {getCategoryGlobalTotal(category.id).toFixed(2)} €
                            </td>
                        </tr>
                    ))}
                </tbody>

                <tfoot>
                    <tr className="table__footTotal">
                        <td>Total</td>

                        {selectedImports.map(importData => {
                            const importTotal = getImportTotal(importData.id);

                            return (
                                <td key={importData.id} data-status={Math.sign(importTotal)}>
                                    {importTotal.toFixed(2)} €
                                </td>
                            );
                        })}

                        <td data-status={Math.sign(total)}>
                            {total.toFixed(2)} €
                        </td>
                    </tr>
                </tfoot>
            </table>
        </div>
    );
};

export default DashboardGlobalTable;