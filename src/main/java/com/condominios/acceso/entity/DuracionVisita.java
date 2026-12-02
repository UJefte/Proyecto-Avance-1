package com.condominios.acceso.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Catalogo de tipos de estancia para las visitas que llegan sin pase
 * (visita rapida, visita normal, todo el dia). Vive en su propia tabla
 * para poder cambiarlo sin tocar el codigo.
 */
@Entity
@Table(name = "duraciones_visita")
@Getter
@Setter
@NoArgsConstructor
public class DuracionVisita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    /** Cuantas horas dura el pase desde que se aprueba. */
    @Column(nullable = false)
    private int horas;

    /** true = puede entrar y salir las veces que quiera mientras el pase este vigente. */
    @Column(nullable = false)
    private boolean entradasIlimitadas;

    public DuracionVisita(String nombre, int horas, boolean entradasIlimitadas) {
        this.nombre = nombre;
        this.horas = horas;
        this.entradasIlimitadas = entradasIlimitadas;
    }
}
