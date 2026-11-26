package com.sistema.api.controller;

import com.sistema.api.model.usuario.DadosAlteracaoSenha;
import jakarta.transaction.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sistema.api.model.usuario.DadosLogin;
import com.sistema.api.model.usuario.DadosRespostaLogin;
import com.sistema.api.service.AuthService;

@RestController
@RequestMapping("auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<DadosRespostaLogin> login(@RequestBody DadosLogin dados) {
        return ResponseEntity.ok(authService.login(dados));
    }

    @PutMapping("/alterar-senha")
    public ResponseEntity<Void> alterarSenha(@RequestBody DadosAlteracaoSenha dados) {
        authService.alterarSenha(dados);
        return ResponseEntity.ok().build();
    }
}

