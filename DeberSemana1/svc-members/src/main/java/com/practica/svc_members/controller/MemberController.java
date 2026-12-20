package com.practica.svc_members.controller;

import com.practica.svc_members.dto.MemberRequest;
import com.practica.svc_members.dto.SourcedResponse;
import com.practica.svc_members.model.Member;
import com.practica.svc_members.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Member create(@Valid @RequestBody MemberRequest dto) {
        return memberService.create(dto);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("service", "svc-members", "status", "UP");
    }

    @GetMapping("/{id}")
    public SourcedResponse<Member> findById(@PathVariable String id) {
        return memberService.findById(id);
    }
}
