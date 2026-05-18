package br.com.senai.api_cursos.curso;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface CursoRepository extends JpaRepository<Curso, Long> {

    Optional<Curso> findByIdAndAtivoTrue(Long id);

    Page<Curso> findAllByAtivoTrue(Pageable paginacao);

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
