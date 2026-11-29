import { useState, Fragment } from 'react';

import Category from '../Components/Category';
import useAuth from '../Hooks/UseAuth';
import useCategories from '../Hooks/UseCategories';
import useCategoriesMarked from '../Hooks/UseCategoriesMarked';
import useTableManager from '../Hooks/UseTableManager';
import useImport from '../Hooks/UseImport';
import useSave from '../Hooks/UseSave';

import '../Styles/Sketch.css';

const Sketch = () => {

    const [processing, setProcessing] = useState(false);
    const [error, setError] = useState('');

    const { token } = useAuth();

    const { categories, savedCategories, categoriesError } = useCategories(token);
    const { categoriesMarked, handleCategoriesSelected } = useCategoriesMarked(savedCategories);

    const { fileInputRef, importData, handleImport, handleFileSelected } = useImport(token, setProcessing, setError);
    const { handleSave } = useSave(token, categoriesMarked, setProcessing, setError);

    const { getCategoryTransactions, getCategoryTotal, hasTransactions, isCategoryExpanded, handleToggleCategory, getTotal } = useTableManager(importData);

    const handleExport = () => {
        // Aquí puedes implementar la lógica para exportar los datos de las categorías seleccionadas
        console.log('Exportando categorías:', categoriesMarked);
    }

    const total = getTotal(categoriesMarked);

    return (
        <div className="sketch">
            <div className="sketch__categories">  
                <h2 className="categories__title">Categories</h2>
                <div className="categories__list">  
                    {categories
                        .map((category) => (
                        <Category key={category.id} id={category.id} name={category.name} isChecked={categoriesMarked.includes(category.id)} onMark={handleCategoriesSelected} />
                    ))}
                </div>
            </div>

            <div className="sketch__workspace">
                <div className="workspace__header"> 
                    <input type="search" className="header__searchBar" placeholder=" Buscar..."/>
                    <div className="header__buttons"> 
                        <button type="button" className="buttons__exportBtn" onClick={handleExport} disabled={processing}>
                            <span className="import__text"> Exportar </span>
                        </button>
                        <button type="button" className="buttons__importBtn" onClick={handleImport} disabled={processing}>
                            <span className="import__text"> Importar </span>
                        </button>
                        <button type="button" className="buttons__importBtn" onClick={handleSave} disabled={processing}>
                            <span className="import__text"> Guardar </span>
                        </button>
                    </div>

                    <input type="file" className="importBtn__file" ref={fileInputRef} accept=".csv" onChange={handleFileSelected} hidden/>
                </div>
                <div className="workspace__table"> 
                    {error && <p className="import__error">{error}</p>} 

                    <table className="table_data">
                        <thead>
                            <tr>
                                <th>Categories</th>
                                {importData && (
                                    <th>{importData.filename}</th>
                                )}
                            </tr>
                        </thead>

                        <tbody>
                            {categories
                                .filter((category) => categoriesMarked.includes(category.id))
                                .map((category) => (
                                    <Fragment key={category.id}>
                                        <tr className="data__category">
                                            <td>
                                                {hasTransactions(category.id) ? (
                                                    <button type="button" className="category__toggle" onClick={() => handleToggleCategory(category.id)} aria-expanded={isCategoryExpanded(category.id)} >
                                                        <span className="category__arrow" aria-hidden="true" />
                                                        {category.name}
                                                    </button>
                                                ) : (
                                                    <span className="category__cell">
                                                        {category.name}
                                                    </span>
                                                )}
                                            </td>

                                            {importData && (
                                                <td className='category__amount'>
                                                    {getCategoryTotal(category.id).toFixed(2)} €
                                                </td>
                                            )}
                                        </tr>

                                        {importData && isCategoryExpanded(category.id) &&
                                            getCategoryTransactions(category.id).map((transaction) => (
                                                <tr key={transaction.id} className="data__transaction">
                                                    <td>{transaction.concept}</td>
                                                    <td className='transaction__amount'>{transaction.amount.toFixed(2)} €</td>
                                                </tr>
                                            ))
                                        }
                                    </Fragment>
                                ))}
                        </tbody>

                        {importData && (
                            <tfoot>
                                <tr className="data__total">
                                    <td>Total</td>
                                    <td className="total__amount" data-status={Math.sign(total)}>
                                        {getTotal(categoriesMarked).toFixed(2)} €
                                    </td>
                                </tr>
                            </tfoot>
                        )}
                    </table>
                </div>
            </div>
        </div>
    );
};

export default Sketch;