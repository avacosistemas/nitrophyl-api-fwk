package ar.com.avaco.nitrophyl.dto;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;

import ar.com.avaco.fwk.core.component.dto.entity.DTOAuditableEntity;
import ar.com.avaco.nitrophyl.domain.entities.pieza.TipoMovimientoStockInsumo;
import ar.com.avaco.nitrophyl.domain.entities.pieza.insumo.UnidadMedida;

public class InsumoStockHistorialDTO extends DTOAuditableEntity<Long> {

	private Long id;

	private Long idInsumo;

	@DateTimeFormat(pattern = "dd/MM/yyyy")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
	private Date fecha;

	private Double cantidad;

	private TipoMovimientoStockInsumo tipo;

	private String observaciones;

	private UnidadMedida unidadMedida;

	public UnidadMedida getUnidadMedida() {
		return unidadMedida;
	}

	public void setUnidadMedida(UnidadMedida unidadMedida) {
		this.unidadMedida = unidadMedida;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getIdInsumo() {
		return idInsumo;
	}

	public void setIdInsumo(Long idInsumo) {
		this.idInsumo = idInsumo;
	}

	public Date getFecha() {
		return fecha;
	}

	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}

	public Double getCantidad() {
		return cantidad;
	}

	public void setCantidad(Double cantidad) {
		this.cantidad = cantidad;
	}

	public TipoMovimientoStockInsumo getTipo() {
		return tipo;
	}

	public void setTipo(TipoMovimientoStockInsumo tipo) {
		this.tipo = tipo;
	}

	public String getObservaciones() {
		return observaciones;
	}

	public void setObservaciones(String observaciones) {
		this.observaciones = observaciones;
	}

}
