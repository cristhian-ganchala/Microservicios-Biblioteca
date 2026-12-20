package com.practica.svc_loans.service;

import com.practica.svc_loans.dto.PrestamoRequest;
import com.practica.svc_loans.dto.RespuestaConFuente;
import com.practica.svc_loans.model.Prestamo;
import com.practica.svc_loans.repository.PrestamoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class PrestamoService {

    private static final String PREFIJO_CACHE = "prestamo:";
    private static final int DIAS_PRESTAMO = 14;
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    private final PrestamoRepository prestamoRepository;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final Duration ttl;
    private final long latenciaSimuladaMs;

    public PrestamoService(PrestamoRepository prestamoRepository,
                           StringRedisTemplate redis,
                           ObjectMapper objectMapper,
                           @Value("${app.cache.ttl-segundos}") long ttlSegundos,
                           @Value("${app.db.latencia-simulada-ms}") long latenciaSimuladaMs) {
        this.prestamoRepository = prestamoRepository;
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.ttl = Duration.ofSeconds(ttlSegundos);
        this.latenciaSimuladaMs = latenciaSimuladaMs;
    }

    public Prestamo crear(PrestamoRequest dto) {
        LocalDate hoy = LocalDate.now();
        Prestamo prestamo = new Prestamo(
                "PRE-" + System.currentTimeMillis(),
                dto.getIsbn(),
                dto.getMiembroId(),
                hoy.format(FORMATO_FECHA),
                hoy.plusDays(DIAS_PRESTAMO).format(FORMATO_FECHA),
                null,
                "ACTIVO");
        return prestamoRepository.save(prestamo);
    }

    public RespuestaConFuente<Prestamo> buscarPorId(String id) {
        long inicio = System.nanoTime();
        String clave = PREFIJO_CACHE + id;

        String enCache = redis.opsForValue().get(clave);
        if (enCache != null) {
            Prestamo prestamo = objectMapper.readValue(enCache, Prestamo.class);
            return new RespuestaConFuente<>("CACHE Redis", milisDesde(inicio), prestamo);
        }

        simularLatenciaBaseDeDatos();
        Prestamo prestamo = obtenerDeBaseDeDatos(id);

        redis.opsForValue().set(clave, objectMapper.writeValueAsString(prestamo), ttl);
        return new RespuestaConFuente<>("BASE DE DATOS", milisDesde(inicio), prestamo);
    }

    public Prestamo devolver(String id) {
        Prestamo prestamo = obtenerDeBaseDeDatos(id);
        if ("DEVUELTO".equals(prestamo.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El prestamo " + id + " ya fue devuelto");
        }

        prestamo.setFechaDevolucionReal(LocalDate.now().format(FORMATO_FECHA));
        prestamo.setEstado("DEVUELTO");
        Prestamo guardado = prestamoRepository.save(prestamo);

        redis.delete(PREFIJO_CACHE + id);
        return guardado;
    }

    private Prestamo obtenerDeBaseDeDatos(String id) {
        return prestamoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe un prestamo con ID " + id));
    }

    private void simularLatenciaBaseDeDatos() {
        if (latenciaSimuladaMs <= 0) return;
        try {
            Thread.sleep(latenciaSimuladaMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private long milisDesde(long inicioNanos) {
        return (System.nanoTime() - inicioNanos) / 1_000_000;
    }
}
