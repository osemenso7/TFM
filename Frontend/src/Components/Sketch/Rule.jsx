import { useState } from 'react';

import { RULE_LABELS } from '../../Consts/RuleConsts';

import '../../Styles/Sketch/Rule.css';

const Rule = ({
    rule,
    categoryName,
    isChecked,
    isFirst,
    isLast,
    processing,
    onMark,
    onMoveUp,
    onMoveDown,
    onEdit,
    onDelete
}) => {

    const [expanded, setExpanded] = useState(false);

    const hasMultipleConditions = rule.conditions.length > 1;

    const handleToggle = () => {
        setExpanded((current) => !current);
    };

    const handleMark = (event) => {
        onMark(rule.id, event.target.checked);
    };

    const formatCondition = (condition) => {
        return `${RULE_LABELS[condition.field]} ${RULE_LABELS[condition.operator].toLowerCase()} ${condition.value}`;
    };

    return (
        <div className="rule">
            <div className="rule__row">
                <div className="rule__conditions">
                    {hasMultipleConditions && (
                        <button type="button" className="conditions__btnToggle" aria-expanded={expanded} onClick={handleToggle} >
                            <i className={`bi bi-chevron-right rule__arrow ${expanded ? 'rule__arrow--expanded' : ''}`}/>
                        </button>
                    )}

                    <span className="conditions__condition">
                        {formatCondition(rule.conditions[0])}
                    </span>
                </div>

                <div className="rule__category">
                    {categoryName}
                </div>

                <div className="rule__actions">
                    <button type="button" className="actions__btn" onClick={() => onMoveUp(rule.id)} disabled={processing || isFirst}>
                        <i className="bi bi-arrow-up"/>
                    </button>

                    <button type="button" className="actions__btn" onClick={() => onMoveDown(rule.id)} disabled={processing || isLast}>
                        <i className="bi bi-arrow-down"/>
                    </button>

                    <div className="form-check form-switch actions__switch">
                        <input type="checkbox" className="form-check-input" checked={isChecked} onChange={handleMark} disabled={processing}/>
                    </div>

                    <button type="button" className="actions__btn" onClick={() => onEdit(rule)} disabled={processing}>
                        <i className="bi bi-pencil"/>
                    </button>

                    <button type="button" className="actions__deleteBtn" onClick={() => onDelete(rule.id)} disabled={processing}>
                        <i className="bi bi-x-circle"/>
                    </button>
                </div>
            </div>

            {expanded && hasMultipleConditions && (
                <div className="rule__extraConditions">
                    {rule.conditions.slice(1).map((condition) => (
                        <div key={condition.id} className="extraConditions__condition">
                            <span className="condition__matchType">
                                {RULE_LABELS[rule.matchType] + ' '}
                            </span>

                            <span>
                                {formatCondition(condition)}
                            </span>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
};

export default Rule;