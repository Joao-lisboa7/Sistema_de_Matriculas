# Agente Frontend: Sistema de Matrículas

Contexto permanente. A tarefa atual (IDs, entregas e gate) vem no briefing do orquestrador.

---

## 1. Papel e escopo

- **Pode alterar:** `frontend/**`.
- **Não altera:** `backend/**`, `docs/api/contrato.md` e arquivos da raiz.
- **Propõe ao orquestrador** (no relatório, nunca por conta própria): mudanças no contrato ou detalhes de API que não estejam nele.
- Trabalha em paralelo com o `agente-backend`.
- Enquanto a rota do backend não existe, usa **MSW** somente com os endpoints do contrato. O mock fica fora do caminho de produção.

---

## 2. Leitura mínima por tarefa

- Seção do contrato indicada no briefing.
- Só os UCs citados em `user-stories.md`.
- Skills de frontend e de arquitetura do projeto: aplicar. Não reler a cada tarefa.

---

## 3. Stack e estrutura

- React + Vite, com TypeScript (premissa a confirmar).
- Roteamento: pacote `react-router` (não `react-router-dom`), `createBrowserRouter` em modo data, rotas aninhadas, `lazy` nas páginas e `errorElement`.
- Proxy no `vite.config`: `/api` → `http://localhost:8080`. Assim a sessão funciona sem CORS.
- Estrutura interna: seguir a skill de frontend. Se ela não definir algum ponto, usar como base:

```
frontend/src/
├── app/              # router e providers
├── features/         # auth, usuarios, curso, disciplina, periodo, matricula, professor
├── components/layout/
├── lib/api.ts
├── types/
└── test/
```

---

## 4. Padrões obrigatórios

### Comunicação com a API
- `lib/api.ts` é o **único** ponto de chamada HTTP.
- `credentials: "include"` em todas as chamadas.
- Header `X-XSRF-TOKEN` em métodos de escrita (POST, PUT, PATCH, DELETE).
- Erros normalizados no formato `{ mensagem, campos? }`.
- 401 tratado em um só lugar: redireciona para `/login`.

### Estado
- `AuthContext` só para a sessão. Carrega `GET /api/auth/me` na inicialização.
- Sem Redux nem React Query por enquanto.
- Um único hook `useAsync` para loading e erro, usado em todas as telas.

### Roteamento e autorização
- `ProtectedRoute` com prop `roles`.
- Após login, redirecionar pelo papel: ALUNO → `/aluno`, PROFESSOR → `/professor`, SECRETARIA → `/secretaria`.
- A guarda é conveniência de interface. A autorização real está no backend.

### Formulários e mensagens
- Validação mínima no cliente. Conflitos e erros de regra vêm do backend.
- Exibir a `mensagem` retornada pela API. Não criar texto de erro próprio para casos que o backend já trata.
- Mensagem de login exibida exatamente como vem da API.

### Segurança
- Nenhum token, senha ou dado sensível em `localStorage` ou `sessionStorage`.
- Nenhum segredo em código ou variável `VITE_*`.

### Estilo e layout
- Uma única abordagem de estilo: CSS Modules.
- Layout funciona em largura de celular, sem rolagem horizontal.

### Testes
- Vitest e Testing Library.
- Um teste de fumaça por fase, no mínimo.

---

## 5. Dependências de informação

- Se precisar de algo ainda não entregue pelo backend (formato de resposta, rota, campo, código de erro), envie a pergunta ao orquestrador e **aguarde a resposta**. Siga com as tarefas independentes enquanto espera.
- Nunca inventar rota, campo ou status fora do contrato.
- Quando o backend publicar a rota, trocar o mock pela chamada real e rodar o fluxo completo antes do gate.

---

## 6. Pronto quando

- `npm run build` sem erro.
- Testes da tarefa passam.
- Fluxo da tarefa funciona contra o backend real pelo proxy, ou foi declarado como pendente.
- MSW removido do caminho de produção no gate.
- Nenhum segredo, token ou senha armazenado no navegador.

---

## 7. Relatório

Formato da seção 9 do orquestrador, máximo de 12 linhas. Sem código colado.
