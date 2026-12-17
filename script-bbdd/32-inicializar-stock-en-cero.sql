-- Inicializa una cabecera de stock y un grupo de lote vacio en cero por pieza.
-- No registra movimientos: un saldo inicial en cero no cambia el inventario.
-- Requiere ejecutar antes 31-stock-lote-movimientos.sql.

BEGIN;

INSERT INTO public.pieza_stock (
    id_pieza_stock,
    id_pieza,
    stock_fisico,
    stock_reservado,
    usuario_creacion,
    fecha_creacion,
    usuario_actualizacion,
    fecha_actualizacion
)
SELECT nextval('public.pieza_stock_seq'),
       p.id_pieza,
       0,
       0,
       'STOCK_INICIAL',
       CURRENT_TIMESTAMP,
       'STOCK_INICIAL',
       CURRENT_TIMESTAMP
FROM public.pieza p
WHERE NOT EXISTS (
    SELECT 1 FROM public.pieza_stock ps WHERE ps.id_pieza = p.id_pieza
);

INSERT INTO public.pieza_stock_lote (
    id_pieza_stock_lote,
    id_pieza_stock,
    firma_lotes,
    stock_fisico,
    stock_reservado,
    usuario_creacion,
    fecha_creacion,
    usuario_actualizacion,
    fecha_actualizacion
)
SELECT nextval('public.pieza_stock_lote_seq'),
       ps.id_pieza_stock,
       '',
       0,
       0,
       'STOCK_INICIAL',
       CURRENT_TIMESTAMP,
       'STOCK_INICIAL',
       CURRENT_TIMESTAMP
FROM public.pieza_stock ps
WHERE NOT EXISTS (
    SELECT 1
    FROM public.pieza_stock_lote sl
    WHERE sl.id_pieza_stock = ps.id_pieza_stock
      AND sl.firma_lotes = ''
);

SELECT setval(
    'public.pieza_stock_seq',
    GREATEST(COALESCE((SELECT MAX(id_pieza_stock) FROM public.pieza_stock), 0), 1),
    EXISTS (SELECT 1 FROM public.pieza_stock)
);

SELECT setval(
    'public.pieza_stock_lote_seq',
    GREATEST(COALESCE((SELECT MAX(id_pieza_stock_lote) FROM public.pieza_stock_lote), 0), 1),
    EXISTS (SELECT 1 FROM public.pieza_stock_lote)
);

COMMIT;
