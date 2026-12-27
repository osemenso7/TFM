import { useState, Fragment } from 'react';

import SketchTableTransactionRow from './SketchTableTransactionRow';
import useTableManager from '../../Hooks/Sketch/UseTableManager';

import '../../Styles/Table.css';
import '../../Styles/Sketch/SketchTable.css';

const SketchTable = ({
    processing,
    categories,
    categoriesMarked,
    importData,
    errorImport,
    handleUpdateTransactionCategory
}) => {

    const [editingTransactionId, setEditingTransactionId] = useState(null);

    const {
        getCategoryTransactions,
        getCategoryTotal,
        hasTransactions,
        isCategoryExpanded,
        handleToggleCategory,
        getTotal
    } = useTableManager(importData);

    const total = getTotal(categoriesMarked);

    return (
        <div className="workspace__table">
            <table className="table_sketchTable financialTable">
                <thead>
                    <tr>
                        <th>Categorías</th>
                        {importData && <th>{importData.filename}</th>}
                    </tr>
                </thead>

                <tbody>
                    {categories
                        .filter(category => categoriesMarked.includes(category.id))
                        .map(category => (
                            <Fragment key={category.id}>
                                <tr className="sketchTable__categoryRow categoryRow">
                                    <td>
                                        {hasTransactions(category.id) ? (
                                            <button type="button" className="categoryRow__btnToggle" onClick={() => handleToggleCategory(category.id)} aria-expanded={isCategoryExpanded(category.id)}>
                                                <i className="bi bi-chevron-right btnToggle__arrow"/>
                                                {category.name}
                                            </button>
                                        ) : (
                                            <span className="categoryRow__data">{category.name}</span>
                                        )}
                                    </td>

                                    {importData && (
                                        <td className="categoryRow__amount">
                                            {getCategoryTotal(category.id).toFixed(2)} €
                                        </td>
                                    )}
                                </tr>

                                {importData && isCategoryExpanded(category.id) &&
                                    getCategoryTransactions(category.id).map(transaction => (
                                        <SketchTableTransactionRow
                                            key={transaction.id}
                                            transaction={transaction}
                                            categories={categories}
                                            processing={processing}
                                            editingTransactionId={editingTransactionId}
                                            setEditingTransactionId={setEditingTransactionId}
                                            handleUpdateTransactionCategory={handleUpdateTransactionCategory}
                                        />
                                    ))
                                }
                            </Fragment>
                        ))
                    }
                </tbody>

                {importData && (
                    <tfoot>
                        <tr className="sketchTable__total">
                            <td>Total</td>
                            <td className="total__amount" data-status={Math.sign(total)}>
                                {total.toFixed(2)} €
                            </td>
                        </tr>
                    </tfoot>
                )}
            </table>

            {errorImport && 
                <p className="import__error">{errorImport}</p>
            }
        </div>
    );
};

export default SketchTable;