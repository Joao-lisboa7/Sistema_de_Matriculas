package com.sistemadematriculas.backend.matricula.service;

import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.cobranca.service.OutboxCobrancaService;
import com.sistemadematriculas.backend.disciplina.enums.SituacaoDisciplina;
import com.sistemadematriculas.backend.disciplina.model.Disciplina;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import com.sistemadematriculas.backend.matricula.dto.MatriculaRequest;
import com.sistemadematriculas.backend.matricula.dto.MatriculaResponse;
import com.sistemadematriculas.backend.matricula.enums.SituacaoMatricula;
import com.sistemadematriculas.backend.matricula.enums.TipoMatricula;
import com.sistemadematriculas.backend.matricula.model.Matricula;
import com.sistemadematriculas.backend.matricula.repository.OfertaSemestreRepository;
import com.sistemadematriculas.backend.matricula.repository.MatriculaReferenceRepository;
import com.sistemadematriculas.backend.matricula.repository.MatriculaRepository;
import com.sistemadematriculas.backend.periodo.repository.PeriodoMatriculaRepository;
import com.sistemadematriculas.backend.semestre.model.Semestre;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import com.sistemadematriculas.backend.usuario.service.UsuarioService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MatriculaService {

    private static final int LIMITE_VAGAS = 60;
    private static final int LIMITE_OBRIGATORIAS = 4;
    private static final int LIMITE_OPTATIVAS = 2;

    private final UsuarioService usuarioService;
    private final SemestreRepository semestreRepository;
    private final PeriodoMatriculaRepository periodoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final MatriculaReferenceRepository matriculaReferenceRepository;
    private final OfertaSemestreRepository ofertaSemestreRepository;
    private final OutboxCobrancaService outboxCobrancaService;

    public MatriculaService(
            UsuarioService usuarioService,
            SemestreRepository semestreRepository,
            PeriodoMatriculaRepository periodoRepository,
            DisciplinaRepository disciplinaRepository,
            MatriculaRepository matriculaRepository,
            MatriculaReferenceRepository matriculaReferenceRepository,
            OfertaSemestreRepository ofertaSemestreRepository,
            OutboxCobrancaService outboxCobrancaService) {
        this.usuarioService = usuarioService;
        this.semestreRepository = semestreRepository;
        this.periodoRepository = periodoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.matriculaReferenceRepository = matriculaReferenceRepository;
        this.ofertaSemestreRepository = ofertaSemestreRepository;
        this.outboxCobrancaService = outboxCobrancaService;
    }

    public List<MatriculaResponse> listar(String login, String semestreId) {
        Semestre semestre = buscarSemestre(semestreId);
        Usuario aluno = buscarAluno(login);
        List<Matricula> matriculas = matriculaRepository.findByAlunoIdAndSemestreIdAndSituacao(
                aluno.getId(), semestre.getId(), SituacaoMatricula.ATIVA);
        Map<String, Disciplina> disciplinas = buscarDisciplinas(
                matriculas.stream().map(Matricula::getDisciplinaId).toList());
        return matriculas.stream()
                .map(matricula -> response(matricula, disciplinaNome(disciplinas, matricula.getDisciplinaId())))
                .toList();
    }

    public List<MatriculaResponse> matricular(String login, String semestreId, MatriculaRequest request) {
        Semestre semestre = buscarSemestre(semestreId);
        Usuario aluno = buscarAluno(login);
        validarCurso(aluno);
        validarPeriodo(semestreId);

        List<String> disciplinaIds = request.disciplinaIds();
        if (new HashSet<>(disciplinaIds).size() != disciplinaIds.size()) {
            throw conflito("A lista não pode repetir disciplinas.");
        }

        Map<String, Disciplina> disciplinas = buscarDisciplinas(disciplinaIds);
        List<Matricula> existentes = matriculaRepository.findByAlunoIdAndSemestreIdAndSituacao(
                aluno.getId(), semestreId, SituacaoMatricula.ATIVA);

        long obrigatoriasAtivas = existentes.stream()
                .filter(matricula -> matricula.getTipo() == TipoMatricula.OBRIGATORIA)
                .count();
        long optativasAtivas = existentes.stream()
                .filter(matricula -> matricula.getTipo() == TipoMatricula.OPTATIVA)
                .count();
        HashSet<String> curriculo = new HashSet<>(semestre.getDisciplinaIds());
        HashSet<String> ativasDoAluno = new HashSet<>();
        existentes.forEach(matricula -> ativasDoAluno.add(matricula.getDisciplinaId()));

        List<Matricula> gravar = new ArrayList<>();
        for (String disciplinaId : disciplinaIds) {
            Disciplina disciplina = disciplinas.get(disciplinaId);
            if (disciplina == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Disciplina não encontrada.");
            }
            if (!curriculo.contains(disciplinaId)) {
                throw conflito("A disciplina não pertence ao currículo do semestre.");
            }
            if (ofertaSemestreRepository.existsBySemestreIdAndDisciplinaId(semestreId, disciplinaId)) {
                throw conflito("As inscrições para essa oferta foram encerradas.");
            }
            if (ativasDoAluno.contains(disciplinaId)) {
                throw conflito("O aluno já está matriculado nessa disciplina.");
            }
            if (disciplina.getSituacao() == SituacaoDisciplina.ENCERRADA) {
                throw conflito("As inscrições para essa disciplina estão encerradas.");
            }

            TipoMatricula tipo = Objects.equals(disciplina.getCursoId(), aluno.getCursoId())
                    ? TipoMatricula.OBRIGATORIA
                    : TipoMatricula.OPTATIVA;
            if (tipo == TipoMatricula.OBRIGATORIA) {
                obrigatoriasAtivas++;
            } else {
                optativasAtivas++;
            }
            if (obrigatoriasAtivas > LIMITE_OBRIGATORIAS || optativasAtivas > LIMITE_OPTATIVAS) {
                throw limiteInvalido();
            }

            long matriculasAtivas =
                    matriculaReferenceRepository.contarAtivas(disciplinaId, semestreId);
            if (matriculasAtivas >= LIMITE_VAGAS) {
                throw conflito("A disciplina atingiu o limite de vagas.");
            }

            Matricula matricula = matriculaRepository
                    .findByAlunoIdAndDisciplinaIdAndSemestreId(aluno.getId(), disciplinaId, semestreId)
                    .orElseGet(Matricula::new);
            matricula.setAlunoId(aluno.getId());
            matricula.setDisciplinaId(disciplinaId);
            matricula.setSemestreId(semestreId);
            matricula.setTipo(tipo);
            matricula.setSituacao(SituacaoMatricula.ATIVA);
            gravar.add(matricula);
            ativasDoAluno.add(disciplinaId);
        }

        List<MatriculaResponse> respostas = new ArrayList<>();
        for (Matricula matricula : gravar) {
            try {
                Matricula salva = matriculaRepository.save(matricula);
                respostas.add(response(salva, disciplinaNome(disciplinas, salva.getDisciplinaId())));
            } catch (DuplicateKeyException exception) {
                throw conflito("A matrícula já existe.");
            }
        }
        outboxCobrancaService.registrarInscricaoConcluida(aluno.getId(), semestreId);
        return respostas;
    }

    public MatriculaResponse cancelar(String login, String matriculaId) {
        Usuario aluno = buscarAluno(login);
        Matricula matricula = matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Matrícula não encontrada."));
        if (!Objects.equals(matricula.getAlunoId(), aluno.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "A matrícula pertence a outro aluno.");
        }
        if (matricula.getSituacao() == SituacaoMatricula.CANCELADA) {
            throw conflito("A matrícula já está cancelada.");
        }
        validarPeriodo(matricula.getSemestreId());

        Disciplina disciplina = disciplinaRepository.findById(matricula.getDisciplinaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Disciplina não encontrada."));
        matricula.setSituacao(SituacaoMatricula.CANCELADA);
        return response(matriculaRepository.save(matricula), disciplina.getNome());
    }

    private Usuario buscarAluno(String login) {
        Usuario aluno = usuarioService.buscarPorLogin(login);
        if (aluno.getPapel() != Papel.ALUNO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso não permitido.");
        }
        return aluno;
    }

    private void validarCurso(Usuario aluno) {
        if (aluno.getCursoId() == null || aluno.getCursoId().isBlank()) {
            throw conflito("Aluno sem curso associado.");
        }
    }

    private void validarPeriodo(String semestreId) {
        boolean aberto = periodoRepository.findBySemestreId(semestreId)
                .map(periodo -> periodo.estaAberto(LocalDate.now()))
                .orElse(false);
        if (!aberto) {
            throw conflito("O período de matrículas está fechado.");
        }
    }

    private Semestre buscarSemestre(String semestreId) {
        return semestreRepository.findById(semestreId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Semestre não encontrado."));
    }

    private Map<String, Disciplina> buscarDisciplinas(List<String> disciplinaIds) {
        Map<String, Disciplina> disciplinas = new HashMap<>();
        disciplinaRepository.findAllById(disciplinaIds)
                .forEach(disciplina -> disciplinas.put(disciplina.getId(), disciplina));
        return disciplinas;
    }

    private String disciplinaNome(Map<String, Disciplina> disciplinas, String disciplinaId) {
        Disciplina disciplina = disciplinas.get(disciplinaId);
        if (disciplina == null) {
            throw new IllegalStateException("Matrícula referencia uma disciplina inexistente.");
        }
        return disciplina.getNome();
    }

    private MatriculaResponse response(Matricula matricula, String nome) {
        return new MatriculaResponse(
                matricula.getId(), matricula.getDisciplinaId(), nome, matricula.getTipo(), matricula.getSituacao());
    }

    private ResponseStatusException conflito(String mensagem) {
        return new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
    }

    private ResponseStatusException limiteInvalido() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Limite de matrículas excedido.");
    }
}
