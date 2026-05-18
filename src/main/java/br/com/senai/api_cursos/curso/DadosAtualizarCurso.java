package br.com.senai.api_cursos.curso;

import br.com.senai.api_cursos.periodo.Periodo;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DadosAtualizarCurso(
        @NotNull
        Long id,

        @Size(min = 3)
        String nome,

        Periodo periodo

) {
}
