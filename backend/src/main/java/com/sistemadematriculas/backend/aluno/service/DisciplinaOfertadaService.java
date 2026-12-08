package com.sistemadematriculas.backend.aluno.service;

import com.sistemadematriculas.backend.aluno.dto.DisciplinaOfertadaResponse;
import com.sistemadematriculas.backend.aluno.dto.DisciplinaOfertadaResponse.TipoOferta;
import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.disciplina.enums.SituacaoDisciplina;
import com.sistemadematriculas.backend.disciplina.model.Disciplina;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import com.sistemadematriculas.backend.matricula.repository.MatriculaReferenceRepository;
import com.sistemadematriculas.backend.matricula.repository.OfertaSemestreRepository;
import com.sistemadematriculas.backend.periodo.repository.PeriodoMatriculaRepository;
import com.sistemadematriculas.backend.semestre.model.Semestre;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import com.sistemadematriculas.backend.usuario.service.UsuarioService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DisciplinaOfertadaService {

    private static final int LIMITE_VAGAS = 60;

    private final UsuarioService usuarioService;
    private final SemestreRepository semestreRepository;
    private final PeriodoMatriculaRepository periodoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaReferenceRepository matriculaRepository;
    private final OfertaSemestreRepository ofertaRepository;

    public DisciplinaOfertadaService(
            UsuarioService usuarioService,
            SemestreRepository semestreRepository,
            PeriodoMatriculaRepository periodoRepository,
            DisciplinaRepository disciplinaRepository,
            MatriculaReferenceRepository matriculaRepository,
            OfertaSemestreRepository ofertaRepository) {
        this.usuarioService = usuarioService;
        this.semestreRepository = semestreRepository;
        this.periodoRepository = periodoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.ofertaRepository = ofertaRepository;
    }

    public List<DisciplinaOfertadaResponse> listar(String login) {
        Usuario aluno = usuarioService.buscarPorLogin(login);
        if (aluno.getPapel() != Papel.ALUNO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso não permitido.");
        }
        if (aluno.getCursoId() == null || aluno.getCursoId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Aluno sem curso associado.");
        }

        LocalDate hoje = LocalDate.now();
        List<DisciplinaOfertadaResponse> ofertas = new ArrayList<>();
        for (Semestre semestre : semestreRepository.findAll()) {
            boolean periodoAtivo = periodoRepository.findBySemestreId(semestre.getId())
                    .map(periodo -> periodo.estaAberto(hoje))
                    .orElse(false);
            if (!periodoAtivo) {
                continue;
            }

            List<String> disciplinaIds = semestre.getDisciplinaIds();
            Map<String, Disciplina> disciplinasPorId = new HashMap<>();
            disciplinaRepository.findAllById(disciplinaIds)
                    .forEach(disciplina -> disciplinasPorId.put(disciplina.getId(), disciplina));

            for (String disciplinaId : disciplinaIds) {
                Disciplina disciplina = disciplinasPorId.get(disciplinaId);
                if (disciplina == null) {
                    throw new IllegalStateException("Currículo referencia uma disciplina inexistente.");
                }

                long matriculasAtivas =
                        matriculaRepository.contarAtivas(disciplinaId, semestre.getId());
                int vagasRestantes = (int) Math.max(0, LIMITE_VAGAS - matriculasAtivas);
                boolean encerrada = disciplina.getSituacao() == SituacaoDisciplina.ENCERRADA
                        || ofertaRepository.existsBySemestreIdAndDisciplinaId(semestre.getId(), disciplinaId)
                        || matriculasAtivas >= LIMITE_VAGAS;
                TipoOferta tipo = Objects.equals(disciplina.getCursoId(), aluno.getCursoId())
                        ? TipoOferta.OBRIGATORIA
                        : TipoOferta.OPTATIVA;

                ofertas.add(new DisciplinaOfertadaResponse(
                        semestre.getId(),
                        semestre.getAno(),
                        semestre.getPeriodo(),
                        disciplina.getId(),
                        disciplina.getCodigo(),
                        disciplina.getNome(),
                        disciplina.getCreditos(),
                        vagasRestantes,
                        tipo,
                        encerrada));
            }
        }
        return ofertas;
    }
}
