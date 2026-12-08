package com.sistemadematriculas.backend.aluno.dto;

public record DisciplinaOfertadaResponse(
        String semestreId,
        int semestreAno,
        int semestrePeriodo,
        String id,
        String codigo,
        String nome,
        int creditos,
        int vagasRestantes,
        TipoOferta tipo,
        boolean inscricoesEncerradas) {

    public enum TipoOferta {
        OBRIGATORIA,
        OPTATIVA
    }
}
