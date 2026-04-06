package com.example.helpdeskbackend.service;
import com.example.helpdeskbackend.model.Consulta;
import com.example.helpdeskbackend.repository.ConsultaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConsultaService {

    @Autowired
    private ConsultaRepository consultaRepository;

    public List<Consulta> listarConsultas() {
        return consultaRepository.findAll();
    }

    public List<Consulta> listarConsultasPorFuente(String fuente) {
        return consultaRepository.findByFuenteIgnoreCase(fuente);
    }
}