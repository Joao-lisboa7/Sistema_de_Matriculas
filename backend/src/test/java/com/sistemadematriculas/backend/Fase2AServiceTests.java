package com.sistemadematriculas.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.auth.repository.UsuarioRepository;
import com.sistemadematriculas.backend.curso.model.Curso;
import com.sistemadematriculas.backend.curso.repository.CursoRepository;
import com.sistemadematriculas.backend.curso.service.CursoService;
import com.sistemadematriculas.backend.disciplina.dto.DisciplinaRequest;
import com.sistemadematriculas.backend.disciplina.enums.SituacaoDisciplina;
import com.sistemadematriculas.backend.disciplina.model.Disciplina;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import com.sistemadematriculas.backend.disciplina.service.DisciplinaService;
import com.sistemadematriculas.backend.matricula.repository.MatriculaReferenceRepository;
import com.sistemadematriculas.backend.semestre.dto.CurriculoRequest;
import com.sistemadematriculas.backend.semestre.dto.SemestreRequest;
import com.sistemadematriculas.backend.semestre.model.Semestre;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import com.sistemadematriculas.backend.semestre.service.SemestreService;
import com.sistemadematriculas.backend.usuario.dto.AlterarSenhaUsuarioRequest;
import com.sistemadematriculas.backend.usuario.dto.AtualizarUsuarioRequest;
import com.sistemadematriculas.backend.usuario.service.UsuarioService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

class Fase2AServiceTests {

    @Test
    void disciplinaNovaIniciaPlanejadaEExigeCursoExistente() {
        DisciplinaRepository disciplinas = mock(DisciplinaRepository.class);
        CursoRepository cursos = mock(CursoRepository.class);
        DisciplinaService service = new DisciplinaService(
                disciplinas, cursos, mock(SemestreRepository.class), mock(MatriculaReferenceRepository.class));
        when(cursos.existsById("curso-1")).thenReturn(true);
        when(disciplinas.save(any(Disciplina.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var criada = service.criar(new DisciplinaRequest("CS101", "Fundamentos", 4, "curso-1"));

        assertEquals(SituacaoDisciplina.PLANEJADA, criada.situacao());
        when(cursos.existsById("curso-inexistente")).thenReturn(false);
        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> service.criar(new DisciplinaRequest("CS102", "Algoritmos", 4, "curso-inexistente")));
        assertEquals(404, erro.getStatusCode().value());
    }

    @Test
    void curriculoRejeitaDisciplinasRepetidasSemSalvar() {
        SemestreRepository semestres = mock(SemestreRepository.class);
        Semestre semestre = new Semestre("sem-1", 2026, 1, List.of());
        when(semestres.findById("sem-1")).thenReturn(Optional.of(semestre));
        SemestreService service = new SemestreService(semestres, mock(DisciplinaRepository.class));

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> service.substituirCurriculo("sem-1", new CurriculoRequest(List.of("disc-1", "disc-1"))));

        assertEquals(409, erro.getStatusCode().value());
        verify(semestres, never()).save(any());
    }

    @Test
    void naoExcluiCursoComDisciplinasERejeitaSemestreDuplicado() {
        CursoRepository cursos = mock(CursoRepository.class);
        DisciplinaRepository disciplinas = mock(DisciplinaRepository.class);
        Curso curso = new Curso("curso-1", "Computação", 120);
        when(cursos.findById("curso-1")).thenReturn(Optional.of(curso));
        when(disciplinas.existsByCursoId("curso-1")).thenReturn(true);
        CursoService cursoService = new CursoService(cursos, disciplinas);

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class, () -> cursoService.excluir("curso-1"));
        assertEquals(409, erro.getStatusCode().value());
        org.mockito.Mockito.verify(cursos, never()).delete(curso);

        SemestreRepository semestres = mock(SemestreRepository.class);
        when(semestres.existsByAnoAndPeriodo(2026, 1)).thenReturn(true);
        SemestreService semestreService = new SemestreService(semestres, mock(DisciplinaRepository.class));
        erro = assertThrows(
                ResponseStatusException.class, () -> semestreService.criar(new SemestreRequest(2026, 1)));
        assertEquals(409, erro.getStatusCode().value());
        verify(semestres, never()).save(any());
    }

    @Test
    void semestreAceitaInteirosSemFaixaInferida() {
        SemestreRepository semestres = mock(SemestreRepository.class);
        when(semestres.existsByAnoAndPeriodo(0, -1)).thenReturn(false);
        when(semestres.save(any(Semestre.class))).thenAnswer(invocation -> invocation.getArgument(0));
        SemestreService service = new SemestreService(semestres, mock(DisciplinaRepository.class));

        var criado = service.criar(new SemestreRequest(0, -1));

        assertEquals(0, criado.ano());
        assertEquals(-1, criado.periodo());
    }

    @Test
    void edicaoDeUsuarioPreservaHashESenhaNovaEArmazenadaComBcrypt() {
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        CursoRepository cursos = mock(CursoRepository.class);
        when(cursos.findById("curso-1")).thenReturn(Optional.of(new Curso("curso-1", "Computação", 120)));
        UsuarioService service = new UsuarioService(usuarios, cursos, encoder);
        Usuario usuario = new Usuario("user-1", "aluno", "Aluno", "aluno@example.test", Papel.ALUNO, encoder.encode("antiga"));
        usuario.setCursoId("curso-1");
        usuario.setCurso("Computação");
        when(usuarios.findById("user-1")).thenReturn(Optional.of(usuario));
        when(usuarios.existsByLoginAndIdNot("aluno", "user-1")).thenReturn(false);
        when(usuarios.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.atualizar("user-1", new AtualizarUsuarioRequest(
                "aluno", "Nome Atualizado", "aluno@example.test", Papel.ALUNO, "2026001", null, "texto ignorado", null, null));
        assertTrue(encoder.matches("antiga", usuario.getSenhaHash()));
        assertEquals("Computação", usuario.getCurso());

        service.alterarSenha("user-1", new AlterarSenhaUsuarioRequest("nova-senha"));
        assertTrue(encoder.matches("nova-senha", usuario.getSenhaHash()));
        assertFalse(encoder.matches("antiga", usuario.getSenhaHash()));
        verify(usuarios, times(2)).save(usuario);
    }
}
