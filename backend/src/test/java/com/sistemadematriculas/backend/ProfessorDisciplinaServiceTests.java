package com.sistemadematriculas.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.auth.repository.UsuarioRepository;
import com.sistemadematriculas.backend.disciplina.model.Disciplina;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import com.sistemadematriculas.backend.matricula.enums.SituacaoMatricula;
import com.sistemadematriculas.backend.matricula.enums.TipoMatricula;
import com.sistemadematriculas.backend.matricula.model.Matricula;
import com.sistemadematriculas.backend.matricula.repository.MatriculaRepository;
import com.sistemadematriculas.backend.professor.service.ProfessorDisciplinaService;
import com.sistemadematriculas.backend.semestre.model.AtribuicaoDocente;
import com.sistemadematriculas.backend.semestre.model.Semestre;
import com.sistemadematriculas.backend.semestre.repository.AtribuicaoDocenteRepository;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProfessorDisciplinaServiceTests {

    private UsuarioRepository usuarioRepository;
    private AtribuicaoDocenteRepository atribuicaoRepository;
    private SemestreRepository semestreRepository;
    private DisciplinaRepository disciplinaRepository;
    private MatriculaRepository matriculaRepository;
    private ProfessorDisciplinaService service;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        atribuicaoRepository = mock(AtribuicaoDocenteRepository.class);
        semestreRepository = mock(SemestreRepository.class);
        disciplinaRepository = mock(DisciplinaRepository.class);
        matriculaRepository = mock(MatriculaRepository.class);
        service = new ProfessorDisciplinaService(
                usuarioRepository,
                atribuicaoRepository,
                semestreRepository,
                disciplinaRepository,
                matriculaRepository);
    }

    @Test
    void retornaSomenteAtribuicoesDoProfessorEContaApenasMatriculasAtivas() {
        Usuario professor = new Usuario("prof-1", "prof.login", "Professor", "prof@test", Papel.PROFESSOR, "hash");
        when(usuarioRepository.findByLogin("prof.login")).thenReturn(Optional.of(professor));
        when(atribuicaoRepository.findByProfessorId("prof-1"))
                .thenReturn(List.of(new AtribuicaoDocente("a-1", "sem-1", "disc-1", "prof-1")));
        when(semestreRepository.findById("sem-1"))
                .thenReturn(Optional.of(new Semestre("sem-1", 2026, 2, List.of("disc-1"))));
        when(disciplinaRepository.findById("disc-1"))
                .thenReturn(Optional.of(new Disciplina("disc-1", "CS1", "Fundamentos", 4, "curso-1")));
        when(matriculaRepository.findBySemestreIdAndDisciplinaIdAndSituacao(
                        "sem-1", "disc-1", SituacaoMatricula.ATIVA))
                .thenReturn(List.of(new Matricula(
                        "m-1", "aluno-1", "disc-1", "sem-1", TipoMatricula.OBRIGATORIA, SituacaoMatricula.ATIVA)));
        when(matriculaRepository.findBySemestreIdAndDisciplinaIdAndSituacao(
                        "sem-1", "disc-1", SituacaoMatricula.CANCELADA))
                .thenReturn(List.of(new Matricula(
                        "m-cancelled", "aluno-2", "disc-1", "sem-1", TipoMatricula.OBRIGATORIA, SituacaoMatricula.CANCELADA)));
        Usuario aluno = new Usuario("aluno-1", "aluno", "Aluno", "aluno@test", Papel.ALUNO, "hash");
        aluno.setMatricula("2026001");
        when(usuarioRepository.findAllById(List.of("aluno-1"))).thenReturn(List.of(aluno));

        var result = service.listar("prof.login");

        assertEquals(1, result.size());
        assertEquals("sem-1", result.getFirst().semestreId());
        assertEquals(2026, result.getFirst().semestreAno());
        assertEquals("disc-1", result.getFirst().disciplinaId());
        assertEquals(1, result.getFirst().totalAlunos());
        assertEquals("2026001", result.getFirst().alunos().getFirst().matricula());
        verify(atribuicaoRepository).findByProfessorId("prof-1");
        verify(matriculaRepository).findBySemestreIdAndDisciplinaIdAndSituacao(
                "sem-1", "disc-1", SituacaoMatricula.ATIVA);
        verify(matriculaRepository, org.mockito.Mockito.never())
                .findBySemestreIdAndDisciplinaIdAndSituacao(
                        "sem-1", "disc-1", SituacaoMatricula.CANCELADA);
    }

    @Test
    void atribuicaoSemMatriculasRetornaListaVaziaETotalZero() {
        Usuario professor = new Usuario("prof-1", "prof.login", "Professor", "prof@test", Papel.PROFESSOR, "hash");
        when(usuarioRepository.findByLogin("prof.login")).thenReturn(Optional.of(professor));
        when(atribuicaoRepository.findByProfessorId("prof-1"))
                .thenReturn(List.of(new AtribuicaoDocente("a-1", "sem-1", "disc-1", "prof-1")));
        when(semestreRepository.findById("sem-1"))
                .thenReturn(Optional.of(new Semestre("sem-1", 2026, 1, List.of("disc-1"))));
        when(disciplinaRepository.findById("disc-1"))
                .thenReturn(Optional.of(new Disciplina("disc-1", "CS1", "Fundamentos", 4, "curso-1")));
        when(matriculaRepository.findBySemestreIdAndDisciplinaIdAndSituacao(
                        "sem-1", "disc-1", SituacaoMatricula.ATIVA))
                .thenReturn(List.of());
        when(usuarioRepository.findAllById(List.of())).thenReturn(List.of());

        var result = service.listar("prof.login");

        assertEquals(List.of(), result.getFirst().alunos());
        assertEquals(0, result.getFirst().totalAlunos());
    }
}
