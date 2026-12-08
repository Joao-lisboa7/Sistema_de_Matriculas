export interface Curso {
  id: string
  nome: string
  numeroCreditos: number
}

export interface CursoRequest {
  nome: string
  numeroCreditos: number
}

export interface Disciplina {
  id: string
  codigo: string
  nome: string
  creditos: number
  cursoId: string
  situacao: string
}

export interface DisciplinaOfertada {
  semestreId: string
  semestreAno: number
  semestrePeriodo: number
  id: string
  codigo: string
  nome: string
  creditos: number
  vagasRestantes: number
  tipo: 'OBRIGATORIA' | 'OPTATIVA'
  inscricoesEncerradas: boolean
}

export interface MatriculaAluno {
  id: string
  disciplinaId: string
  nome: string
  tipo: 'OBRIGATORIA' | 'OPTATIVA'
  situacao: 'ATIVA' | 'CANCELADA'
}

export interface MatriculaCreateRequest {
  disciplinaIds: string[]
}

export interface DisciplinaRequest {
  codigo: string
  nome: string
  creditos: number
  cursoId: string
}

export interface Semestre {
  id: string
  ano: number
  periodo: number
  disciplinaIds: string[]
}

export interface SemestreCreateRequest {
  ano: number
  periodo: number
}

export interface CurriculoRequest {
  disciplinaIds: string[]
}

export interface AtribuicaoDocente {
  disciplinaId: string
  professorId: string
  professorNome: string
}

export interface AtribuicaoDocenteRequest {
  atribuicoes: Array<{
    disciplinaId: string
    professorId: string
  }>
}

export interface AlunoMatriculadoProfessor {
  id: string
  nome: string
  matricula?: string
}

export interface DisciplinaProfessor {
  semestreId: string
  semestreAno: number
  semestrePeriodo: number
  disciplinaId: string
  codigo: string
  nome: string
  alunos: AlunoMatriculadoProfessor[]
  totalAlunos: number
}

export interface NotificacaoAluno {
  id: string
  titulo: string
  mensagem: string
  criadaEm: string
  lida: boolean
  semestreId?: string
  disciplinaId?: string
}

export interface NotificacaoLidaRequest {
  lida: true
}
