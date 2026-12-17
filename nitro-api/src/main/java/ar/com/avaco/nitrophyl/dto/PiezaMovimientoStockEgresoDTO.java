package ar.com.avaco.nitrophyl.dto;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class PiezaMovimientoStockEgresoDTO {
	private Long idPieza;
	private Integer cantidad;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
	private LocalDate fecha;

	private String observacion;
	private List<Asignacion> asignaciones;

	@Data
	public static class Asignacion {
		private Long idPiezaStockLote;
		private Integer cantidad;
	}
}
