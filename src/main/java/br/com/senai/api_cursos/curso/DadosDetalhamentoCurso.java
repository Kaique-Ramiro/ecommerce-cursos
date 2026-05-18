package br.com.senai.api_cursos.curso;

import br.com.senai.api_cursos.periodo.Periodo;

public record DadosDetalhamentoCurso(
        Long id,
        String nome,
        Periodo periodo
) {
    public DadosDetalhamentoCurso(Curso curso){
       this(curso.getId(), curso.getNome(), curso.getPeriodo());
    }
}
