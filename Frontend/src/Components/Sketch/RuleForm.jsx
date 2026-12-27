import { useState } from 'react';
import { createPortal } from 'react-dom';

import RuleCondition from './RuleCondition';

import useRuleConditions from '../../Hooks/Sketch/UseRuleConditions';

import '../../Styles/Sketch/RuleForm.css';

const RuleForm = ({ processing, errorRuleForm, rule, categories, onSave, onClose }) => {

    const [categoryId, setCategoryId] = useState(rule?.categoryId ?? '');
    const [matchType, setMatchType] = useState(rule?.matchType ?? 'AND');

    const { conditions, handleAddCondition, handleFieldChange, handleOperatorChange, handleValueChange, handleDeleteCondition } = useRuleConditions(rule);

    const handleSubmit = async (event) => {
        event.preventDefault();

        const ruleData = {
            categoryId: Number(categoryId),
            matchType: matchType,
            conditions: conditions.map((condition) => ({
                field: condition.field,
                operator: condition.operator,
                value: condition.value.trim()
            }))
        };

        const success = await onSave(ruleData);

        if (success) {
            onClose();
        }
    };

    return createPortal(
        <div className="ruleForm__overlay">
            <div className="ruleForm__window">
                <h2 className="ruleForm__title">
                    {rule ? 'Editar regla' : 'Crear regla nueva'}
                </h2>

                <form className="ruleForm__form" onSubmit={handleSubmit}>
                    <div className="form__matchType">
                        <span className="matchType__title">¿Qué condiciones deben cumplirse?</span>
                        <div className="matchType__options">
                            <label>
                                <input type="radio" name="matchType" value="AND" checked={matchType === 'AND'} onChange={(event) => setMatchType(event.target.value)} disabled={processing}/>
                                <span>Todas</span>
                            </label>

                            <label>
                                <input type="radio" name="matchType" value="OR" checked={matchType === 'OR'} onChange={(event) => setMatchType(event.target.value)} disabled={processing}/>
                                <span>Al menos una</span>
                            </label>
                        </div>
                    </div>

                    {errorRuleForm && (
                        <p className="ruleForm__error">{errorRuleForm}</p>
                    )}

                    <div className="form__conditions">
                        <span>Condiciones</span>

                        {conditions.map((condition, index) => (
                            <RuleCondition
                                processing={processing}
                                key={index}
                                condition={condition}
                                index={index}
                                canDelete={conditions.length > 1}
                                onFieldChange={handleFieldChange}
                                onOperatorChange={handleOperatorChange}
                                onValueChange={handleValueChange}
                                onDelete={handleDeleteCondition}
                            />
                        ))}

                        <button
                            type="button" className="conditions__addBtn" onClick={handleAddCondition} disabled={processing}>
                            <span>Añadir condición</span>
                        </button>
                    </div>

                    <label className="form__category">
                        <span>Asignar categoría</span>

                        <select value={categoryId} onChange={(event) => setCategoryId(event.target.value)} disabled={processing} required>
                            <option value="" disabled>
                                Selecciona una categoría
                            </option>

                            {categories.map((category) => (
                                <option key={category.id} value={category.id}>
                                    {category.name}
                                </option>
                            ))}
                        </select>
                    </label>

                    <div className="form__actions">
                        <button type="button" className="actions__cancelBtn" onClick={onClose} disabled={processing}>
                            <span>Cancelar</span>
                        </button>

                        <button type="submit" className="actions__saveBtn" disabled={processing}>
                            <span>Guardar regla</span>
                        </button>
                    </div>
                </form>
            </div>
        </div>,
        document.body
    );
};

export default RuleForm;