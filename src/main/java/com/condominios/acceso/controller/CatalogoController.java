package com.condominios.acceso.controller;

import com.condominios.acceso.dto.DuracionVisitaResponse;
import com.condominios.acceso.service.CatalogoService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/catalogos")
@RequiredArgsConstructor
public class CatalogoController {

    private final CatalogoService catalogoService;

    /** Tipos de estancia que se pueden escoger al aprobar una visita. */
    @GetMapping("/duraciones")
    public List<DuracionVisitaResponse> duraciones() {
        return catalogoService.duraciones();
    }
}
