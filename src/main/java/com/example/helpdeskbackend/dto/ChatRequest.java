package com.example.helpdeskbackend.dto;

public class ChatRequest {

    private String mensaje;

    public ChatRequest() {
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}