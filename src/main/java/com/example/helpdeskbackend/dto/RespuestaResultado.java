package com.example.helpdeskbackend.dto;

public class RespuestaResultado {

    private String respuesta;
    private String fuente;

    public RespuestaResultado() {
    }

    public RespuestaResultado(String respuesta, String fuente) {
        this.respuesta = respuesta;
        this.fuente = fuente;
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

}