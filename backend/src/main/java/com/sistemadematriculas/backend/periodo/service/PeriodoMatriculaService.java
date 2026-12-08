package com.sistemadematriculas.backend.periodo.service;

import com.sistemadematriculas.backend.periodo.dto.AtualizarPeriodoMatriculaRequest;
import com.sistemadematriculas.backend.periodo.dto.CriarPeriodoMatriculaRequest;
import com.sistemadematriculas.backend.periodo.dto.PeriodoMatriculaResponse;
import com.sistemadematriculas.backend.periodo.model.PeriodoMatricula;
import com.sistemadematriculas.backend.periodo.repository.PeriodoMatriculaRepository;
import com.sistemadematriculas.backend.matricula.service.ProcessamentoFimPeriodoService;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PeriodoMatriculaService {

    private final PeriodoMatriculaRepository periodoRepository;
    private final SemestreRepository semestreRepository;
    private final ProcessamentoFimPeriodoService processamentoService;

    public PeriodoMatriculaService(
            PeriodoMatriculaRepository periodoRepository,
            SemestreRepository semestreRepository,
            ProcessamentoFimPeriodoService processamentoService) {
        this.periodoRepository = periodoRepository;
        this.semestreRepository = semestreRepository;
        this.processamentoService = processamentoService;
    }

    public List<PeriodoMatriculaResponse> listar() {
        return periodoRepository.findAll().stream().map(this::response).toList();
    }

    public PeriodoMatriculaResponse criar(CriarPeriodoMatriculaRequest request) {
        validarDatas(request.dataInicio(), request.dataFim());
        if (!semestreRepository.existsById(request.semestreId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Semestre não encontrado.");
        }
        if (periodoRepository.existsBySemestreId(request.semestreId())) {
            throw semestreJaPossuiPeriodo();
        }

        PeriodoMatricula periodo = new PeriodoMatricula(
                null, request.semestreId(), request.dataInicio(), request.dataFim(), false);
        try {
            return response(periodoRepository.save(periodo));
        } catch (DuplicateKeyException exception) {
            throw semestreJaPossuiPeriodo(exception);
        }
    }

    public PeriodoMatriculaResponse atualizar(String id, AtualizarPeriodoMatriculaRequest request) {
        PeriodoMatricula periodo = buscar(id);
        if (periodo.isAberto()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Não é possível alterar um período aberto.");
        }
        validarDatas(request.dataInicio(), request.dataFim());
        periodo.setDataInicio(request.dataInicio());
        periodo.setDataFim(request.dataFim());
        return response(periodoRepository.save(periodo));
    }

    public PeriodoMatriculaResponse abrir(String id) {
        PeriodoMatricula periodo = buscar(id);
        if (periodo.isAberto()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O período já está aberto.");
        }
        periodo.setAberto(true);
        return response(periodoRepository.save(periodo));
    }

    public PeriodoMatriculaResponse encerrar(String id) {
        PeriodoMatricula periodo = buscar(id);
        if (!periodo.isAberto()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O período já está encerrado.");
        }
        processamentoService.processar(periodo.getSemestreId());
        periodo.setAberto(false);
        return response(periodoRepository.save(periodo));
    }

    public boolean estaAbertoNoIntervalo(String semestreId, LocalDate data) {
        return periodoRepository.findBySemestreId(semestreId)
                .map(periodo -> periodo.estaAberto(data))
                .orElse(false);
    }

    public boolean estaAberto(String semestreId) {
        return estaAbertoNoIntervalo(semestreId, LocalDate.now());
    }

    private void validarDatas(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio.isAfter(dataFim)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data inicial deve ser anterior ou igual à data final.");
        }
    }

    private PeriodoMatricula buscar(String id) {
        return periodoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Período de matrícula não encontrado."));
    }

    private ResponseStatusException semestreJaPossuiPeriodo() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "O semestre já possui um período de matrícula.");
    }

    private ResponseStatusException semestreJaPossuiPeriodo(DuplicateKeyException cause) {
        return new ResponseStatusException(
                HttpStatus.CONFLICT, "O semestre já possui um período de matrícula.", cause);
    }

    private PeriodoMatriculaResponse response(PeriodoMatricula periodo) {
        return new PeriodoMatriculaResponse(
                periodo.getId(),
                periodo.getSemestreId(),
                periodo.getDataInicio(),
                periodo.getDataFim(),
                periodo.isAberto());
    }
}
