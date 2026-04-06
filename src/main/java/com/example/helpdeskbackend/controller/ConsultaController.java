package com.example.helpdeskbackend.controller;

import com.example.helpdeskbackend.model.Consulta;
import com.example.helpdeskbackend.service.ConsultaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/consulta")
public class ConsultaController {

    @Autowired
    private ConsultaService consultaService;

    @GetMapping
    public List<Consulta> listarConsultas(@RequestParam(required = false) String fuente) {
        if (fuente != null && !fuente.isBlank()) {
            return consultaService.listarConsultasPorFuente(fuente);
        }
        return consultaService.listarConsultas();
    }
}