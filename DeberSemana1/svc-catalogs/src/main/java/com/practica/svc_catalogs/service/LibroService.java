package com.practica.svc_catalogs.service;

import com.practica.svc_catalogs.dto.LibroRequest;
import com.practica.svc_catalogs.dto.RespuestaConFuente;
import com.practica.svc_catalogs.model.Libro;
import com.practica.svc_catalogs.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;

@Service
public class LibroService {

    private static final String PREFIJO_CACHE = "libro:";

    private final LibroRepository libroRepository;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final Duration ttl;
    private final long latenciaSimuladaMs;

    public LibroService(LibroRepository libroRepository,
                        StringRedisTemplate redis,
                        ObjectMapper objectMapper,
                        @Value("${app.cache.ttl-segundos}") long ttlSegundos,
                        @Value("${app.db.latencia-simulada-ms}") long latenciaSimuladaMs) {
        this.libroRepository = libroRepository;
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.ttl = Duration.ofSeconds(ttlSegundos);
        this.latenciaSimuladaMs = latenciaSimuladaMs;
    }

    public RespuestaConFuente<Libro> buscarPorIsbn(String isbn) {
        long inicio = System.nanoTime();
        String clave = PREFIJO_CACHE + isbn;

        String enCache = redis.opsForValue().get(clave);
        if (enCache != null) {
            Libro libro = objectMapper.readValue(enCache, Libro.class);
            return new RespuestaConFuente<>("CACHE Redis", milisDesde(inicio), libro);
        }

        simularLatenciaBaseDeDatos();
        Libro libro = libroRepository.findById(isbn)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe un libro con ISBN " + isbn));

        redis.opsForValue().set(clave, objectMapper.writeValueAsString(libro), ttl);
        return new RespuestaConFuente<>("BASE DE DATOS", milisDesde(inicio), libro);
    }

    public Libro crear(LibroRequest dto) {
        if (libroRepository.existsById(dto.getIsbn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un libro con ISBN " + dto.getIsbn());
        }
        if (dto.getCopiasDisponibles() > dto.getCopiasTotales()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Las copias disponibles no pueden ser mayores que las copias totales");
        }

        Libro libro = new Libro(
                dto.getIsbn(),
                dto.getTitulo(),
                dto.getAutor(),
                dto.getGenero(),
                dto.getAnioPublicacion(),
                dto.getCopiasDisponibles() > 0,
                dto.getCopiasTotales(),
                dto.getCopiasDisponibles());

        Libro guardado = libroRepository.save(libro);
        redis.delete(PREFIJO_CACHE + guardado.getIsbn());
        return guardado;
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
