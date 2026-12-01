import Category from './Category';

import '../Styles/CategoriesPanel.css';

const CategoriesPanel = ({
    processing,
    globalCategories,
    userCategories,
    categoriesMarked,
    creatingCategory,
    handleCategoriesSelected,
    handleToggleCreateCategory,
    handleCreateCategory,
    handleDeleteCategory,
    handleRefreshImport
}) => {

    return (
        <div className="sketch__categories">
            <h2 className="categories__title">Categories</h2>

            <div className="categories__list">
                {globalCategories.map(category => (
                    <Category key={category.id} id={category.id} name={category.name} isChecked={categoriesMarked.includes(category.id)} onMark={handleCategoriesSelected}/>
                ))}
            </div>

            <div className="categories__header">
                <h2 className="header__title">Custom</h2>

                <button type="button" className="header__addBtn" onClick={handleToggleCreateCategory} disabled={processing} aria-expanded={creatingCategory} >
                    <i className={creatingCategory ? 'bi bi-dash' : 'bi bi-plus'}/>
                </button>
            </div>

            {creatingCategory && (
                <form className="categories__form" onSubmit={event => handleCreateCategory(event, handleCategoriesSelected)}>
                    <input type="text" className="form__categoryName" name="categoryName" placeholder="New Category..." maxLength={255} required/>

                    <button type="submit" className="form__createBtn" disabled={processing}>
                        <i className="bi bi-plus"/>
                    </button>
                </form>
            )}

            <div className="categories__list">
                {userCategories.map(category => (
                    <div key={category.id} className="list__item">
                        <Category id={category.id} name={category.name} isChecked={categoriesMarked.includes(category.id)} onMark={handleCategoriesSelected}/>

                        <button type="button" className="item__deleteBtn" onClick={() => handleDeleteCategory( category.id, handleCategoriesSelected, handleRefreshImport )} disabled={processing}>
                            <i className="bi bi-x-circle"/>
                        </button>
                    </div>
                ))}
            </div>
        </div>
    );
};

export default CategoriesPanel;