package br.com.senai.api_cursos.controllers;


import br.com.senai.api_cursos.curso.*;
import br.com.senai.api_cursos.exceptions.ErroResponse;
import br.com.senai.api_cursos.periodo.Periodo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("cursos")
public class CursoController {

    @Autowired
    private CursoRepository cursoRepository;

    @GetMapping
    @Operation(summary = "Listar todos os cursos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = DadosListagemCurso.class))))
    })
    public ResponseEntity<Page<DadosListagemCurso>> listarCursos(@PageableDefault(size = 10) Pageable paginacao)
    {
        var page = cursoRepository.findAllByAtivoTrue(paginacao).map(DadosListagemCurso::new);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Listar os clientes por ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Curso encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DadosDetalhamentoCurso.class))),
            @ApiResponse(responseCode = "404", description = "Curso não encontrado", content = @Content)
    })
    public ResponseEntity <DadosDetalhamentoCurso> detalharCurso (@PathVariable Long id)
    {
        return cursoRepository.findByIdAndAtivoTrue(id)
                .map(curso -> ResponseEntity.ok(new DadosDetalhamentoCurso(curso)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/periodos")
    @Operation(summary = "Listar períodos disponiveis")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Períodos retornados com sucesso",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(type = "string", example = "MATUTINO"))))
    })
    public ResponseEntity<List<Periodo>> listarPeriodos() {
        return ResponseEntity.ok(Arrays.asList(Periodo.values()));
    }

    @PostMapping
    @Transactional
    @Operation(summary = "Cadastrar um novo curso")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Curso cadastrado com sucesso",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DadosDetalhamentoCurso.class))),
            @ApiResponse(responseCode = "409", description = "Nome já cadastrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(value = "{\"codigo\": \"NOME_DUPLICADO\", \"mensagem\": \"Já existe um curso com este nome\"}"))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content)
    })
    public ResponseEntity<?> cadastrarCurso(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = DadosCadastroCurso.class),
                            examples = @ExampleObject(
                                    value = "{\n" +
                                            "\t\"nome\": \"Nome do Curso\",\n" +
                                            "\t\"periodo\": \"Período\"\n" +
                                            "}"
                            )

                    )
            )@RequestBody @Valid DadosCadastroCurso dados) {
        if (cursoRepository.existsByNomeIgnoreCase(dados.nome()))
        {
            return ResponseEntity.status(409)
                    .body(new ErroResponse("NOME_DUPLICADO", "Já existe um curso com este nome"));
        }
        Curso curso = cursoRepository.save(new Curso(dados));
        return ResponseEntity.status(201).body(new DadosDetalhamentoCurso(curso));
    }

    @PutMapping
    @Transactional
    @Operation(summary = "Atualizar dados dos Cursos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Curso atualizado com sucesso",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DadosDetalhamentoCurso.class))),
            @ApiResponse(responseCode = "404", description = "Curso não encontrado", content = @Content),
            @ApiResponse(responseCode = "409", description = "Nome já utilizado por outro curso",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(value = "{\"codigo\": \"NOME_DUPLICADO\", \"mensagem\": \"Já existe um curso com este nome\"}")))
    })
    public ResponseEntity<?> atualizarCurso(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = DadosAtualizarCurso.class),
                    examples = @ExampleObject(value = "{\"id\": 1, \"nome\": \"Novo Nome\", \"periodo\": \"MATUTINO\"}"))
    )@RequestBody @Valid DadosAtualizarCurso dados)
    {
        var EscolhaCurso = cursoRepository.findByIdAndAtivoTrue(dados.id());
        if (EscolhaCurso.isEmpty())
        {
            return ResponseEntity.notFound().build();
        }

        if (dados.nome() != null && !dados.nome().isBlank()
                && cursoRepository.existsByNomeIgnoreCaseAndIdNot(dados.nome(), dados.id())) {
            return ResponseEntity.status(409)
                    .body(new ErroResponse("NOME_DUPLICADO", "Já existe um curso com este nome"));
        }
        Curso curso = EscolhaCurso.get();
        curso.atualizarCurso(dados);
        return ResponseEntity.ok(new DadosDetalhamentoCurso(curso));
    }

    @DeleteMapping("/{id}")
    @Transactional
    @Operation(summary = "Remover cursos do sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Curso excluído com sucesso", content = @Content),
            @ApiResponse(responseCode = "404", description = "Curso não encontrado", content = @Content)
    })
    public ResponseEntity<Void> excluirCurso(@PathVariable Long id)
    {
        var EscolhaCurso = cursoRepository.findByIdAndAtivoTrue(id);

        if (EscolhaCurso.isEmpty())
        {
            return ResponseEntity.notFound().build();
        }

        EscolhaCurso.get().excluirCurso();
        return ResponseEntity.noContent().build();
    }
}
