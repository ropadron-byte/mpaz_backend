package com.mpaz.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Alternativa de respuesta compartida por todas las preguntas de un instrumento. */
@Entity
@Table(name = "opcion_instrumento")
@Getter
@Setter
@NoArgsConstructor
public class OpcionInstrumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_opcion")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "instrumento_id", nullable = false)
    private Instrumento instrumento;

    @Column(nullable = false)
    private Integer orden;

    @Column(nullable = false, length = 100)
    private String texto;

    @Column(nullable = false)
    private Integer puntos = 0;
}
