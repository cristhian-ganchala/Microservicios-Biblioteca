package com.practica.svc_members.service;

import com.practica.svc_members.dto.MiembroRequest;
import com.practica.svc_members.dto.RespuestaConFuente;
import com.practica.svc_members.model.Miembro;
import com.practica.svc_members.repository.MiembroRepository;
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
public class MiembroService {

    private static final String PREFIJO_CACHE = "miembro:";
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    private final MiembroRepository miembroRepository;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final Duration ttl;
    private final long latenciaSimuladaMs;

    public MiembroService(MiembroRepository miembroRepository,
                          StringRedisTemplate redis,
                          ObjectMapper objectMapper,
                          @Value("${app.cache.ttl-segundos}") long ttlSegundos,
                          @Value("${app.db.latencia-simulada-ms}") long latenciaSimuladaMs) {
        this.miembroRepository = miembroRepository;
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.ttl = Duration.ofSeconds(ttlSegundos);
        this.latenciaSimuladaMs = latenciaSimuladaMs;
    }

    public RespuestaConFuente<Miembro> buscarPorId(String id) {
        long inicio = System.nanoTime();
        String clave = PREFIJO_CACHE + id;

        String enCache = redis.opsForValue().get(clave);
        if (enCache != null) {
            Miembro miembro = objectMapper.readValue(enCache, Miembro.class);
            return new RespuestaConFuente<>("CACHE Redis", milisDesde(inicio), miembro);
        }

        simularLatenciaBaseDeDatos();
        Miembro miembro = miembroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe un miembro con ID " + id));

        redis.opsForValue().set(clave, objectMapper.writeValueAsString(miembro), ttl);
        return new RespuestaConFuente<>("BASE DE DATOS", milisDesde(inicio), miembro);
    }

    public synchronized Miembro crear(MiembroRequest dto) {
        if (miembroRepository.existsByEmail(dto.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un miembro con el email " + dto.getEmail());
        }

        String id = String.format("M%03d", miembroRepository.count() + 1);

        Miembro miembro = new Miembro(
                id,
                dto.getNombre(),
                dto.getEmail(),
                dto.getTipoMiembro(),
                LocalDate.now().format(FORMATO_FECHA),
                0);
        return miembroRepository.save(miembro);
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
