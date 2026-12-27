import useClickOutside from '../../Hooks/UseClickOutside';

import '../../Styles/Sketch/SketchTableTransactionRow.css';

const SketchTableTransactionRow = ({
    processing,
    transaction,
    categories,
    editingTransactionId,
    setEditingTransactionId,
    handleUpdateTransactionCategory
}) => {

    const editorRef = useClickOutside( editingTransactionId === transaction.id, () => setEditingTransactionId(null));

    return (
        <tr className="data__transaction transactionRow">
            <td>
                <div className="transaction__concept">
                    {transaction.concept}

                    <div className="transaction__editor" ref={editorRef}>
                        <button type="button" className="editor__btn" aria-expanded={editingTransactionId === transaction.id} 
                                        onClick={() => setEditingTransactionId( current => current === transaction.id ? null : transaction.id )} disabled={processing} >
                            <i className="bi bi-pencil"/>
                        </button>

                        {editingTransactionId === transaction.id && (
                            <div className="editor__menu">
                                {categories
                                    .filter(category => category.id !== transaction.categoryId)
                                    .map(category => (
                                        <button key={category.id} type="button" className="menu__option" 
                                                    onClick={() => { setEditingTransactionId(null); handleUpdateTransactionCategory(transaction.id, category.id); }} disabled={processing}>
                                            {category.name}
                                        </button>
                                    ))
                                }
                            </div>
                        )}
                    </div>
                </div>
            </td>

            <td className="transaction__amount">
                {transaction.amount.toFixed(2)} €
            </td>
        </tr>
    );
};

export default SketchTableTransactionRow;