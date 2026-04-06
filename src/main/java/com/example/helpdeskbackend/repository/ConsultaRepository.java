package com.example.helpdeskbackend.repository;


import com.example.helpdeskbackend.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    List<Consulta> findByFuenteIgnoreCase(String fuente);
}