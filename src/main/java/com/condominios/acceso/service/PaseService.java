package com.condominios.acceso.service;

import com.condominios.acceso.dto.PaseResponse;
import com.condominios.acceso.dto.PaseVisitaRequest;
import com.condominios.acceso.entity.DuracionVisita;
import com.condominios.acceso.entity.PaseQR;
import com.condominios.acceso.entity.Residente;
import com.condominios.acceso.entity.TipoPase;
import com.condominios.acceso.entity.Trabajador;
import com.condominios.acceso.entity.Visita;
import com.condominios.acceso.exception.RecursoNoEncontradoException;
import com.condominios.acceso.exception.ReglaNegocioException;
import com.condominios.acceso.repository.PaseQRRepository;
import com.condominios.acceso.repository.ResidenteRepository;
import com.condominios.acceso.repository.TrabajadorRepository;
import com.condominios.acceso.repository.VisitaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaseService {

    private final PaseQRRepository paseRepo;
    private final ResidenteRepository residenteRepo;
    private final TrabajadorRepository trabajadorRepo;
    private final VisitaRepository visitaRepo;
    private final QrService qrService;

    @Transactional
    public PaseResponse crearParaResidente(Long residenteId) {
        Residente r = residenteRepo.findById(residenteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Residente", residenteId));
        // si ya tenia un pase, el viejo deja de servir (por ejemplo si lo perdio)
        paseRepo.findByResidenteIdAndTipoAndActivoTrue(residenteId, TipoPase.RESIDENTE)
                .forEach(viejo -> viejo.setActivo(false));
        PaseQR pase = nuevoPase(TipoPase.RESIDENTE);
        pase.setResidente(r);
        return PaseResponse.from(paseRepo.save(pase));
    }

    @Transactional
    public PaseResponse crearParaTrabajador(Long trabajadorId) {
        Trabajador t = trabajadorRepo.findById(trabajadorId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Trabajador", trabajadorId));
        paseRepo.findByTrabajadorIdAndActivoTrue(trabajadorId).forEach(viejo -> viejo.setActivo(false));
        PaseQR pase = nuevoPase(TipoPase.TRABAJADOR);
        pase.setTrabajador(t);
        return PaseResponse.from(paseRepo.save(pase));
    }

    @Transactional
    public PaseResponse crearParaVisita(PaseVisitaRequest req) {
        Residente anfitrion = residenteRepo.findById(req.residenteId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Residente", req.residenteId()));
        if (!req.vigenteHasta().isAfter(req.vigenteDesde())) {
            throw new ReglaNegocioException("vigenteHasta debe ser posterior a vigenteDesde");
        }
        Visita v = new Visita();
        v.setNombre(req.nombreVisitante());
        v.setCorreo(req.correoVisitante());
        v.setTipo(req.tipo());
        v.setAnfitrion(anfitrion);
        visitaRepo.save(v);

        PaseQR pase = nuevoPase(TipoPase.VISITA);
        pase.setVisita(v);
        pase.setResidente(anfitrion);
        pase.setVigenteDesde(req.vigenteDesde());
        pase.setVigenteHasta(req.vigenteHasta());
        pase.setUsosMaximos(req.usosMaximos());
        pase.setDiasPermitidos(req.diasPermitidos());
        return PaseResponse.from(paseRepo.save(pase));
    }

    /** Pase para una visita aprobada en caseta. Dura segun el tipo de estancia. */
    @Transactional
    public PaseQR crearPaseTemporal(Visita visita, DuracionVisita duracion) {
        PaseQR pase = nuevoPase(TipoPase.VISITA);
        pase.setVisita(visita);
        pase.setResidente(visita.getAnfitrion());
        pase.setVigenteDesde(LocalDateTime.now());
        pase.setVigenteHasta(LocalDateTime.now().plusHours(duracion.getHoras()));
        // visita rapida: una sola entrada. Las demas: entra y sale mientras este vigente
        pase.setUsosMaximos(duracion.isEntradasIlimitadas() ? null : 1);
        return paseRepo.save(pase);
    }

    @Transactional(readOnly = true)
    public List<PaseResponse> listar() {
        return paseRepo.findAll(Sort.by("id")).stream().map(PaseResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PaseResponse obtener(Long id) {
        return PaseResponse.from(buscar(id));
    }

    // imagen PNG del QR para mandarla al residente o imprimirla
    @Transactional(readOnly = true)
    public byte[] imagenQr(Long id) {
        return qrService.generarPng(buscar(id).getCodigo(), 300);
    }

    @Transactional
    public PaseResponse desactivar(Long id) {
        PaseQR pase = buscar(id);
        pase.setActivo(false);
        return PaseResponse.from(paseRepo.save(pase));
    }

    private PaseQR buscar(Long id) {
        return paseRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pase", id));
    }

    private PaseQR nuevoPase(TipoPase tipo) {
        PaseQR pase = new PaseQR();
        pase.setCodigo(UUID.randomUUID().toString());
        pase.setTipo(tipo);
        return pase;
    }
}
