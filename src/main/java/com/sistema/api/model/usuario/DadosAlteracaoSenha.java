package com.sistema.api.model.usuario;

public record DadosAlteracaoSenha(
        int usuarioId,
        String senhaAtual,
        String novaSenha
) {
}