import Category from './Category';

import '../../Styles/Sketch/CategoriesPanel.css';

const CategoriesPanel = ({
    processing,
    errorCategories,
    globalCategories,
    userCategories,
    categoriesMarked,
    handleCategoriesSelected,
    handleCreateCategory,
    handleDeleteCategory,
    handleRefreshImport,
    handleRefreshRules
}) => {

    return (
        <div className="sketch__categories">
            <h2 className="categories__title">Categorías</h2>

            <div className="categories__list">
                {globalCategories.map(category => (
                    <Category key={category.id} id={category.id} name={category.name} isChecked={categoriesMarked.includes(category.id)} processing={processing} onMark={handleCategoriesSelected}/>
                ))}
            </div>

            <h2 className="header__title">Personalizadas</h2>

            <form className="categories__form" onSubmit={event => handleCreateCategory(event, handleCategoriesSelected)}>
                <input type="text" className="form__categoryName" name="categoryName" placeholder="Nueva Categoría..." maxLength={255} disabled={processing} required/>

                <button type="submit" className="form__createBtn" disabled={processing}>
                    <i className="bi bi-plus"/>
                </button>
            </form>

            <div className="categories__list">
                {userCategories.map(category => (
                    <div key={category.id} className="list__item">
                        <Category id={category.id} name={category.name} isChecked={categoriesMarked.includes(category.id)} processing={processing} onMark={handleCategoriesSelected}/>

                        <button type="button" className="item__deleteBtn" onClick={() => handleDeleteCategory( category.id, handleCategoriesSelected, handleRefreshImport, handleRefreshRules )} disabled={processing}>
                            <i className="bi bi-x-circle"/>
                        </button>
                    </div>
                ))}
            </div>

            {errorCategories && (
                <p className="categories__error">{errorCategories}</p>
            )}
        </div>
    );
};

export default CategoriesPanel;