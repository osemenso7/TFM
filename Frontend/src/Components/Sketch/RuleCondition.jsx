import { RULE_OPERATORS, RULE_LABELS } from '../../Consts/RuleConsts';

import '../../Styles/Sketch/RuleCondition.css';

const RuleCondition = ({
    processing,
    condition,
    index,
    canDelete,
    onFieldChange,
    onOperatorChange,
    onValueChange,
    onDelete
}) => {

    const getInputType = () => {
        switch (condition.field) {
            case 'AMOUNT':
                return 'number';
            case 'DATE':
                return 'date';
            default:
                return 'text';
        }
    };

    return (
        <div className="ruleCondition">
            <div className="ruleCondition__header">
                <span>Condición {index + 1}</span>

                <button type="button" className="ruleCondition__deleteBtn" onClick={() => onDelete(index)} disabled={processing || !canDelete}>
                    <i className="bi bi-trash"/>
                </button>
            </div>

            <div className="ruleCondition__selectors">
                <label className="selectors__field">
                    <span>Campo</span>
                    <select value={condition.field} onChange={(event) => onFieldChange(index, event.target.value)} disabled={processing}>
                        {Object.keys(RULE_OPERATORS).map((field) => (
                            <option key={field} value={field}>
                                {RULE_LABELS[field]}
                            </option>
                        ))}
                    </select>
                </label>

                <label className="selectors__operator">
                    <span>Operador</span>
                    <select value={condition.operator} onChange={(event) => onOperatorChange(index, event.target.value)} disabled={processing}>
                        {RULE_OPERATORS[condition.field].map((operator) => (
                            <option key={operator} value={operator}>
                                {RULE_LABELS[operator]}
                            </option>
                        ))}
                    </select>
                </label>
            </div>

            <label className="selectors__value">
                <span>Valor</span>
                <input type={getInputType()} value={condition.value} onChange={(event) => onValueChange(index, event.target.value)} 
                        step={condition.field === 'AMOUNT' ? '0.01' : undefined} maxLength={condition.field === 'CONCEPT' ? 255 : undefined} disabled={processing} required/>
            </label>
        </div>
    );
};

export default RuleCondition;