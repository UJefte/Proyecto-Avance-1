package com.condominios.acceso.config;

import com.condominios.acceso.dto.DepartamentoRequest;
import com.condominios.acceso.dto.PaseVisitaRequest;
import com.condominios.acceso.dto.ResidenteRequest;
import com.condominios.acceso.dto.TrabajadorRequest;
import com.condominios.acceso.entity.TipoVisita;
import com.condominios.acceso.repository.DepartamentoRepository;
import com.condominios.acceso.service.DepartamentoService;
import com.condominios.acceso.service.PaseService;
import com.condominios.acceso.service.ResidenteService;
import com.condominios.acceso.service.TrabajadorService;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Carga datos de ejemplo la primera vez que arranca el sistema,
 * asi la base no esta vacia para la demo ni para las pruebas.
 * Se apaga con DATOS_SEMILLA=false.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.datos-semilla", havingValue = "true")
@Order(2) // despues de los catalogos
public class DatosSemilla implements CommandLineRunner {

    private final DepartamentoRepository departamentoRepo;
    private final DepartamentoService departamentoService;
    private final ResidenteService residenteService;
    private final TrabajadorService trabajadorService;
    private final PaseService paseService;

    @Override
    public void run(String... args) {
        // si ya hay departamentos, ya se cargaron antes
        if (departamentoRepo.count() > 0) {
            return;
        }

        // departamentos (torre, numero, capacidad)
        Long a101 = depto("A", "101", 4);
        depto("A", "102", 3);
        Long a201 = depto("A", "201", 4);
        depto("B", "101", 2);
        Long b102 = depto("B", "102", 4);
        Long ph1 = depto("PH", "1", 6);

        // residentes
        Long ana = residente("Ana López", "ana.lopez@correo.com", a101);
        Long roberto = residente("Roberto López", "roberto.lopez@correo.com", a101);
        Long luis = residente("Luis Hernández", "luis.hernandez@correo.com", b102);
        Long mariana = residente("Mariana Castillo", "mariana.castillo@correo.com", ph1);
        Long daniel = residente("Daniel Ortega", "daniel.ortega@correo.com", a201);

        // trabajadores con su horario
        Long pedro = trabajador("Pedro Ramírez", "Jardinero", 7, 18);
        Long rosa = trabajador("Rosa Jiménez", "Limpieza", 8, 16);
        Long sergio = trabajador("Sergio Vega", "Vigilante nocturno", 22, 6);

        // un pase para cada quien
        for (Long id : new Long[]{ana, roberto, luis, mariana, daniel}) {
            paseService.crearParaResidente(id);
        }
        for (Long id : new Long[]{pedro, rosa, sergio}) {
            paseService.crearParaTrabajador(id);
        }

        // una visita con pase de un solo uso, valido hoy y mañana
        paseService.crearParaVisita(new PaseVisitaRequest("Carlos Ruiz", "carlos.ruiz@correo.com", TipoVisita.VISITA,
                ana, LocalDate.now().atStartOfDay(), LocalDate.now().plusDays(1).atTime(23, 59), 1, null));

        log.info("Datos de ejemplo cargados: 6 departamentos, 5 residentes, 3 trabajadores y sus pases");
    }

    private Long depto(String torre, String numero, int capacidad) {
        return departamentoService.crear(new DepartamentoRequest(numero, torre, capacidad)).id();
    }

    private Long residente(String nombre, String correo, Long departamentoId) {
        return residenteService.crear(new ResidenteRequest(nombre, correo, departamentoId)).id();
    }

    private Long trabajador(String nombre, String puesto, int entra, int sale) {
        return trabajadorService.crear(new TrabajadorRequest(nombre, puesto, LocalTime.of(entra, 0), LocalTime.of(sale, 0))).id();
    }
}
