package com.condominios.acceso.service;

import com.condominios.acceso.dto.DuracionVisitaResponse;
import com.condominios.acceso.entity.DuracionVisita;
import com.condominios.acceso.exception.RecursoNoEncontradoException;
import com.condominios.acceso.repository.DuracionVisitaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CatalogoService {

    private final DuracionVisitaRepository duracionRepo;

    @Transactional(readOnly = true)
    public List<DuracionVisitaResponse> duraciones() {
        return duracionRepo.findAll(Sort.by("horas")).stream().map(DuracionVisitaResponse::from).toList();
    }

    /** Si no se escoge ninguna, se usa la mas corta (visita rapida). */
    @Transactional(readOnly = true)
    public DuracionVisita duracionOPorDefecto(Long id) {
        if (id == null) {
            return duracionRepo.findAll(Sort.by("horas")).get(0);
        }
        return duracionRepo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Duracion de visita", id));
    }
}
