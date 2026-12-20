package com.practica.svc_members.service;

import com.practica.svc_members.dto.MemberRequest;
import com.practica.svc_members.dto.SourcedResponse;
import com.practica.svc_members.model.Member;
import com.practica.svc_members.repository.MemberRepository;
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
public class MemberService {

    private static final String CACHE_PREFIX = "member:";
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    private final MemberRepository memberRepository;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final Duration ttl;
    private final long simulatedLatencyMs;

    public MemberService(MemberRepository memberRepository,
                         StringRedisTemplate redis,
                         ObjectMapper objectMapper,
                         @Value("${app.cache.ttl-seconds}") long ttlSeconds,
                         @Value("${app.db.simulated-latency-ms}") long simulatedLatencyMs) {
        this.memberRepository = memberRepository;
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.ttl = Duration.ofSeconds(ttlSeconds);
        this.simulatedLatencyMs = simulatedLatencyMs;
    }

    public SourcedResponse<Member> findById(String id) {
        long start = System.nanoTime();
        String key = CACHE_PREFIX + id;

        String cached = redis.opsForValue().get(key);
        if (cached != null) {
            Member member = objectMapper.readValue(cached, Member.class);
            return new SourcedResponse<>("REDIS CACHE", elapsedMs(start), member);
        }

        simulateDatabaseLatency();
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Member not found with ID " + id));

        redis.opsForValue().set(key, objectMapper.writeValueAsString(member), ttl);
        return new SourcedResponse<>("DATABASE", elapsedMs(start), member);
    }

    public synchronized Member create(MemberRequest dto) {
        if (memberRepository.existsByEmail(dto.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A member with email " + dto.getEmail() + " already exists");
        }

        String id = String.format("M%03d", memberRepository.count() + 1);

        Member member = new Member(
                id,
                dto.getName(),
                dto.getEmail(),
                dto.getMemberType(),
                LocalDate.now().format(DATE_FORMAT),
                0);
        return memberRepository.save(member);
    }

    private void simulateDatabaseLatency() {
        if (simulatedLatencyMs <= 0) return;
        try {
            Thread.sleep(simulatedLatencyMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
