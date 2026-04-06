package com.example.helpdeskbackend.dto;

public class ChatResponse {

    private String mensaje;
    private String fuente;
    private String accion;
    private String link;

    public ChatResponse() {
    }

    public ChatResponse(String mensaje, String fuente, String accion, String link) {
        this.mensaje = mensaje;
        this.fuente = fuente;
        this.accion = accion;
        this.link = link;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getFuente() {
        return fuente;
    }

    public void setFuente(String fuente) {
        this.fuente = fuente;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }
}