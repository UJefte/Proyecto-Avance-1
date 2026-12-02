package com.condominios.acceso.dto;

import jakarta.validation.constraints.NotNull;

/** duracionId es opcional: si no se manda, se usa la visita rapida. */
public record ResolverSolicitudRequest(@NotNull Boolean aprobada, Long duracionId) {
}
