import { Fragment } from 'react';

import useDashboardIndividualTable from '../../Hooks/Dashboard/UseDashboardIndividualTable';

import '../../Styles/Table.css';
import '../../Styles/Dashboard/DashboardIndividualTable.css';

const DashboardIndividualTable = ({ categories, categoriesMarked, groupedTransactions }) => {

    const { individualImport, getCategoryTransactions, getCategoryTotal, hasTransactions, isCategoryExpanded, handleToggleCategory, getTotal } = useDashboardIndividualTable(groupedTransactions);

    const total = getTotal(categoriesMarked);

    return (
        <div className="dashboard__individualTable">
            <table className="individualTable__table financialTable">
                <thead>
                    <tr>
                        <th>Categorías</th>
                        {individualImport && <th>{individualImport.filename}</th>}
                    </tr>
                </thead>

                <tbody>
                    {categories
                        .filter(category => categoriesMarked.includes(category.id))
                        .map(category => (
                            <Fragment key={category.id}>
                                <tr className="individualTable__categoryRow categoryRow">
                                    <td>
                                        {hasTransactions(category.id) ? (
                                            <button type="button" className="categoryRow__btnToggle" onClick={() => handleToggleCategory(category.id)}>
                                                <i className={`bi bi-chevron-right btnToggle__arrow ${isCategoryExpanded(category.id) ? 'expanded' : ''}`}/>
                                                {category.name}
                                            </button>
                                        ) : (
                                            <span className="categoryRow__data">{category.name}</span>
                                        )}
                                    </td>

                                    {individualImport && (
                                        <td className="categoryRow__amount">
                                            {getCategoryTotal(category.id).toFixed(2)} €
                                        </td>
                                    )}
                                </tr>

                                {individualImport && isCategoryExpanded(category.id) &&
                                    getCategoryTransactions(category.id).map(transaction => (
                                        <tr key={transaction.id} className="individualTable__transaction transactionRow">
                                            <td>
                                                <div className="transaction__concept">
                                                    {transaction.concept}
                                                </div>
                                            </td>

                                            <td className="transaction__amount">
                                                {transaction.amount.toFixed(2)} €
                                            </td>
                                        </tr>
                                    ))
                                }
                            </Fragment>
                        ))
                    }
                </tbody>

                {individualImport && (
                    <tfoot>
                        <tr className="individualTable__total">
                            <td>Total</td>
                            <td className="total__amount" data-status={Math.sign(total)}>
                                {total.toFixed(2)} €
                            </td>
                        </tr>
                    </tfoot>
                )}
            </table>
        </div>
    );
};

export default DashboardIndividualTable;