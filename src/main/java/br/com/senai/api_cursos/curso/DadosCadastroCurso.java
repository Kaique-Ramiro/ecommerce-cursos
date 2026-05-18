package br.com.senai.api_cursos.curso;

import br.com.senai.api_cursos.periodo.Periodo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DadosCadastroCurso(
        @NotBlank
        @Size(min = 3)
        String nome,
        @NotNull
        Periodo periodo
) {
}
