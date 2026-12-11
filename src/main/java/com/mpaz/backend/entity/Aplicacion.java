package com.mpaz.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/** Asignación de un instrumento a un estudiante, con su código temporal y su estado. */
@Entity
@Table(name = "aplicacion")
@Getter
@Setter
@NoArgsConstructor
public class Aplicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aplicacion")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "instrumento_id", nullable = false)
    private Instrumento instrumento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "codigo_hash", nullable = false, unique = true, length = 64)
    private String codigoHash;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "codigo_prefijo", nullable = false, length = 4)
    private String codigoPrefijo;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;

    @Column(name = "vence_en", nullable = false)
    private LocalDateTime venceEn;

    /** Minutos que el estudiante tiene para ingresar por primera vez con el código. */
    @Column(name = "vigencia_minutos", nullable = false)
    private Integer vigenciaMinutos = 30;

    @Column(nullable = false)
    private Boolean usado = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoAplicacion estado = EstadoAplicacion.PENDIENTE;

    private LocalDateTime inicio;

    private LocalDateTime fin;

    @Column(name = "puntaje_obtenido")
    private Integer puntajeObtenido;

    @Column(name = "puntaje_maximo")
    private Integer puntajeMaximo;
}
