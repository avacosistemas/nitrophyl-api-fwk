package ar.com.avaco.nitrophyl.epservice;

import java.time.LocalDate;

import javax.annotation.Resource;
import javax.transaction.Transactional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ar.com.avaco.fwk.core.component.epservice.CRUDAuditableEPBaseService;
import ar.com.avaco.fwk.core.exception.ErrorValidationException;
import ar.com.avaco.nitrophyl.domain.entities.lote.EstadoLote;
import ar.com.avaco.nitrophyl.domain.entities.lote.Lote;
import ar.com.avaco.nitrophyl.domain.entities.pieza.TipoMovimientoPiezaStock;
import ar.com.avaco.nitrophyl.domain.entities.pieza.Pieza;
import ar.com.avaco.nitrophyl.domain.entities.pieza.PiezaStockLote;
import ar.com.avaco.nitrophyl.domain.entities.pieza.PiezaStockLoteMovimiento;
import ar.com.avaco.nitrophyl.dto.PiezaMovimientoStockDTO;
import ar.com.avaco.nitrophyl.dto.PiezaMovimientoStockEgresoDTO;
import ar.com.avaco.nitrophyl.service.lote.LoteService;
import ar.com.avaco.nitrophyl.service.pieza.PiezaMovimientoStockService;
import ar.com.avaco.nitrophyl.service.pieza.PiezaService;
import ar.com.avaco.nitrophyl.service.pieza.PiezaStockService;

//@Transactional
@Service("piezaMovimientoStockEPService")
public class PiezaMovimientoStockEPServiceImpl extends
		CRUDAuditableEPBaseService<Long, PiezaMovimientoStockDTO, PiezaStockLoteMovimiento, PiezaMovimientoStockService>
		implements PiezaMovimientoStockEPService {

	@Autowired
	private PiezaStockService piezaStockService;

	@Autowired
	private LoteService loteService;

	@Autowired
	private PiezaService piezaService;
	
	public PiezaMovimientoStockEPServiceImpl() {
		super(PiezaStockLoteMovimiento.class, PiezaMovimientoStockDTO.class);
	}

	@Override
	@Resource(name = "piezaMovimientoStockService")
	protected void setService(PiezaMovimientoStockService service) {
		this.service = service;
	}

	@Override
	public void registrarIngresoManual(Long idPieza, Integer cantidad, LocalDate fecha, String observacion) {
		PiezaMovimientoStockDTO dto = PiezaMovimientoStockDTO.builder().idPieza(idPieza).cantidad(cantidad)
				.fecha(fecha).observacion(observacion).origen(TipoMovimientoPiezaStock.INGRESO_MANUAL).build();
		registrarIngresoManual(dto);
	}

	@Override
	@Transactional
	public void registrarIngresoManual(PiezaMovimientoStockDTO dto) {
		if (dto.getCantidad() == null || dto.getCantidad() <= 0 || dto.getIdPieza() == null
				|| dto.getFecha() == null || StringUtils.isBlank(dto.getObservacion()))
			throw new ErrorValidationException("Indique pieza, cantidad positiva, fecha y observación", null);
		TipoMovimientoPiezaStock origen = dto.getOrigen() == TipoMovimientoPiezaStock.DEVOLUCION_CLIENTE
				? TipoMovimientoPiezaStock.DEVOLUCION_CLIENTE : TipoMovimientoPiezaStock.INGRESO_MANUAL;
		Pieza pieza = piezaService.get(dto.getIdPieza());
		PiezaStockLoteMovimiento pms = PiezaStockLoteMovimiento.builder().fecha(dto.getFecha())
				.cantidad(dto.getCantidad()).observacion(dto.getObservacion().trim()).origen(origen).build();
		java.util.List<String> codigosLote = new java.util.ArrayList<String>();
		if (dto.getIdLotesOrigen() != null) {
			for (Long idLote : dto.getIdLotesOrigen()) {
				Lote lote = loteService.get(idLote);
				if ((lote.getEstado() != EstadoLote.APROBADO && lote.getEstado() != EstadoLote.APROBADO_OBSERVADO)
						|| !lote.getFormula().getId().equals(pieza.getDetalleFormula().getFormula().getId()))
					throw new ErrorValidationException("Todos los lotes deben estar aprobados y corresponder a la fórmula de la pieza", null);
				codigosLote.add(lote.getNroLote());
			}
		}
		String firmaLotes = codigosLote.stream().filter(StringUtils::isNotBlank).map(String::trim)
				.distinct().sorted().collect(java.util.stream.Collectors.joining(","));
		PiezaStockLote saldo = piezaStockService.ingresar(dto.getIdPieza(), firmaLotes, dto.getCantidad());
		pms.setPiezaStockLote(saldo);
		this.service.save(pms);
	}

	@Override
	@Transactional
	public void registrarEgresoManual(PiezaMovimientoStockEgresoDTO dto) {
		if (dto == null || dto.getIdPieza() == null || dto.getFecha() == null
				|| StringUtils.isBlank(dto.getObservacion()) || dto.getCantidad() == null || dto.getCantidad() <= 0
				|| dto.getAsignaciones() == null || dto.getAsignaciones().isEmpty())
			throw new ErrorValidationException("Indique pieza, cantidad, fecha, motivo y lotes a descontar", null);

		Pieza pieza = piezaService.get(dto.getIdPieza());
		java.util.Set<Long> lotesProcesados = new java.util.HashSet<Long>();
		long cantidadAsignada = 0;
		for (PiezaMovimientoStockEgresoDTO.Asignacion asignacion : dto.getAsignaciones()) {
			if (asignacion == null || asignacion.getIdPiezaStockLote() == null || asignacion.getCantidad() == null
					|| asignacion.getCantidad() <= 0)
				throw new ErrorValidationException("Cada lote debe tener una cantidad positiva", null);
			if (!lotesProcesados.add(asignacion.getIdPiezaStockLote()))
				throw new ErrorValidationException("No repita el mismo lote en las asignaciones", null);
			cantidadAsignada += asignacion.getCantidad();
		}
		if (cantidadAsignada != dto.getCantidad())
			throw new ErrorValidationException("La suma de las cantidades por lote debe coincidir con la cantidad total", null);

		java.util.List<PiezaStockLote> saldos = new java.util.ArrayList<PiezaStockLote>();
		for (PiezaMovimientoStockEgresoDTO.Asignacion asignacion : dto.getAsignaciones()) {
			PiezaStockLote saldo = piezaStockService.get(asignacion.getIdPiezaStockLote());
			if (!saldo.getPiezaStock().getPieza().getId().equals(pieza.getId()))
				throw new ErrorValidationException("El lote indicado no pertenece a la pieza seleccionada", null);
			saldos.add(saldo);
		}

		for (int i = 0; i < dto.getAsignaciones().size(); i++) {
			PiezaMovimientoStockEgresoDTO.Asignacion asignacion = dto.getAsignaciones().get(i);
			PiezaStockLote saldo = saldos.get(i);
			piezaStockService.aplicarVariaciones(saldo.getId(), -asignacion.getCantidad(), 0);
			this.service.save(PiezaStockLoteMovimiento.builder().piezaStockLote(saldo).fecha(dto.getFecha())
					.cantidad(asignacion.getCantidad()).observacion(dto.getObservacion().trim())
					.origen(TipoMovimientoPiezaStock.AJUSTE).build());
		}
	}

}
