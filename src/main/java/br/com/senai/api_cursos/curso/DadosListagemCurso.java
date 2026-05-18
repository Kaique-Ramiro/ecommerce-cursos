package br.com.senai.api_cursos.curso;

public record DadosListagemCurso (
        Long id,
        String nome,
        Enum periodo
) {

public DadosListagemCurso(Curso curso) {
    this(
            curso.getId(),
            curso.getNome(),
            curso.getPeriodo()
    );
    }
}
