package com.condominios.acceso.config;

import com.condominios.acceso.entity.DuracionVisita;
import com.condominios.acceso.repository.DuracionVisitaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Llena las tablas de catalogo la primera vez que arranca el sistema.
 * Esto siempre se carga (aunque DATOS_SEMILLA sea false) porque el sistema los necesita.
 */
@Component
@Order(1)
@RequiredArgsConstructor
public class CatalogosIniciales implements CommandLineRunner {

    private final DuracionVisitaRepository duracionRepo;

    @Override
    public void run(String... args) {
        if (duracionRepo.count() == 0) {
            duracionRepo.saveAll(List.of(
                    new DuracionVisita("Visita rápida", 1, false),
                    new DuracionVisita("Visita normal", 4, true),
                    new DuracionVisita("Todo el día", 12, true)));
        }
    }
}
