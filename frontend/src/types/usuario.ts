import type { Papel } from './auth'

export interface UsuarioCreateRequest {
  login: string
  nome: string
  email: string
  papel: Papel
  senha: string
  matricula?: string
  cursoId?: string
  curso?: string
  departamento?: string
  cargo?: string
}

export interface UsuarioCreated {
  id: string
  login: string
  nome: string
  email: string
  papel: Papel
}

export interface Usuario extends UsuarioCreated {
  ativo: boolean
  matricula?: string
  cursoId?: string
  curso?: string
  departamento?: string
  cargo?: string
}

export type UsuarioUpdateRequest = Omit<UsuarioCreateRequest, 'senha'>
