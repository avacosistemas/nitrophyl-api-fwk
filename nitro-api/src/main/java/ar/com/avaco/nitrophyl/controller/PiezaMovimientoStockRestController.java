package ar.com.avaco.nitrophyl.controller;

import javax.annotation.Resource;
import java.util.Arrays;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import ar.com.avaco.fwk.core.component.controller.AbstractDTORestController;
import ar.com.avaco.fwk.core.component.dto.JSONResponse;
import ar.com.avaco.fwk.core.component.dto.PageDTO;
import ar.com.avaco.nitrophyl.dto.PiezaMovimientoStockDTO;
import ar.com.avaco.nitrophyl.dto.PiezaMovimientoStockFilterDTO;
import ar.com.avaco.nitrophyl.dto.PiezaMovimientoStockListadoDTO;
import ar.com.avaco.nitrophyl.dto.PiezaMovimientoStockEgresoDTO;
import ar.com.avaco.nitrophyl.domain.entities.pieza.TipoMovimientoPiezaStock;
import ar.com.avaco.nitrophyl.epservice.PiezaMovimientoStockEPService;
import ar.com.avaco.nitrophyl.filter.PiezaMovimientoStockFilter;

@RestController
public class PiezaMovimientoStockRestController
		extends AbstractDTORestController<PiezaMovimientoStockDTO, Long, PiezaMovimientoStockEPService> {

	@RequestMapping(value = "/pieza/stock/movimiento", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<JSONResponse> piezaStock(PiezaMovimientoStockFilterDTO filterDTO) {
		PageDTO<PiezaMovimientoStockListadoDTO> listFilterCount = this.service
				.listFilterCount(new PiezaMovimientoStockFilter(filterDTO), PiezaMovimientoStockListadoDTO.class);
		return OKPAGE(listFilterCount);
	}

	@RequestMapping(value = "/pieza/stock/movimiento/tipos", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<JSONResponse> tiposMovimiento() {
		return OKDATA(Arrays.asList(TipoMovimientoPiezaStock.values()));
	}

	@RequestMapping(value = "/pieza/stock/movimiento/ingreso/manual", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<JSONResponse> ingresoManual(@RequestBody PiezaMovimientoStockDTO dto) {
		this.service.registrarIngresoManual(dto);
		return OKDATA(true);
	}

	@RequestMapping(value = "/pieza/stock/movimiento/egreso/manual", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<JSONResponse> egresoManual(@RequestBody PiezaMovimientoStockEgresoDTO dto) {
		this.service.registrarEgresoManual(dto);
		return OKDATA(true);
	}

	@Resource(name = "piezaMovimientoStockEPService")
	public void setService(PiezaMovimientoStockEPService piezaMovimientoStockEPService) {
		super.service = piezaMovimientoStockEPService;
	}

}
