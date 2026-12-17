-- Reset de las tablas de stock para el modelo de oc-cancelar-stock.
-- Destruye los datos de stock existentes. Ejecutar solo en desarrollo.
-- Requiere que existan PIEZA, ORDEN_FABRICACION y ORDEN_FABRICACION_ENTREGA.

BEGIN;
SET LOCAL lock_timeout = '5s';
SET LOCAL statement_timeout = '60s';

-- Eliminar primero las tablas dependientes y luego la cabecera.
DROP TABLE IF EXISTS public.pieza_stock_lote_mov;
DROP TABLE IF EXISTS public.pieza_stock_lote;
DROP TABLE IF EXISTS public.pieza_movimiento_stock;
DROP TABLE IF EXISTS public.pieza_reserva_stock;
DROP TABLE IF EXISTS public.pieza_stock;

DROP SEQUENCE IF EXISTS public.pieza_stock_lote_seq;
DROP SEQUENCE IF EXISTS public.pieza_mov_stock_seq;
DROP SEQUENCE IF EXISTS public.pieza_reserva_stock_seq;
DROP SEQUENCE IF EXISTS public.pieza_stock_seq;

CREATE SEQUENCE public.pieza_stock_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE public.pieza_stock (
    id_pieza_stock BIGINT NOT NULL DEFAULT nextval('public.pieza_stock_seq'),
    id_pieza BIGINT NOT NULL,
    stock_fisico INTEGER NOT NULL DEFAULT 0,
    stock_reservado INTEGER NOT NULL DEFAULT 0,
    usuario_creacion VARCHAR NOT NULL,
    fecha_creacion TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    usuario_actualizacion VARCHAR NOT NULL,
    fecha_actualizacion TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT pk_pieza_stock PRIMARY KEY (id_pieza_stock),
    CONSTRAINT uk_pieza_stock_pieza UNIQUE (id_pieza),
    CONSTRAINT fk_pieza_stock_pieza FOREIGN KEY (id_pieza)
        REFERENCES public.pieza (id_pieza) ON DELETE RESTRICT,
    CONSTRAINT ck_pieza_stock_saldos CHECK (
        stock_fisico >= 0 AND stock_reservado >= 0 AND stock_reservado <= stock_fisico
    )
);

ALTER SEQUENCE public.pieza_stock_seq OWNED BY public.pieza_stock.id_pieza_stock;

CREATE SEQUENCE public.pieza_stock_lote_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE public.pieza_stock_lote (
    id_pieza_stock_lote BIGINT NOT NULL DEFAULT nextval('public.pieza_stock_lote_seq'),
    id_pieza_stock BIGINT NOT NULL,
    firma_lotes VARCHAR(2000) NOT NULL DEFAULT '',
    stock_fisico INTEGER NOT NULL DEFAULT 0,
    stock_reservado INTEGER NOT NULL DEFAULT 0,
    usuario_creacion VARCHAR NOT NULL,
    fecha_creacion TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    usuario_actualizacion VARCHAR NOT NULL,
    fecha_actualizacion TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT pk_pieza_stock_lote PRIMARY KEY (id_pieza_stock_lote),
    CONSTRAINT fk_pieza_stock_lote_cabecera FOREIGN KEY (id_pieza_stock)
        REFERENCES public.pieza_stock (id_pieza_stock) ON DELETE RESTRICT,
    CONSTRAINT uk_pieza_stock_lote_firma UNIQUE (id_pieza_stock, firma_lotes),
    CONSTRAINT ck_pieza_stock_lote_saldos CHECK (
        stock_fisico >= 0 AND stock_reservado >= 0 AND stock_reservado <= stock_fisico
    )
);

ALTER SEQUENCE public.pieza_stock_lote_seq OWNED BY public.pieza_stock_lote.id_pieza_stock_lote;
CREATE INDEX ix_pieza_stock_lote_pieza ON public.pieza_stock_lote (id_pieza_stock);

CREATE SEQUENCE public.pieza_mov_stock_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE public.pieza_stock_lote_mov (
    id_pieza_movimiento_stock BIGINT NOT NULL DEFAULT nextval('public.pieza_mov_stock_seq'),
    id_pieza_stock_lote BIGINT NOT NULL,
    id_of_entrega BIGINT NULL,
    fecha DATE NOT NULL,
    cantidad INTEGER NOT NULL,
    observacion TEXT NULL,
    origen VARCHAR(60) NULL,
    usuario_creacion VARCHAR NOT NULL,
    fecha_creacion TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    usuario_actualizacion VARCHAR NOT NULL,
    fecha_actualizacion TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT pk_pieza_stock_lote_mov PRIMARY KEY (id_pieza_movimiento_stock),
    CONSTRAINT fk_pieza_stock_lote_mov_saldo FOREIGN KEY (id_pieza_stock_lote)
        REFERENCES public.pieza_stock_lote (id_pieza_stock_lote) ON DELETE RESTRICT,
    CONSTRAINT fk_pieza_stock_lote_mov_entrega FOREIGN KEY (id_of_entrega)
        REFERENCES public.orden_fabricacion_entrega (id_orden_fab_ent) ON DELETE RESTRICT
);

ALTER SEQUENCE public.pieza_mov_stock_seq OWNED BY public.pieza_stock_lote_mov.id_pieza_movimiento_stock;
CREATE INDEX ix_pieza_stock_lote_mov_saldo_fecha
    ON public.pieza_stock_lote_mov (id_pieza_stock_lote, fecha);

CREATE SEQUENCE public.pieza_reserva_stock_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE public.pieza_reserva_stock (
    id_pieza_reserva_stock BIGINT NOT NULL DEFAULT nextval('public.pieza_reserva_stock_seq'),
    id_orden_fabricacion BIGINT NOT NULL,
    id_orden_fab_entrega BIGINT NULL,
    lotes VARCHAR(2000) NULL,
    fecha_reserva TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    cantidad_reservada INTEGER NOT NULL,
    estado VARCHAR(30) NULL,
    fecha_cambio_estado TIMESTAMP WITHOUT TIME ZONE NULL,
    usuario_creacion VARCHAR NOT NULL,
    fecha_creacion TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    usuario_actualizacion VARCHAR NOT NULL,
    fecha_actualizacion TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT pk_pieza_reserva_stock PRIMARY KEY (id_pieza_reserva_stock),
    CONSTRAINT fk_pieza_reserva_stock_of FOREIGN KEY (id_orden_fabricacion)
        REFERENCES public.orden_fabricacion (id_orden_fabricacion) ON DELETE RESTRICT,
    CONSTRAINT fk_pieza_reserva_stock_entrega FOREIGN KEY (id_orden_fab_entrega)
        REFERENCES public.orden_fabricacion_entrega (id_orden_fab_ent) ON DELETE RESTRICT,
    CONSTRAINT ck_pieza_reserva_stock_cantidad CHECK (cantidad_reservada > 0)
);

ALTER SEQUENCE public.pieza_reserva_stock_seq
    OWNED BY public.pieza_reserva_stock.id_pieza_reserva_stock;
CREATE INDEX ix_pieza_reserva_stock_of_estado
    ON public.pieza_reserva_stock (id_orden_fabricacion, estado);

COMMIT;
