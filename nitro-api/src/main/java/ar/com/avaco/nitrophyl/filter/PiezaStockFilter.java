package ar.com.avaco.nitrophyl.filter;

import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

import ar.com.avaco.fwk.core.domain.filter.AbstractFilter;
import ar.com.avaco.fwk.core.domain.filter.FilterData;
import ar.com.avaco.fwk.core.domain.filter.FilterDataType;
import ar.com.avaco.nitrophyl.dto.PiezaStockFilterDTO;

public class PiezaStockFilter extends AbstractFilter {

	private Long idFormula;

	private String codigo;

	private String denominacion;

	public PiezaStockFilter() {
	}

	public PiezaStockFilter(PiezaStockFilterDTO filter) {
		super(filter.getPageSize(), filter.getPage(), filter.getAsc(), propiedadOrden(filter.getIdx()));
		this.denominacion = filter.getDenominacion();
		this.idFormula = filter.getIdFormula();
		this.codigo = filter.getCodigo();
	}

	private static String propiedadOrden(String idx) {
		if (idx == null)
			return null;
		switch (idx) {
		case "codigo":
			return "piezaStock.pieza.codigo";
		case "denominacion":
			return "piezaStock.pieza.denominacion";
		case "tipo":
			return "piezaStock.pieza.tipo.nombre";
		case "material":
			return "piezaStock.pieza.detalleFormula.formula.material.nombre";
		case "formula":
			return "piezaStock.pieza.detalleFormula.formula.nombre";
		default:
			return idx;
		}
	}

	@Override
	public List<FilterData> getFilterDatas() {
		List<FilterData> filters = new ArrayList<FilterData>();
		filters.add(new FilterData("piezaStock.pieza.vigente", Boolean.TRUE, FilterDataType.EQUALS));

		if (StringUtils.isNotBlank(denominacion))
			filters.add(new FilterData("piezaStock.pieza.denominacion", denominacion, FilterDataType.LIKE));

		if (idFormula != null)
			filters.add(new FilterData("piezaStock.pieza.detalleFormula.formula.id", idFormula, FilterDataType.EQUALS));

		if (codigo != null)
			filters.add(new FilterData("piezaStock.pieza.codigo", codigo, FilterDataType.LIKE));

		return filters;
	}

}
