package ar.com.avaco.nitrophyl.filter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ar.com.avaco.fwk.core.domain.filter.AbstractFilter;
import ar.com.avaco.fwk.core.domain.filter.FilterData;
import ar.com.avaco.fwk.core.domain.filter.FilterDataType;
import ar.com.avaco.nitrophyl.domain.entities.pieza.TipoMovimientoPiezaStock;
import ar.com.avaco.nitrophyl.domain.entities.pieza.DireccionMovimientoStock;
import ar.com.avaco.nitrophyl.dto.PiezaMovimientoStockFilterDTO;

public class PiezaMovimientoStockFilter extends AbstractFilter {

	private Long idPieza;

	private TipoMovimientoPiezaStock origen;

	private DireccionMovimientoStock direccion;

	private LocalDate fechaDesde;

	private LocalDate fechaHasta;

	public PiezaMovimientoStockFilter() {
	}

	public PiezaMovimientoStockFilter(PiezaMovimientoStockFilterDTO filter) {
		super(filter.getPageSize(), filter.getPage(), filter.getAsc(), propiedadOrden(filter.getIdx()));
		this.idPieza = filter.getIdPieza();
		this.origen = filter.getOrigen();
		this.direccion = filter.getDireccion();
		this.fechaDesde = filter.getFechaDesde();
		this.fechaHasta = filter.getFechaHasta();
	}

	private static String propiedadOrden(String idx) {
		if ("piezaNombre".equals(idx))
			return "piezaStockLote.piezaStock.pieza.denominacion";
		if ("formula".equals(idx))
			return "piezaStockLote.piezaStock.pieza.detalleFormula.formula.nombre";
		return idx;
	}

	@Override
	public List<FilterData> getFilterDatas() {
		List<FilterData> filters = new ArrayList<FilterData>();

		if (idPieza != null)
			filters.add(new FilterData("piezaStockLote.piezaStock.pieza.id", idPieza, FilterDataType.EQUALS));

		if (origen != null)
			filters.add(new FilterData("origen", origen, FilterDataType.EQUALS));

		if (direccion != null) {
			TipoMovimientoPiezaStock[] origenes = java.util.Arrays.stream(TipoMovimientoPiezaStock.values())
					.filter(tipo -> tipo.getDireccion() == direccion).toArray(TipoMovimientoPiezaStock[]::new);
			filters.add(new FilterData("origen", origenes, FilterDataType.IN));
		}

		if (fechaDesde != null)
			filters.add(new FilterData("fecha", fechaDesde, FilterDataType.EQUALS_MORE_THAN));

		if (fechaHasta != null)
			filters.add(new FilterData("fecha", fechaHasta, FilterDataType.EQUALS_LESS_THAN));

		return filters;
	}

}
