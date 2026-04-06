package com.example.helpdeskbackend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "consulta")
public class Consulta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String pregunta;

    @Column(columnDefinition = "TEXT")
    private String respuesta;

    private String fuente;

    private LocalDateTime fecha;

    public Consulta() {
    }

    public Consulta(String pregunta, String respuesta, String fuente, LocalDateTime fecha) {
        this.pregunta = pregunta;
        this.respuesta = respuesta;
        this.fuente = fuente;
        this.fecha = fecha;
    }

    public Long getId() {
        return id;
    }

    public String getPregunta() {
        return pregunta;
    }

    public void setPregunta(String pregunta) {
        this.pregunta = pregunta;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public void setRespuesta(String respuesta) {
        this.respuesta = respuesta;
    }

    public String getFuente() {
        return fuente;
    }

    public void setFuente(String fuente) {
        this.fuente = fuente;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}