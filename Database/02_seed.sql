INSERT INTO public.categories (name, is_global, user_id)
VALUES
    ('Alimentación', true, NULL),
    ('Restauración', true, NULL),
    ('Vivienda e impuestos', true, NULL),
    ('Suministros', true, NULL),
    ('Transporte', true, NULL),
    ('Compras y ocio', true, NULL),
    ('Salud', true, NULL),
    ('Deporte', true, NULL),
    ('Viajes', true, NULL),
    ('Seguros', true, NULL),
    ('Suscripciones', true, NULL),
    ('Ingresos', true, NULL),
    ('Transferencias', true, NULL),
    ('Ahorro e inversión', true, NULL),
    ('Sin categorizar', true, NULL)
ON CONFLICT (name, user_id) DO NOTHING;