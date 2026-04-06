package com.example.helpdeskbackend.service;


import com.example.helpdeskbackend.model.Consulta;
import com.example.helpdeskbackend.model.Faq;
import com.example.helpdeskbackend.repository.ConsultaRepository;
import com.example.helpdeskbackend.repository.FaqRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FaqService {

    @Autowired
    private FaqRepository faqRepository;

    @Autowired
    private ConsultaRepository consultaRepository;

    private String escaparJson(String texto) {
        return texto
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", " ")
                .replace("\r", " ");
    }

    public List<Faq> listarFaq() {
        return faqRepository.findAll();
    }

    public Faq guardarFaq(Faq faq) {
        return faqRepository.save(faq);
    }

    public Faq buscarPorPregunta(String pregunta) {
        List<Faq> coincidencias = faqRepository.findAllByPreguntaContainingIgnoreCase(pregunta);
        return coincidencias.isEmpty() ? null : obtenerMejorCoincidencia(coincidencias, pregunta);
    }

    public String obtenerRespuesta(String pregunta) {
        String respuesta;
        String fuente;

        try {
            String texto = normalizarTexto(pregunta);

            if (texto.isBlank()) {
                respuesta = "Por favor escribe tu consulta para poder ayudarte.";
                fuente = "SISTEMA";
                guardarConsulta(pregunta, respuesta, fuente);
                return respuesta;
            }

            if (esSaludo(texto)) {
                respuesta = "Hola, soy el asistente de soporte TI de DUOC UC. Puedo ayudarte con contraseña, correo institucional, teléfono y plataformas.";
                fuente = "SISTEMA";
                guardarConsulta(pregunta, respuesta, fuente);
                return respuesta;
            }

            if (esAgradecimiento(texto)) {
                respuesta = "De nada. Si necesitas ayuda con contraseña, correo institucional, teléfono o plataformas, escribe tu consulta.";
                fuente = "SISTEMA";
                guardarConsulta(pregunta, respuesta, fuente);
                return respuesta;
            }

            if (esDespedida(texto)) {
                respuesta = "Hasta luego. Si necesitas soporte TI, aquí estaré para ayudarte.";
                fuente = "SISTEMA";
                guardarConsulta(pregunta, respuesta, fuente);
                return respuesta;
            }

            if (texto.length() < 3) {
                respuesta = "Por favor escribe una consulta más específica para poder ayudarte.";
                fuente = "SISTEMA";
                guardarConsulta(pregunta, respuesta, fuente);
                return respuesta;
            }

            String categoria = clasificarPregunta(texto);
            Faq faq = null;

            if (!"otro".equals(categoria)) {
                List<Faq> faqs = faqRepository.findAllByCategoriaIgnoreCase(categoria);
                if (!faqs.isEmpty()) {
                    faq = obtenerMejorCoincidencia(faqs, pregunta);
                }
            }

            if (faq != null) {
                respuesta = faq.getRespuesta();

                if (faq.getLink() != null && !faq.getLink().isBlank()) {
                    respuesta += "\nMás información: " + faq.getLink();
                }

                fuente = "FAQ";
                guardarConsulta(pregunta, respuesta, fuente);
                return respuesta;
            }

            List<Faq> coincidencias = faqRepository.findAllByPreguntaContainingIgnoreCase(pregunta);

            if (!coincidencias.isEmpty()) {
                faq = obtenerMejorCoincidencia(coincidencias, pregunta);

                if (faq != null) {
                    respuesta = faq.getRespuesta();

                    if (faq.getLink() != null && !faq.getLink().isBlank()) {
                        respuesta += "\nMás información: " + faq.getLink();
                    }

                    fuente = "FAQ";
                    guardarConsulta(pregunta, respuesta, fuente);
                    return respuesta;
                }
            }

            if (!pareceConsultaSoporte(texto)) {
                respuesta = "Puedo ayudarte con consultas de soporte TI relacionadas con contraseña, correo institucional, teléfono, plataformas, wifi y acceso. Escribe tu consulta de forma más específica.";
                fuente = "SISTEMA";
                guardarConsulta(pregunta, respuesta, fuente);
                return respuesta;
            }

            respuesta = llamarOllama(pregunta);

            if (respuesta == null || respuesta.isBlank()) {
                respuesta = "No fue posible procesar tu solicitud en este momento. Intenta nuevamente.";
                fuente = "SISTEMA";
            } else {
                fuente = "IA";
            }

            guardarConsulta(pregunta, respuesta, fuente);
            return respuesta;

        } catch (Exception e) {
            respuesta = "No fue posible procesar tu solicitud en este momento. Intenta nuevamente.";
            fuente = "SISTEMA";
            guardarConsulta(pregunta, respuesta, fuente);
            return respuesta;
        }
    }

    public String clasificarPregunta(String pregunta) {
        String texto = normalizarTexto(pregunta);

        if (texto.contains("contrasena") || texto.contains("clave") || texto.contains("password")) {
            return "contrasena";
        }

        if (texto.contains("correo") || texto.contains("mail") || texto.contains("outlook")) {
            return "correo";
        }

        if (texto.contains("telefono") || texto.contains("numero") || texto.contains("celular")) {
            return "telefono";
        }

        if (texto.contains("plataforma") || texto.contains("campus") || texto.contains("portal")) {
            return "plataforma";
        }

        if (texto.contains("wifi")) {
            return "wifi";
        }

        if (texto.contains("mfa") || texto.contains("verificacion")) {
            return "mfa";
        }

        return "otro";
    }

    public String normalizarTexto(String texto) {
        if (texto == null) {
            return "";
        }

        String textoNormalizado = Normalizer.normalize(texto, Normalizer.Form.NFD);
        textoNormalizado = textoNormalizado.replaceAll("\\p{M}", "");
        return textoNormalizado.toLowerCase().trim();
    }

    public String llamarOllama(String pregunta) {
        HttpURLConnection conn = null;
        long inicio = System.currentTimeMillis();

        try {
            URL url = new URL("http://localhost:11434/api/generate");
            conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(30000);

            String prompt = "Eres soporte TI nivel 1. "
                    + "Responde breve, claro y directo en máximo 2 líneas. "
                    + "Solo responde sobre contraseñas, correo institucional, teléfono, plataformas, wifi y acceso. "
                    + "Si no corresponde, responde exactamente: Puedo ayudarte solo con soporte TI institucional de DUOC UC. "
                    + "Pregunta: " + pregunta;

            String jsonInput = "{"
                    + "\"model\":\"llama3.2:1b\","
                    + "\"prompt\":\"" + escaparJson(prompt) + "\","
                    + "\"stream\":false,"
                    + "\"options\":{"
                    + "\"num_predict\":60,"
                    + "\"temperature\":0.1"
                    + "}"
                    + "}";

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonInput.getBytes(StandardCharsets.UTF_8));
                os.flush();
            }

            int status = conn.getResponseCode();

            BufferedReader br;
            if (status >= 200 && status < 300) {
                br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)
                );
            } else {
                br = new BufferedReader(
                        new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8)
                );
            }

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }

            String resultado = response.toString();

            if (status < 200 || status >= 300) {
                return "No fue posible procesar tu solicitud en este momento. Intenta nuevamente.";
            }

            int start = resultado.indexOf("\"response\":\"");
            if (start == -1) {
                return "No fue posible procesar tu solicitud en este momento. Intenta nuevamente.";
            }

            start += 12;
            int end = resultado.indexOf("\",\"done\"", start);

            if (end == -1) {
                return "No fue posible procesar tu solicitud en este momento. Intenta nuevamente.";
            }

            String respuesta = resultado.substring(start, end)
                    .replace("\\n", "\n")
                    .replace("\\\"", "\"")
                    .trim();

            if (respuesta.isBlank()) {
                return "No fue posible procesar tu solicitud en este momento. Intenta nuevamente.";
            }

            long fin = System.currentTimeMillis();
            System.out.println("Tiempo IA: " + (fin - inicio) + " ms");

            return respuesta;

        } catch (Exception e) {
            return "No fue posible procesar tu solicitud en este momento. Intenta nuevamente.";
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    public boolean esRespuestaFaq(String pregunta) {
        String categoria = clasificarPregunta(pregunta);

        if (!"otro".equals(categoria)) {
            List<Faq> faqs = faqRepository.findAllByCategoriaIgnoreCase(categoria);
            if (!faqs.isEmpty()) {
                return true;
            }
        }

        List<Faq> coincidencias = faqRepository.findAllByPreguntaContainingIgnoreCase(pregunta);
        return !coincidencias.isEmpty();
    }

    public String obtenerAccionPorCategoria(String categoria) {
        if (categoria == null) return null;

        return switch (categoria.toLowerCase()) {
            case "contrasena" -> "Cambiar contraseña";
            case "correo" -> "Actualizar correo personal";
            case "telefono" -> "Actualizar teléfono";
            case "wifi" -> "Ver acceso WiFi";
            case "mfa" -> "Ver verificación en 2 pasos";
            default -> null;
        };
    }

    public String obtenerLinkPorCategoria(String categoria) {
        if (categoria == null || "otro".equalsIgnoreCase(categoria)) {
            return null;
        }

        List<Faq> faqs = faqRepository.findAllByCategoriaIgnoreCase(categoria);
        if (!faqs.isEmpty()) {
            Faq faq = faqs.get(0);
            if (faq.getLink() != null && !faq.getLink().isBlank()) {
                return faq.getLink();
            }
        }

        return null;
    }

    private void guardarConsulta(String pregunta, String respuesta, String fuente) {
        Consulta consulta = new Consulta();
        consulta.setPregunta(pregunta);
        consulta.setRespuesta(respuesta);
        consulta.setFuente(fuente);
        consulta.setFecha(LocalDateTime.now());
        consultaRepository.save(consulta);
    }

    private boolean esSaludo(String texto) {
        return texto.equals("hola")
                || texto.equals("buenas")
                || texto.equals("buenos dias")
                || texto.equals("buen dia")
                || texto.equals("buenas tardes")
                || texto.equals("buenas noches")
                || texto.equals("hello")
                || texto.equals("hi");
    }

    private boolean esAgradecimiento(String texto) {
        return texto.equals("gracias")
                || texto.equals("muchas gracias")
                || texto.equals("ok gracias")
                || texto.equals("vale gracias");
    }

    private boolean esDespedida(String texto) {
        return texto.equals("chao")
                || texto.equals("adios")
                || texto.equals("hasta luego")
                || texto.equals("nos vemos")
                || texto.equals("bye");
    }

    private boolean pareceConsultaSoporte(String texto) {
        return texto.contains("contrasena")
                || texto.contains("clave")
                || texto.contains("password")
                || texto.contains("correo")
                || texto.contains("mail")
                || texto.contains("outlook")
                || texto.contains("telefono")
                || texto.contains("numero")
                || texto.contains("celular")
                || texto.contains("plataforma")
                || texto.contains("campus")
                || texto.contains("portal")
                || texto.contains("acceso")
                || texto.contains("usuario")
                || texto.contains("cuenta")
                || texto.contains("duoc")
                || texto.contains("wifi")
                || texto.contains("mfa")
                || texto.contains("verificacion")
                || texto.contains("login")
                || texto.contains("iniciar sesion")
                || texto.contains("soporte");
    }

    private Faq obtenerMejorCoincidencia(List<Faq> faqs, String pregunta) {
        String[] palabras = normalizarTexto(pregunta).split(" ");

        Faq mejorFaq = null;
        int mejorPuntaje = 0;

        for (Faq faq : faqs) {
            String textoFaq = normalizarTexto(faq.getPregunta());
            int puntaje = 0;

            for (String palabra : palabras) {
                if (!palabra.isBlank() && textoFaq.contains(palabra)) {
                    puntaje++;
                }
            }

            if (puntaje > mejorPuntaje) {
                mejorPuntaje = puntaje;
                mejorFaq = faq;
            }
        }

        return mejorFaq;
    }
}
