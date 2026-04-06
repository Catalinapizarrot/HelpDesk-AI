package com.example.helpdeskbackend.controller;

import com.example.helpdeskbackend.model.Faq;
import com.example.helpdeskbackend.service.FaqService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/faq")
public class FaqController {

    @Autowired
    private FaqService faqService;

    @GetMapping
    public List<Faq> listarFaq() {
        return faqService.listarFaq();
    }

    @PostMapping
    public Faq guardarFaq(@RequestBody Faq faq) {
        return faqService.guardarFaq(faq);
    }

    @GetMapping("/buscar")
    public Faq buscarPorPregunta(@RequestParam String pregunta) {
        return faqService.buscarPorPregunta(pregunta);
    }

    @GetMapping("/responder")
    public String responder(@RequestParam String pregunta) {
        return faqService.obtenerRespuesta(pregunta);
    }
}