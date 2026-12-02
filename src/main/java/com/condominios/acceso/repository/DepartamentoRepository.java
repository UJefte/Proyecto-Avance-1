package com.condominios.acceso.repository;

import com.condominios.acceso.entity.Departamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartamentoRepository extends JpaRepository<Departamento, Long> {

    boolean existsByTorreIgnoreCaseAndNumeroIgnoreCase(String torre, String numero);
}
