package com.mpaz.backend.entity;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Material que el psicólogo crea y aplica: cuestionario o escala simulada. */
@Entity
@Table(name = "instrumento")
@Getter
@Setter
@NoArgsConstructor
public class Instrumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_instrumento")
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String tipo;

    @Column(name = "nivel_edad", nullable = false, length = 100)
    private String nivelEdad;

    @Column(nullable = false)
    private Integer minutos;

    @Column(name = "escala_texto", nullable = false, length = 150)
    private String escalaTexto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoInstrumento estado;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(nullable = false, columnDefinition = "TEXT")
    private String instrucciones;

    @Column(name = "permite_puntaje", nullable = false)
    private Boolean permitePuntaje = false;

    @Column(name = "regla_descripcion", length = 500)
    private String reglaDescripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creado_por")
    private Usuario creadoPor;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;

    @OneToMany(mappedBy = "instrumento", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    private List<OpcionInstrumento> opciones = new ArrayList<>();

    @OneToMany(mappedBy = "instrumento", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    private List<Pregunta> preguntas = new ArrayList<>();

    public void agregarOpcion(OpcionInstrumento opcion) {
        opcion.setInstrumento(this);
        this.opciones.add(opcion);
    }

    public void agregarPregunta(Pregunta pregunta) {
        pregunta.setInstrumento(this);
        this.preguntas.add(pregunta);
    }
}
