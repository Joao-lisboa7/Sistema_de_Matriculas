package com.sistemadematriculas.backend.curso.service;

import com.sistemadematriculas.backend.curso.dto.CursoRequest;
import com.sistemadematriculas.backend.curso.dto.CursoResponse;
import com.sistemadematriculas.backend.curso.model.Curso;
import com.sistemadematriculas.backend.curso.repository.CursoRepository;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;

    public CursoService(CursoRepository cursoRepository, DisciplinaRepository disciplinaRepository) {
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
    }

    public List<CursoResponse> listar() {
        return cursoRepository.findAll().stream().map(this::response).toList();
    }

    public CursoResponse criar(CursoRequest request) {
        Curso curso = new Curso(null, request.nome().trim(), request.numeroCreditos());
        return response(cursoRepository.save(curso));
    }

    public CursoResponse atualizar(String id, CursoRequest request) {
        Curso curso = buscar(id);
        curso.setNome(request.nome().trim());
        curso.setNumeroCreditos(request.numeroCreditos());
        return response(cursoRepository.save(curso));
    }

    public void excluir(String id) {
        Curso curso = buscar(id);
        if (disciplinaRepository.existsByCursoId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O curso possui disciplinas vinculadas.");
        }
        cursoRepository.delete(curso);
    }

    private Curso buscar(String id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Curso não encontrado."));
    }

    private CursoResponse response(Curso curso) {
        return new CursoResponse(curso.getId(), curso.getNome(), curso.getNumeroCreditos());
    }
}
