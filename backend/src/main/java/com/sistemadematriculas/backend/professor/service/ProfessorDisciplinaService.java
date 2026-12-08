package com.sistemadematriculas.backend.professor.service;

import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.auth.repository.UsuarioRepository;
import com.sistemadematriculas.backend.disciplina.model.Disciplina;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import com.sistemadematriculas.backend.matricula.enums.SituacaoMatricula;
import com.sistemadematriculas.backend.matricula.model.Matricula;
import com.sistemadematriculas.backend.matricula.repository.MatriculaRepository;
import com.sistemadematriculas.backend.professor.dto.AlunoMatriculadoResponse;
import com.sistemadematriculas.backend.professor.dto.DisciplinaProfessorResponse;
import com.sistemadematriculas.backend.semestre.model.AtribuicaoDocente;
import com.sistemadematriculas.backend.semestre.model.Semestre;
import com.sistemadematriculas.backend.semestre.repository.AtribuicaoDocenteRepository;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProfessorDisciplinaService {

    private final UsuarioRepository usuarioRepository;
    private final AtribuicaoDocenteRepository atribuicaoRepository;
    private final SemestreRepository semestreRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;

    public ProfessorDisciplinaService(
            UsuarioRepository usuarioRepository,
            AtribuicaoDocenteRepository atribuicaoRepository,
            SemestreRepository semestreRepository,
            DisciplinaRepository disciplinaRepository,
            MatriculaRepository matriculaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.atribuicaoRepository = atribuicaoRepository;
        this.semestreRepository = semestreRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
    }

    public List<DisciplinaProfessorResponse> listar(String login) {
        Usuario professor = usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticação necessária."));
        if (professor.getPapel() != Papel.PROFESSOR || !professor.isAtivo()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso não permitido.");
        }

        return atribuicaoRepository.findByProfessorId(professor.getId()).stream()
                .map(this::response)
                .toList();
    }

    private DisciplinaProfessorResponse response(AtribuicaoDocente atribuicao) {
        Semestre semestre = semestreRepository.findById(atribuicao.getSemestreId())
                .orElseThrow(() -> new IllegalStateException("Atribuição referencia semestre inexistente."));
        Disciplina disciplina = disciplinaRepository.findById(atribuicao.getDisciplinaId())
                .orElseThrow(() -> new IllegalStateException("Atribuição referencia disciplina inexistente."));

        List<Matricula> matriculas = matriculaRepository.findBySemestreIdAndDisciplinaIdAndSituacao(
                semestre.getId(), disciplina.getId(), SituacaoMatricula.ATIVA);
        List<String> alunoIds = matriculas.stream().map(Matricula::getAlunoId).distinct().toList();
        Map<String, Usuario> alunosPorId = new HashMap<>();
        usuarioRepository.findAllById(alunoIds).forEach(aluno -> alunosPorId.put(aluno.getId(), aluno));

        List<AlunoMatriculadoResponse> alunos = matriculas.stream()
                .map(Matricula::getAlunoId)
                .distinct()
                .map(alunoId -> {
                    Usuario aluno = alunosPorId.get(alunoId);
                    if (aluno == null) {
                        throw new IllegalStateException("Matrícula referencia aluno inexistente.");
                    }
                    return new AlunoMatriculadoResponse(aluno.getId(), aluno.getNome(), aluno.getMatricula());
                })
                .toList();

        return new DisciplinaProfessorResponse(
                semestre.getId(),
                semestre.getAno(),
                semestre.getPeriodo(),
                disciplina.getId(),
                disciplina.getCodigo(),
                disciplina.getNome(),
                alunos,
                alunos.size());
    }
}
