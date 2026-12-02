package com.condominios.acceso.service;

import com.condominios.acceso.dto.DepartamentoRequest;
import com.condominios.acceso.dto.DepartamentoResponse;
import com.condominios.acceso.entity.Departamento;
import com.condominios.acceso.exception.ReglaNegocioException;
import com.condominios.acceso.repository.DepartamentoRepository;
import com.condominios.acceso.repository.ResidenteRepository;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DepartamentoService {

    private final DepartamentoRepository repo;
    private final ResidenteRepository residenteRepo;

    @Transactional
    public DepartamentoResponse crear(DepartamentoRequest req) {
        String torre = req.torre() == null ? null : req.torre().trim().toUpperCase();
        String numero = req.numero().trim();
        // no puede haber dos departamentos iguales en la misma torre
        if (repo.existsByTorreIgnoreCaseAndNumeroIgnoreCase(torre, numero)) {
            throw new ReglaNegocioException("Ya existe el departamento " + (torre == null ? "" : torre + "-") + numero);
        }
        Departamento d = new Departamento();
        d.setNumero(numero);
        d.setTorre(torre);
        d.setCapacidad(req.capacidad());
        return DepartamentoResponse.from(repo.save(d), 0);
    }

    @Transactional(readOnly = true)
    public List<DepartamentoResponse> listar() {
        return repo.findAll().stream()
                .sorted(Comparator.comparing(Departamento::etiqueta))
                .map(d -> DepartamentoResponse.from(d, residenteRepo.countByDepartamentoId(d.getId())))
                .toList();
    }
}
