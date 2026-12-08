package com.sistemadematriculas.backend.disciplina.service;

import com.sistemadematriculas.backend.curso.repository.CursoRepository;
import com.sistemadematriculas.backend.disciplina.dto.DisciplinaRequest;
import com.sistemadematriculas.backend.disciplina.dto.DisciplinaResponse;
import com.sistemadematriculas.backend.disciplina.enums.SituacaoDisciplina;
import com.sistemadematriculas.backend.disciplina.model.Disciplina;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import com.sistemadematriculas.backend.matricula.repository.MatriculaReferenceRepository;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final CursoRepository cursoRepository;
    private final SemestreRepository semestreRepository;
    private final MatriculaReferenceRepository matriculaReferenceRepository;

    public DisciplinaService(
            DisciplinaRepository disciplinaRepository,
            CursoRepository cursoRepository,
            SemestreRepository semestreRepository,
            MatriculaReferenceRepository matriculaReferenceRepository) {
        this.disciplinaRepository = disciplinaRepository;
        this.cursoRepository = cursoRepository;
        this.semestreRepository = semestreRepository;
        this.matriculaReferenceRepository = matriculaReferenceRepository;
    }

    public List<DisciplinaResponse> listar() {
        return disciplinaRepository.findAll().stream().map(this::response).toList();
    }

    public DisciplinaResponse criar(DisciplinaRequest request) {
        validarCurso(request.cursoId());
        if (disciplinaRepository.existsByCodigo(request.codigo())) {
            throw codigoEmUso();
        }

        Disciplina disciplina = new Disciplina();
        aplicar(disciplina, request);
        disciplina.setSituacao(SituacaoDisciplina.PLANEJADA);
        try {
            return response(disciplinaRepository.save(disciplina));
        } catch (DuplicateKeyException exception) {
            throw codigoEmUso(exception);
        }
    }

    public DisciplinaResponse atualizar(String id, DisciplinaRequest request) {
        Disciplina disciplina = buscar(id);
        validarCurso(request.cursoId());
        if (disciplinaRepository.existsByCodigoAndIdNot(request.codigo(), id)) {
            throw codigoEmUso();
        }

        aplicar(disciplina, request);
        try {
            return response(disciplinaRepository.save(disciplina));
        } catch (DuplicateKeyException exception) {
            throw codigoEmUso(exception);
        }
    }

    public void excluir(String id) {
        Disciplina disciplina = buscar(id);
        if (semestreRepository.existsByDisciplinaIdsContaining(id)
                || matriculaReferenceRepository.existsByDisciplinaId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A disciplina possui matrículas ou currículos vinculados.");
        }
        disciplinaRepository.delete(disciplina);
    }

    private void aplicar(Disciplina disciplina, DisciplinaRequest request) {
        disciplina.setCodigo(request.codigo().trim());
        disciplina.setNome(request.nome().trim());
        disciplina.setCreditos(request.creditos());
        disciplina.setCursoId(request.cursoId());
    }

    private void validarCurso(String cursoId) {
        if (!cursoRepository.existsById(cursoId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Curso não encontrado.");
        }
    }

    private Disciplina buscar(String id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Disciplina não encontrada."));
    }

    private ResponseStatusException codigoEmUso() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma disciplina com esse código.");
    }

    private ResponseStatusException codigoEmUso(DuplicateKeyException cause) {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma disciplina com esse código.", cause);
    }

    private DisciplinaResponse response(Disciplina disciplina) {
        return new DisciplinaResponse(
                disciplina.getId(),
                disciplina.getCodigo(),
                disciplina.getNome(),
                disciplina.getCreditos(),
                disciplina.getCursoId(),
                disciplina.getSituacao());
    }
}
