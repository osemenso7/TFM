export const RULE_OPERATORS = {
    CONCEPT: [
        'CONTAINS',
        'NOT_CONTAINS',
        'EQUALS',
        'NOT_EQUALS',
        'STARTS_WITH',
        'ENDS_WITH'
    ],
    AMOUNT: [
        'EQUALS',
        'NOT_EQUALS',
        'GREATER_THAN',
        'LESS_THAN',
        'GREATER_OR_EQUAL',
        'LESS_OR_EQUAL'
    ],
    DATE: [
        'EQUALS',
        'NOT_EQUALS',
        'BEFORE',
        'AFTER',
        'BEFORE_OR_EQUAL',
        'AFTER_OR_EQUAL'
    ]
};

export const RULE_LABELS = {
    CONCEPT: 'Concepto',
    AMOUNT: 'Importe',
    DATE: 'Fecha',
    EQUALS: 'Igual a',
    NOT_EQUALS: 'Distinto de',
    CONTAINS: 'Contiene',
    NOT_CONTAINS: 'No contiene',
    STARTS_WITH: 'Empieza por',
    ENDS_WITH: 'Termina en',
    GREATER_THAN: 'Mayor que',
    LESS_THAN: 'Menor que',
    GREATER_OR_EQUAL: 'Mayor o igual que',
    LESS_OR_EQUAL: 'Menor o igual que',
    BEFORE: 'Anterior a',
    AFTER: 'Posterior a',
    BEFORE_OR_EQUAL: 'Anterior o igual a',
    AFTER_OR_EQUAL: 'Posterior o igual a',
    AND: 'Y',
    OR: 'O'
};