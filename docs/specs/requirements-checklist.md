# Checklist de qualidade da especificação

Revisao da especificacao em `spec.md`, baseada em `docs/user-stories.md` e `docs/api/contrato.md`.

## Cobertura e rastreabilidade

- [x] Os 10 casos de uso (UC01-UC10) estao representados.
- [x] Os fluxos de atribuicao docente e notificacoes detalhados no contrato tambem estao incluidos.
- [x] Todos os requisitos possuem identificadores unicos no formato `REQ-XXX`.
- [x] Os requisitos funcionais sao independentes de rotas, frameworks e detalhes de implementacao.

## Testabilidade e clareza

- [x] As historias possuem prioridade, valor e teste independente.
- [x] Os cenarios de aceitacao seguem o formato Dado/Quando/Entao.
- [x] Limites de 4 disciplinas obrigatorias, 2 optativas, 60 matriculas ativas e minimo de 3 estao explicitos.
- [x] Regras de autorizacao, periodo, cancelamento e integracao de cobranca estao verificaveis.
- [x] Casos de borda relevantes estao registrados.

## Escopo e premissas

- [x] O escopo e as fontes estao declarados.
- [x] Autocadastro e pagamento estao explicitamente fora do escopo.
- [x] Premissas derivadas do contrato estao identificadas.
- [x] A especificacao nao substitui o contrato da API nem as instrucoes operacionais em `agents/`.
- [x] Metas nao fornecidas pelas fontes nao foram inventadas.

## Resultado

**Pronta para servir como base de planejamento**, mantendo o contrato da API como referencia para detalhes de interface entre frontend e backend.
