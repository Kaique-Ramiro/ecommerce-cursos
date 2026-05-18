package br.com.senai.api_cursos.exceptions;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Erro de validação")
public record ErroResponse(
        @Schema(example = "NOME_DUPLICADO") String codigo,
        @Schema(example = "Curso inválido")       String mensagem
) {}