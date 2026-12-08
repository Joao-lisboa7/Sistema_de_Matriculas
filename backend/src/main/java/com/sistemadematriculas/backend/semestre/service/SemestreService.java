package com.sistemadematriculas.backend.semestre.service;

import com.sistemadematriculas.backend.disciplina.model.Disciplina;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import com.sistemadematriculas.backend.semestre.dto.CurriculoRequest;
import com.sistemadematriculas.backend.semestre.dto.SemestreRequest;
import com.sistemadematriculas.backend.semestre.dto.SemestreResponse;
import com.sistemadematriculas.backend.semestre.model.Semestre;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import java.util.HashSet;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SemestreService {

    private final SemestreRepository semestreRepository;
    private final DisciplinaRepository disciplinaRepository;

    public SemestreService(SemestreRepository semestreRepository, DisciplinaRepository disciplinaRepository) {
        this.semestreRepository = semestreRepository;
        this.disciplinaRepository = disciplinaRepository;
    }

    public List<SemestreResponse> listar() {
        return semestreRepository.findAll().stream().map(this::response).toList();
    }

    public SemestreResponse criar(SemestreRequest request) {
        if (semestreRepository.existsByAnoAndPeriodo(request.ano(), request.periodo())) {
            throw semestreEmUso();
        }

        Semestre semestre = new Semestre(null, request.ano(), request.periodo(), List.of());
        try {
            return response(semestreRepository.save(semestre));
        } catch (DuplicateKeyException exception) {
            throw semestreEmUso(exception);
        }
    }

    public SemestreResponse substituirCurriculo(String semestreId, CurriculoRequest request) {
        Semestre semestre = semestreRepository.findById(semestreId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Semestre não encontrado."));

        List<String> disciplinaIds = request.disciplinaIds();
        if (new HashSet<>(disciplinaIds).size() != disciplinaIds.size()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O currículo não pode repetir disciplinas.");
        }

        long existentes = disciplinaRepository.findAllById(disciplinaIds).stream()
                .map(Disciplina::getId)
                .distinct()
                .count();
        if (existentes != disciplinaIds.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Uma ou mais disciplinas não existem.");
        }

        semestre.setDisciplinaIds(disciplinaIds);
        return response(semestreRepository.save(semestre));
    }

    private ResponseStatusException semestreEmUso() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Esse semestre já está cadastrado.");
    }

    private ResponseStatusException semestreEmUso(DuplicateKeyException cause) {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Esse semestre já está cadastrado.", cause);
    }

    private SemestreResponse response(Semestre semestre) {
        return new SemestreResponse(
                semestre.getId(), semestre.getAno(), semestre.getPeriodo(), List.copyOf(semestre.getDisciplinaIds()));
    }
}
