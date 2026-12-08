package com.sistemadematriculas.backend.semestre.service;

import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.auth.repository.UsuarioRepository;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import com.sistemadematriculas.backend.semestre.dto.AtribuicaoDocenteItemRequest;
import com.sistemadematriculas.backend.semestre.dto.AtribuicaoDocenteResponse;
import com.sistemadematriculas.backend.semestre.dto.SubstituirAtribuicoesDocentesRequest;
import com.sistemadematriculas.backend.semestre.model.AtribuicaoDocente;
import com.sistemadematriculas.backend.semestre.model.Semestre;
import com.sistemadematriculas.backend.semestre.repository.AtribuicaoDocenteRepository;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AtribuicaoDocenteService {

    private final SemestreRepository semestreRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final UsuarioRepository usuarioRepository;
    private final AtribuicaoDocenteRepository atribuicaoRepository;

    public AtribuicaoDocenteService(
            SemestreRepository semestreRepository,
            DisciplinaRepository disciplinaRepository,
            UsuarioRepository usuarioRepository,
            AtribuicaoDocenteRepository atribuicaoRepository) {
        this.semestreRepository = semestreRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.usuarioRepository = usuarioRepository;
        this.atribuicaoRepository = atribuicaoRepository;
    }

    public List<AtribuicaoDocenteResponse> listar(String semestreId) {
        buscarSemestre(semestreId);
        return atribuicaoRepository.findBySemestreId(semestreId).stream()
                .map(this::response)
                .toList();
    }

    public List<AtribuicaoDocenteResponse> substituir(
            String semestreId, SubstituirAtribuicoesDocentesRequest request) {
        Semestre semestre = buscarSemestre(semestreId);
        List<AtribuicaoDocenteItemRequest> items = request.atribuicoes();

        HashSet<String> disciplinasRecebidas = new HashSet<>();
        HashSet<String> disciplinaIdsCurriculo = new HashSet<>(semestre.getDisciplinaIds());
        Map<String, Usuario> professoresPorId = new HashMap<>();
        List<AtribuicaoDocente> novasAtribuicoes = new ArrayList<>();

        for (AtribuicaoDocenteItemRequest item : items) {
            if (!disciplinasRecebidas.add(item.disciplinaId())) {
                throw conflito("Uma disciplina não pode ter mais de um professor responsável.");
            }
            if (!disciplinaRepository.existsById(item.disciplinaId())) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Disciplina não encontrada.");
            }
            if (!disciplinaIdsCurriculo.contains(item.disciplinaId())) {
                throw conflito("A disciplina não pertence ao currículo do semestre.");
            }
            Usuario professor = professoresPorId.computeIfAbsent(
                    item.professorId(),
                    professorId -> usuarioRepository.findById(professorId)
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.NOT_FOUND, "Professor não encontrado.")));
            if (professor.getPapel() != Papel.PROFESSOR || !professor.isAtivo()) {
                throw conflito("O usuário deve ser um professor ativo.");
            }
            novasAtribuicoes.add(new AtribuicaoDocente(null, semestreId, item.disciplinaId(), professor.getId()));
        }

        atribuicaoRepository.deleteBySemestreId(semestreId);
        List<AtribuicaoDocente> salvas = atribuicaoRepository.saveAll(novasAtribuicoes);
        return salvas.stream().map(this::response).toList();
    }

    private Semestre buscarSemestre(String semestreId) {
        return semestreRepository.findById(semestreId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Semestre não encontrado."));
    }

    private AtribuicaoDocenteResponse response(AtribuicaoDocente atribuicao) {
        Usuario professor = usuarioRepository.findById(atribuicao.getProfessorId())
                .orElseThrow(() -> new IllegalStateException("Atribuição referencia professor inexistente."));
        return new AtribuicaoDocenteResponse(
                atribuicao.getDisciplinaId(), professor.getId(), professor.getNome());
    }

    private ResponseStatusException conflito(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
