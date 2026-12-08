export interface PeriodoMatricula {
  id: string
  semestreId: string
  dataInicio: string
  dataFim: string
  aberto: boolean
}

export interface PeriodoMatriculaCreateRequest {
  semestreId: string
  dataInicio: string
  dataFim: string
}

export interface PeriodoMatriculaUpdateRequest {
  dataInicio: string
  dataFim: string
}
