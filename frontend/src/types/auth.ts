export type Papel = 'SECRETARIA' | 'PROFESSOR' | 'ALUNO'

export interface AuthUser {
  id: string
  nome: string
  papel: Papel
  login?: string
}

export interface ApiErrorBody {
  mensagem: string
  campos?: Record<string, string>
}
