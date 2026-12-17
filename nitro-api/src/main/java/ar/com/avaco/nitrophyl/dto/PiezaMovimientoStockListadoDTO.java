/**
 * 
 */
package ar.com.avaco.nitrophyl.dto;

import org.hibernate.criterion.ProjectionList;
import org.hibernate.criterion.Projections;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.Type;

import ar.com.avaco.fwk.core.component.dto.entity.DTOAuditableEntity;
import ar.com.avaco.nitrophyl.domain.entities.pieza.TipoMovimientoPiezaStock;
import ar.com.avaco.nitrophyl.domain.entities.pieza.DireccionMovimientoStock;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class PiezaMovimientoStockListadoDTO extends DTOAuditableEntity<Long> {

	private Long id;

	private String piezaNombre;

	private String formula;

	private Integer cantidad;

	private String fecha;

	private String observacion;

	private TipoMovimientoPiezaStock origen;

	@JsonProperty("direccion")
	public DireccionMovimientoStock getDireccion() {
		return origen == null ? null : origen.getDireccion();
	}

	@Override
	public ProjectionList getProjections() {
		return Projections.projectionList().add(Projections.property("id"), "id")
				.add(Projections.property("piezaStockLote.piezaStock.pieza.denominacion"), "piezaNombre")
				.add(Projections.property("piezaStockLote.piezaStock.pieza.detalleFormula.formula.nombre"), "formula")
				.add(Projections.property("cantidad"), "cantidad")
				.add(Projections.property("observacion"), "observacion")
				.add(Projections.sqlProjection("to_char({alias}.FECHA, 'DD/MM/YYYY') as fecha", new String[] { "fecha" },
						new Type[] { StandardBasicTypes.STRING }))
				.add(Projections.property("origen"), "origen");
	}

}
