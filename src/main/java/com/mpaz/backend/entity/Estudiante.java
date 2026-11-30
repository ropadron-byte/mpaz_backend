package com.mpaz.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Estudiante ficticio: solo identificador y curso, nunca nombre ni RUT real. */
@Entity
@Table(name = "estudiante")
@Getter
@Setter
@NoArgsConstructor
public class Estudiante {

    @Id
    @Column(name = "id_estudiante", length = 10)
    private String id;

    @Column(nullable = false, length = 20)
    private String curso;
}
