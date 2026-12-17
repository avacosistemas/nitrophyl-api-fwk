package ar.com.avaco.nitrophyl.epservice;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.springframework.stereotype.Service;
import ar.com.avaco.nitrophyl.domain.entities.pieza.PiezaStockLote;
import ar.com.avaco.nitrophyl.domain.entities.pieza.PiezaStock;
import ar.com.avaco.nitrophyl.dto.PiezaStockDTO;
import ar.com.avaco.nitrophyl.dto.LoteStockDTO;
import ar.com.avaco.nitrophyl.dto.PiezaStockResumenDTO;
import ar.com.avaco.nitrophyl.dto.PiezaStockFilterDTO;
import ar.com.avaco.nitrophyl.service.pieza.PiezaStockService;
import ar.com.avaco.nitrophyl.service.pieza.PiezaService;
import org.springframework.beans.factory.annotation.Autowired;
import ar.com.avaco.fwk.core.component.epservice.CRUDAuditableEPBaseService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;

//@Transactional
@Service("piezaStockEPService")
public class PiezaStockEPServiceImpl extends
		CRUDAuditableEPBaseService<Long, PiezaStockDTO, PiezaStockLote, PiezaStockService> implements PiezaStockEPService {

	@Autowired
	private PiezaService piezaService;

	@Autowired
	private EntityManager entityManager;

	public PiezaStockEPServiceImpl() {
		super(PiezaStockLote.class, PiezaStockDTO.class);
	}

	@Override
	protected PiezaStockDTO convertToDto(PiezaStockLote entity) {
		PiezaStockDTO dto = super.convertToDto(entity);
		dto.setStockDisponible(entity.getStockDisponible());
		dto.setFirmaLotes(entity.getFirmaLotes());
		dto.setLotes(new java.util.ArrayList<LoteStockDTO>());
		return dto;
	}

	@Override
	public PiezaStockResumenDTO obtenerResumen(Long idPieza) {
		var pieza = piezaService.get(idPieza);
		java.util.List<PiezaStockLote> grupos = service.listarPorPieza(idPieza);
		PiezaStockResumenDTO resumen = new PiezaStockResumenDTO();
		resumen.setId(idPieza);
		resumen.setIdPieza(idPieza);
		resumen.setCodigo(pieza.getCodigo());
		resumen.setDenominacion(pieza.getDenominacion());
		PiezaStock cabecera = service.obtenerCabecera(idPieza);
		resumen.setStockFisico(cabecera == null ? 0 : cabecera.getStockFisico());
		resumen.setStockReservado(cabecera == null ? 0 : cabecera.getStockReservado());
		resumen.setStockDisponible(resumen.getStockFisico() - resumen.getStockReservado());
		resumen.setGrupos(grupos.stream().map(g -> {
			PiezaStockDTO dto = new PiezaStockDTO();
			dto.setId(g.getId());
			dto.setIdPieza(idPieza);
			dto.setCodigo(pieza.getCodigo());
			dto.setDenominacion(pieza.getDenominacion());
			dto.setStockFisico(g.getStockFisico());
			dto.setStockReservado(g.getStockReservado());
			dto.setStockDisponible(g.getStockDisponible());
			dto.setFirmaLotes(g.getFirmaLotes());
			dto.setLotes(new java.util.ArrayList<LoteStockDTO>());
			return dto;
		}).collect(java.util.stream.Collectors.toList()));
		return resumen;
	}

	@Override
	public Map<String, Object> listarConsulta(PiezaStockFilterDTO filter) {
		StringBuilder where = new StringBuilder(" WHERE p.vigente = true ");
		Map<String, Object> parameters = new LinkedHashMap<String, Object>();
		if (filter.getIdFormula() != null) {
			where.append(" AND f.id = :idFormula ");
			parameters.put("idFormula", filter.getIdFormula());
		}
		if (StringUtils.isNotBlank(filter.getCodigo())) {
			where.append(" AND lower(p.codigo) LIKE :codigo ");
			parameters.put("codigo", "%" + filter.getCodigo().trim().toLowerCase() + "%");
		}
		if (StringUtils.isNotBlank(filter.getDenominacion())) {
			where.append(" AND lower(p.denominacion) LIKE :denominacion ");
			parameters.put("denominacion", "%" + filter.getDenominacion().trim().toLowerCase() + "%");
		}

		String from = " FROM PiezaStock s JOIN s.pieza p LEFT JOIN p.tipo t "
				+ "LEFT JOIN p.detalleFormula.formula f LEFT JOIN f.material mat ";
		String countJpql = "SELECT count(s.id) " + from + where;
		Query countQuery = entityManager.createQuery(countJpql);
		parameters.forEach(countQuery::setParameter);
		Long totalReg = (Long) countQuery.getSingleResult();

		Map<String, String> sortProperties = new LinkedHashMap<String, String>();
		sortProperties.put("codigo", "p.codigo");
		sortProperties.put("denominacion", "p.denominacion");
		sortProperties.put("tipo", "t.nombre");
		sortProperties.put("material", "mat.nombre");
		sortProperties.put("formula", "f.nombre");
		sortProperties.put("stockFisico", "s.stockFisico");
		sortProperties.put("stockReservado", "s.stockReservado");
		String sortProperty = sortProperties.getOrDefault(filter.getIdx(), "p.codigo");
		String direction = Boolean.FALSE.equals(filter.getAsc()) ? "DESC" : "ASC";

		String selectJpql = "SELECT s.id, p.id, p.codigo, p.denominacion, t.nombre, mat.nombre, "
				+ "f.nombre, f.id, s.stockFisico, s.stockReservado, s.fechaActualizacion "
				+ from + where + " ORDER BY " + sortProperty + " " + direction + ", p.id ASC";
		Query query = entityManager.createQuery(selectJpql);
		parameters.forEach(query::setParameter);
		int page = filter.getPage() == null || filter.getPage() < 0 ? 0 : filter.getPage();
		int pageSize = filter.getPageSize() == null || filter.getPageSize() <= 0 ? 10 : filter.getPageSize();
		query.setFirstResult(page * pageSize);
		query.setMaxResults(pageSize);

		List<PiezaStockDTO> list = new ArrayList<PiezaStockDTO>();
		for (Object[] row : (List<Object[]>) query.getResultList()) {
			PiezaStockDTO dto = new PiezaStockDTO();
			dto.setId((Long) row[0]);
			dto.setIdPieza((Long) row[1]);
			dto.setCodigo((String) row[2]);
			dto.setDenominacion((String) row[3]);
			dto.setTipo((String) row[4]);
			dto.setMaterial((String) row[5]);
			dto.setFormula((String) row[6]);
			dto.setIdFormula((Long) row[7]);
			dto.setStockFisico((Integer) row[8]);
			dto.setStockReservado((Integer) row[9]);
			dto.setStockDisponible(dto.getStockFisico() - dto.getStockReservado());
			dto.setFirmaLotes("");
			dto.setLotes(new ArrayList<LoteStockDTO>());
			if (row[10] instanceof java.util.Date)
				dto.setFechaActualizacion((java.util.Date) row[10]);
			list.add(dto);
		}

		Map<String, Object> result = new LinkedHashMap<String, Object>();
		result.put("list", list);
		result.put("totalReg", totalReg);
		result.put("pageSize", pageSize);
		result.put("page", page);
		return result;
	}

	@Override
	public java.util.List<PiezaStockDTO> listarPorLote(String codigoLote) {
		return service.listarPorLote(codigoLote).stream().map(this::convertToDto).collect(java.util.stream.Collectors.toList());
	}

	@Override
	@Resource(name = "piezaStockService")
	protected void setService(PiezaStockService service) {
		this.service = service;
	}

}
