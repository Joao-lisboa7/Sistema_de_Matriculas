import type { Papel } from './auth'

export interface UsuarioCreateRequest {
  login: string
  nome: string
  email: string
  papel: Papel
  senha: string
  matricula?: string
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
