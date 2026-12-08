package com.sistemadematriculas.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.auth.repository.UsuarioRepository;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import com.sistemadematriculas.backend.semestre.dto.AtribuicaoDocenteItemRequest;
import com.sistemadematriculas.backend.semestre.dto.SubstituirAtribuicoesDocentesRequest;
import com.sistemadematriculas.backend.semestre.model.AtribuicaoDocente;
import com.sistemadematriculas.backend.semestre.model.Semestre;
import com.sistemadematriculas.backend.semestre.repository.AtribuicaoDocenteRepository;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import com.sistemadematriculas.backend.semestre.service.AtribuicaoDocenteService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class AtribuicaoDocenteServiceTests {

    private SemestreRepository semestreRepository;
    private DisciplinaRepository disciplinaRepository;
    private UsuarioRepository usuarioRepository;
    private AtribuicaoDocenteRepository atribuicaoRepository;
    private AtribuicaoDocenteService service;

    @BeforeEach
    void setUp() {
        semestreRepository = mock(SemestreRepository.class);
        disciplinaRepository = mock(DisciplinaRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        atribuicaoRepository = mock(AtribuicaoDocenteRepository.class);
        service = new AtribuicaoDocenteService(
                semestreRepository, disciplinaRepository, usuarioRepository, atribuicaoRepository);

        when(semestreRepository.findById("sem-1"))
                .thenReturn(Optional.of(new Semestre("sem-1", 2026, 1, List.of("disc-1", "disc-2"))));
        when(disciplinaRepository.existsById("disc-1")).thenReturn(true);
        when(disciplinaRepository.existsById("disc-2")).thenReturn(true);
        when(usuarioRepository.findById("prof-1"))
                .thenReturn(Optional.of(professor("prof-1", true)));
        when(atribuicaoRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<AtribuicaoDocente> assignments = invocation.getArgument(0);
            assignments.forEach(assignment -> assignment.setId("assignment-" + assignment.getDisciplinaId()));
            return assignments;
        });
    }

    @Test
    void substituiAtribuicoesEPermiteOmitirParaRemover() {
        var saved = service.substituir(
                "sem-1",
                new SubstituirAtribuicoesDocentesRequest(List.of(
                        new AtribuicaoDocenteItemRequest("disc-1", "prof-1"))));

        assertEquals(1, saved.size());
        assertEquals("prof-1", saved.getFirst().professorId());
        assertEquals("Professor prof-1", saved.getFirst().professorNome());
        verify(atribuicaoRepository).deleteBySemestreId("sem-1");

        when(atribuicaoRepository.saveAll(List.of())).thenReturn(List.of());
        var cleared = service.substituir("sem-1", new SubstituirAtribuicoesDocentesRequest(List.of()));
        assertEquals(List.of(), cleared);
        verify(atribuicaoRepository, org.mockito.Mockito.times(2)).deleteBySemestreId("sem-1");
    }

    @Test
    void validaDisciplinaDuplicadaCurriculoEProfessorAtivoAntesDeSubstituir() {
        var duplicated = assertThrows(
                ResponseStatusException.class,
                () -> service.substituir(
                        "sem-1",
                        new SubstituirAtribuicoesDocentesRequest(List.of(
                                new AtribuicaoDocenteItemRequest("disc-1", "prof-1"),
                                new AtribuicaoDocenteItemRequest("disc-1", "prof-1")))));
        assertEquals(HttpStatus.CONFLICT, duplicated.getStatusCode());

        when(disciplinaRepository.existsById("disc-outside")).thenReturn(true);
        var outside = assertThrows(
                ResponseStatusException.class,
                () -> service.substituir(
                        "sem-1",
                        new SubstituirAtribuicoesDocentesRequest(List.of(
                                new AtribuicaoDocenteItemRequest("disc-outside", "prof-1")))));
        assertEquals(HttpStatus.CONFLICT, outside.getStatusCode());

        when(usuarioRepository.findById("inactive-prof"))
                .thenReturn(Optional.of(professor("inactive-prof", false)));
        var inactive = assertThrows(
                ResponseStatusException.class,
                () -> service.substituir(
                        "sem-1",
                        new SubstituirAtribuicoesDocentesRequest(List.of(
                                new AtribuicaoDocenteItemRequest("disc-1", "inactive-prof")))));
        assertEquals(HttpStatus.CONFLICT, inactive.getStatusCode());

        verify(atribuicaoRepository, never()).deleteBySemestreId("sem-1");
        verify(atribuicaoRepository, never()).saveAll(anyList());
    }

    @Test
    void professorInexistenteEProfessorDeOutroPapelSaoRejeitados() {
        when(usuarioRepository.findById("missing-prof")).thenReturn(Optional.empty());
        var missing = assertThrows(
                ResponseStatusException.class,
                () -> service.substituir(
                        "sem-1",
                        new SubstituirAtribuicoesDocentesRequest(List.of(
                                new AtribuicaoDocenteItemRequest("disc-1", "missing-prof")))));
        assertEquals(HttpStatus.NOT_FOUND, missing.getStatusCode());

        when(usuarioRepository.findById("secretaria"))
                .thenReturn(Optional.of(new Usuario("secretaria", "sec", "Secretaria", "sec@test", Papel.SECRETARIA, "hash")));
        var wrongRole = assertThrows(
                ResponseStatusException.class,
                () -> service.substituir(
                        "sem-1",
                        new SubstituirAtribuicoesDocentesRequest(List.of(
                                new AtribuicaoDocenteItemRequest("disc-1", "secretaria")))));
        assertEquals(HttpStatus.CONFLICT, wrongRole.getStatusCode());
        verify(atribuicaoRepository, never()).deleteBySemestreId("sem-1");
    }

    private Usuario professor(String id, boolean ativo) {
        Usuario professor = new Usuario(id, id, "Professor " + id, "prof@example.test", Papel.PROFESSOR, "hash");
        professor.setAtivo(ativo);
        return professor;
    }
}
