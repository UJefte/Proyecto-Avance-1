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

@Entity
@Table(name = "departamentos")
@Getter
@Setter
@NoArgsConstructor
public class Departamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String numero;

    private String torre;

    /** Cuantos residentes caben como maximo. Si viene vacio se toma 4. */
    private Integer capacidad;

    public int capacidadReal() {
        return capacidad == null ? CAPACIDAD_DEFAULT : capacidad;
    }

    public static final int CAPACIDAD_DEFAULT = 4;

    public String etiqueta() {
        return torre == null || torre.isBlank() ? numero : torre + "-" + numero;
    }
}
