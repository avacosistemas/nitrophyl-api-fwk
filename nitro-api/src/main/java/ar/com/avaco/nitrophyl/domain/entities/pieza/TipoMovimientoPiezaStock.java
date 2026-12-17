package ar.com.avaco.nitrophyl.domain.entities.pieza;

public enum TipoMovimientoPiezaStock {

	INGRESO_MANUAL(DireccionMovimientoStock.INGRESO),
	PRODUCCION(DireccionMovimientoStock.INGRESO),
	RESERVA_PEDIDO(DireccionMovimientoStock.EGRESO),
	ENTREGA_PEDIDO(DireccionMovimientoStock.EGRESO),
	AJUSTE(DireccionMovimientoStock.EGRESO),
	CANCELACION_RESERVA(DireccionMovimientoStock.INGRESO),
	DEVOLUCION_CLIENTE(DireccionMovimientoStock.INGRESO),
	CANCELACION_ENTREGA(DireccionMovimientoStock.INGRESO),
	FACTURACION(DireccionMovimientoStock.EGRESO);

	private final DireccionMovimientoStock direccion;

	TipoMovimientoPiezaStock(DireccionMovimientoStock direccion) {
		this.direccion = direccion;
	}

	public DireccionMovimientoStock getDireccion() {
		return direccion;
	}

}
