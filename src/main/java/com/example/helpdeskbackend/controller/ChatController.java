package com.example.helpdeskbackend.controller;
import com.example.helpdeskbackend.dto.ChatRequest;
import com.example.helpdeskbackend.dto.ChatResponse;
import com.example.helpdeskbackend.service.FaqService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.helpdeskbackend.dto.ChatRequest;
import com.example.helpdeskbackend.dto.ChatResponse;
import com.example.helpdeskbackend.service.FaqService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private FaqService faqService;

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {

        String mensajeOriginal = request.getMensaje();
        String mensajeUsuario = mensajeOriginal.toLowerCase();

        boolean tieneSaludo = mensajeUsuario.contains("hola")
                || mensajeUsuario.contains("buenas")
                || mensajeUsuario.contains("buenos días")
                || mensajeUsuario.contains("buenas tardes");

        String preguntaLimpia = mensajeOriginal
                .replace("Hola,", "")
                .replace("Hola", "")
                .replace("hola,", "")
                .replace("hola", "")
                .replace("Buenas,", "")
                .replace("Buenas", "")
                .replace("buenas,", "")
                .replace("buenas", "")
                .trim();

        String mensajeBase = faqService.obtenerRespuesta(preguntaLimpia);
        String categoria = faqService.clasificarPregunta(preguntaLimpia);

        String fuente = faqService.esRespuestaFaq(preguntaLimpia) ? "FAQ" : "IA";
        String accion = faqService.obtenerAccionPorCategoria(categoria);
        String link = faqService.obtenerLinkPorCategoria(categoria);

        String mensajeFinal = tieneSaludo
                ? "Hola, te ayudo con eso. " + mensajeBase
                : mensajeBase;

        return new ChatResponse(mensajeFinal, fuente, accion, link);
    }
}