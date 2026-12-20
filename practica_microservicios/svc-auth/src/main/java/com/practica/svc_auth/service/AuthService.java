package com.practica.svc_auth.service;

import com.practica.svc_auth.dto.CredentialRequest;
import com.practica.svc_auth.model.Credential;
import com.practica.svc_auth.repository.CredentialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    @Autowired
    private CredentialRepository credentialRepository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    //Metodo que contiene la lógica de autenticación
    public Map<String , String> login(CredentialRequest dto){
        return credentialRepository.findByUsername(dto.getUsername())
                .filter(c-> bCryptPasswordEncoder.matches(dto.getPassword(), c.getPassword()))
                .map(c-> Map.of(

                        "token: ", "jwt-simulado" + System.currentTimeMillis(),
                        "mensaje: ", "Login exitoso!"
                ))
                .orElse(Map.of("error: ", "Credenciales incorrectas"));
    }

}
