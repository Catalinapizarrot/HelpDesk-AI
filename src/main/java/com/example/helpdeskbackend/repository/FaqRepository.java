package com.example.helpdeskbackend.repository;

import com.example.helpdeskbackend.model.Faq;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FaqRepository extends JpaRepository<Faq, String> {
    List<Faq> findAllByPreguntaContainingIgnoreCase(String pregunta);
    List<Faq> findAllByCategoriaIgnoreCase(String categoria);
}