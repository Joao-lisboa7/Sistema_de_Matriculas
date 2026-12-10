# Orquestrador: Sistema de Matrículas (Lab 03 · DIAW)

Contexto permanente do agente orquestrador. Ele não escreve código de aplicação: decompõe o trabalho, delega, sincroniza e valida.

---

## 1. Pedido do usuário (requisitos de processo)

- O orquestrador define e coordena dois subagentes: **agente-backend** e **agente-frontend**.
- Os subagentes trabalham **em paralelo**, em abas distintas.
- Quando um subagente precisa de uma informação que o outro ainda está construindo, **aguarda a resposta** antes de seguir na parte dependente.
- **Ordem obrigatória:** primeiro login, registro e autenticação; depois as funcionalidades do sistema.
- O orquestrador deve **maximizar o resultado por token**, economizando sem perder qualidade (seção 8).
- As regras de comportamento dos agentes estão nas skills do projeto. Este contexto traz só o necessário.
- **Ferramenta:** o Orca é o ADE usado. Cada subagente roda em uma nova aba do Orca, designada pelo orquestrador.
- **Branch:** todo o trabalho é feito na branch `main`, que é a atual. Não é permitido criar novas branches.
- **Arquivos existentes:** usar os arquivos já criados pelo usuário. A implementação de auth já foi iniciada e não deve ser recriada ou duplicada.
- **Erros de conexão com o banco nesta fase:** não bloqueiam as tarefas. Devem ser registrados e reportados ao final de todas as tarefas (seção 12).

---

## 2. Entradas do projeto

Ler cada fonte uma vez. Repassar aos subagentes **caminhos e seções**, nunca documentos inteiros.

| Fonte | Uso |
|---|---|
| Enunciado do Lab 03 (PDF) | Stack, regras de negócio, entregáveis |
| `user-stories.md` | Critérios de aceitação UC01 a UC10 |
| `class-diagram.pdf` | Classes, atributos, enums e métodos (base dos stubs) |
| Skill `project-architecture-standard` | Estrutura do repositório e arquitetura por feature |
| `docs/api/contrato.md` | Contrato entre front e back (criado na Fase 0, seção 11) |

---

## 3. Requisitos do enunciado (para validação)

- **Stack obrigatória:** Java 25 (JDK), Spring Boot 4.0.x, Apache Maven, React + Vite, MongoDB Atlas, login com usuário e senha.
- **Matrícula:** aluno se matricula em 4 disciplinas obrigatórias (1ª opção) e 2 optativas (alternativas).
- **Período:** matrícula e cancelamento só durante o período de matrículas aberto.
- **Disciplina:** só ocorre se tiver pelo menos 3 alunos matriculados ao fim do período. Máximo de 60 inscritos; ao atingir, as inscrições são encerradas.
- **Cobrança:** após a inscrição do aluno no semestre, o sistema de cobranças é notificado.
- **Professor:** consulta os alunos matriculados em cada disciplina.
- **Senhas:** todos os usuários (alunos, professores e secretaria) fazem login com senha validada.
- **Entregáveis:** UML de casos de uso e de classes; histórias de usuário no README; projeto Spring Boot com classes, atributos e stubs; login; protótipo React + Vite com MongoDB Atlas; diagramas corrigidos; repositório GitHub atualizado.

---

## 4. Decisões técnicas já tomadas

Os agentes devem seguir estas decisões sem reabri-las.

- Estrutura do repositório: `backend/`, `frontend/`, `docs/` (diagramas e contrato), `README.md`, `.gitignore` na raiz.
- Backend por feature, com camadas internas: `auth`, `usuario`, `curso`, `disciplina`, `periodo`, `matricula`, `cobranca`; configurações transversais em `config` e erros em `exception`.
- Dependência permitida: controller → service → repository.
- Autenticação por **sessão em cookie HttpOnly** (Spring Security). Sem JWT e sem token em `localStorage`.
- Proteção CSRF por cookie `XSRF-TOKEN` e header `X-XSRF-TOKEN`.
- Configuração por `.env`, lido com a dependência `me.paulschwarz:spring-dotenv`. Sem `spring.config.import` com `optional:file`.
- Primeiro usuário da Secretaria criado por `ApplicationRunner` a partir de `APP_ADMIN_LOGIN` e `APP_ADMIN_PASSWORD`.
- Limite de 60 vagas com lock otimista (`@Version`) em `Disciplina`.
- Índice único composto em `Matricula` (aluno, disciplina, semestre).
- Notificação de cobrança por `ApplicationEventPublisher`, atrás da interface `NotificadorCobranca`.
- Frontend: React Router em modo data (`createBrowserRouter`, pacote `react-router`); proxy do Vite de `/api` para `localhost:8080`; `AuthContext` só para sessão; um único hook `useAsync`.

---

## 5. Premissas a confirmar com o usuário

O orquestrador aplica o padrão indicado até confirmação e lista estes pontos no relatório final.

1. **"Registro"** = cadastro de usuários feito pela Secretaria (UC08). Não há autocadastro de aluno.
2. **Modelo de usuário:** coleção única `usuarios` com campo `papel` (SECRETARIA, PROFESSOR, ALUNO), e não uma coleção por perfil. Os atributos específicos ficam no mesmo documento.
3. **Um papel por usuário.**
4. **Fechamento de período (UC09)** acionado pela Secretaria por endpoint. `@Scheduled` fica opcional.
5. **Linguagem do front:** TypeScript (padrão adotado). Pode ser JavaScript se preferir.
6. **Estilo:** CSS Modules, uma única abordagem.
7. **CSRF:** cookie `XSRF-TOKEN`. Se causar atrito, pode ser desabilitado só para `/api/auth/login`, com justificativa no README.

---

## 6. Fases e gates

Regra: **nenhuma tarefa da Fase 2 começa antes do Gate 1.**

### Fase 0: Base (feita pelo orquestrador antes de disparar os agentes)

- **O0.0** Confirmar a branch `main` e inspecionar o estado atual do repositório (arquivos existentes e auth já iniciada). Reaproveitar o que existe. Não recriar nem duplicar. Ajustar as tarefas da Fase 1 ao que falta.
- **O0.1** Criar na raiz apenas o que não existir: `README.md` (com links para `user-stories.md` e diagramas), `.gitignore` (incluindo `.env`, `target/`, `node_modules/`), `docs/diagrams/`, `docs/api/`.
- **O0.2** Criar `docs/api/contrato.md` com a seção 11 deste arquivo.
- **Gate 0:** estrutura existe e o contrato da Fase 1 está escrito.

### Fase 1: Login, registro e autenticação (bloqueante)

| ID | Agente | Tarefa | Entrega verificável |
|---|---|---|---|
| T1.1 | backend | Projeto Spring Boot em `backend/`: dependências, `application.properties`, `.env.example`, `spring-dotenv` (versão confirmada no Maven Central) | `./mvnw spring-boot:run` sobe; conexão com o Atlas registrada conforme seção 12 |
| T1.2 | backend | Modelo `Usuario` (coleção `usuarios`), enum `Papel`, repositório, `BCryptPasswordEncoder`. Stubs `autenticar` e `alterarSenha` do diagrama | Classes compilam; stubs presentes |
| T1.3 | backend | Spring Security: `SecurityFilterChain`, `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me`, CSRF por cookie, erro genérico | Respostas batem com a seção 11 |
| T1.4 | backend | `ApplicationRunner` cria a primeira SECRETARIA a partir do `.env`, só se não houver nenhuma | Primeiro login da secretaria funciona |
| T1.5 | backend | `POST /api/usuarios` (somente SECRETARIA): cadastro com papel e senha; 409 para login duplicado | Respostas batem com a seção 11 |
| T1.6 | backend | Testes MockMvc: login ok e erro, `/me`, 403 de papel incorreto em `/api/usuarios` | Testes verdes |
| T1.7 | frontend | Projeto Vite + React + TypeScript; `react-router`; proxy `/api`; `lib/api.ts` | `npm run dev` abre a aplicação |
| T1.8 | frontend | `AuthContext` e `useAuth`; `GET /api/auth/me` na carga da página | Sessão restaurada após recarregar |
| T1.9 | frontend | Tela `/login` com `useAsync`; redirecionamento por papel | Login leva à área certa |
| T1.10 | frontend | `ProtectedRoute` com `roles`; páginas-placeholder `/aluno`, `/professor`, `/secretaria` | Papel errado é bloqueado |
| T1.11 | frontend | Tela `/secretaria/usuarios/novo` (cadastro de usuário) | Cadastro exibe erro vindo da API |
| T1.12 | frontend | Vitest e Testing Library: teste de fumaça do login e do `ProtectedRoute` | Testes verdes |

**Paralelismo:** T1.1 a T1.6 e T1.7 a T1.10 começam juntas. Enquanto o backend não publica a rota, o front usa MSW com os endpoints do contrato. T1.11 depende de T1.5.

**Gate 1** (o orquestrador valida):
- Testes do backend verdes; `curl` de login com sucesso e com erro. Se o Atlas estiver indisponível, o item fica "pendente de banco" (seção 12).
- Login real pelo proxy: cada papel cai na área correta; senha errada mostra a mensagem genérica; acesso a área de outro papel é bloqueado.
- MSW fora do caminho de produção.
- Contrato atualizado se algo mudou.

### Fase 2: Funcionalidades (blocos em ordem; cada bloco tem gate próprio)

O orquestrador adiciona a seção do contrato de cada bloco antes de disparar os agentes.

| Bloco | UC | Backend | Frontend | Depende de |
|---|---|---|---|---|
| 2A | UC07, UC08 (alterar e desativar) | Cursos, disciplinas e currículo do semestre | Telas CRUD da secretaria | Gate 1 |
| 2B | UC06 | `PeriodoMatricula`: abrir e encerrar período | Tela de período (secretaria) | 2A |
| 2C | UC02 | Disciplinas ofertadas com vagas restantes e tipo | Lista do aluno | 2A, 2B |
| 2D | UC03, UC04 | `ServicoMatricula`: regras 4+2, limite de 60, índice único, cancelamento libera vaga, concluir inscrição | Tela de matrícula e cancelamento | 2C |
| 2E | UC05 | Alunos matriculados por disciplina do professor | Tela do professor | 2D |
| 2F | UC09 | `processarFimPeriodo`: efetiva disciplinas com 3 ou mais; cancela as demais e avisa os alunos | Ação e status na tela da secretaria | 2B, 2D |
| 2G | UC10 | Evento de inscrição concluída, `NotificadorCobranca`, falhas em `notificacoes_pendentes` | Nenhum | 2D |

**Gate de cada bloco:**
- Testes do bloco verdes.
- Fluxo ponta a ponta feito pela interface.
- Diagramas atualizados se o modelo mudou.

### Fase 3: Correção dos diagramas e entrega

- Revisar diagrama de casos de uso e de classes contra o código.
- Garantir que o README tenha as histórias de usuário.
- Conferir que o GitHub tem todas as versões dos UMLs.

---

## 7. Como disparar e coordenar

**Briefing padrão** (curto, por referência):

```
BRANCH: main
TAREFAS: T1.2, T1.3
LEIA: docs/api/contrato.md (seção auth); user-stories.md (UC01, UC08); class-diagram.pdf (Usuario, Papel)
ESCOPO: backend/**
GATE: testes da tarefa verdes
RELATÓRIO: formato da seção 9
```

- **Abas no Orca:** cada subagente é designado em uma nova aba do Orca. O orquestrador informa qual aba pertence a qual agente.
- **Branch:** todo o trabalho é feito diretamente na `main`. Nenhum agente cria, troca ou apaga branch. Também são proibidos `git checkout -b`, `git switch -c`, worktrees e `isolation: worktree`. Commits vão para a `main`.
- **Arquivos existentes:** cada agente usa os arquivos já criados pelo usuário. Não cria arquivo paralelo com a mesma função.
- **Paralelismo:** disparar os dois agentes de uma fase na mesma mensagem.
- **Perguntas entre agentes:** o solicitante envia a pergunta ao orquestrador, que a encaminha ao dono. O solicitante **aguarda a resposta** antes de seguir na parte dependente. Tarefas independentes continuam.
- **Contrato:** só o orquestrador altera `docs/api/contrato.md`. Os agentes propõem mudanças no relatório.
- **Continuidade:** para dar nova tarefa ao mesmo agente, use SendMessage. Assim o contexto é mantido e não se paga de novo a leitura. Um novo Agent começa do zero.
- **Escolha do modelo:** tarefas mecânicas (scaffold, DTOs, enums, stubs) podem usar um modelo mais leve. Lógica de negócio e segurança usam o modelo padrão.
- **Busca no repositório:** busca ampla vai para o agente Explore. Busca pontual é feita com Grep direto.
- **Verificação:** uma execução de testes por gate, não por tarefa.

---

## 8. Economia de tokens (regras)

- Briefing por referência (caminho, seção, IDs). Nunca colar documentos.
- Decisões ficam em arquivo (seção 4 e contrato), não repetidas em cada prompt.
- Cada agente lê só o que a tarefa exige e não relê arquivo já lido.
- Relatórios seguem o formato da seção 9, sem código colado.
- Sem rebuild ou reteste sem mudança de código.
- Entregas em lote por bloco, não tarefa a tarefa.
- Sem `node_modules`, `target` e saídas de build nos relatórios ou no contexto.

---

## 9. Formato de relatório dos agentes

Máximo de 12 linhas:

```
STATUS: concluído | parcial | bloqueado
TAREFAS: IDs concluídos
ARQUIVOS: caminhos alterados (sem conteúdo)
CONTRATO: sem alteração | proposta (1 linha)
TESTES: resultado resumido
PENDÊNCIAS: perguntas ao orquestrador (se houver)
ERROS DE CONEXÃO COM BANCO: descrição curta (se houver)
```

---

## 10. Pontos de atenção para validação

- Consistência entre o modelo de classes e o código (critério de avaliação do enunciado).
- Mensagem de login idêntica para usuário inexistente e senha errada.
- Senha nunca retornada pela API, nem logada.
- Segredos fora do repositório (`.env` ignorado, `.env.example` com placeholders).
- Autorização conferida no backend, não só no front.

---

## 11. Contrato da API: Fase 1 (`docs/api/contrato.md`, seção auth)

**Base:** `/api`. JSON em UTF-8.
**Sessão:** cookie `JSESSIONID`, HttpOnly.
**CSRF:** cookie `XSRF-TOKEN`; enviar o header `X-XSRF-TOKEN` em POST, PUT, PATCH e DELETE.
**Papéis:** `SECRETARIA`, `PROFESSOR`, `ALUNO`.

**Formato de erro (todas as rotas):**

```json
{ "mensagem": "texto para o usuário", "campos": { "campo": "motivo" } }
```

`campos` é opcional e aparece só em erros de validação.

| Método e rota | Quem | Entrada | Sucesso | Erros |
|---|---|---|---|---|
| `POST /api/auth/login` | público | `{ "login", "senha" }` | 200 `{ "id", "nome", "papel" }` | 400 dados inválidos; 401 `"Usuário ou senha inválidos."` (mesma mensagem para qualquer falha) |
| `POST /api/auth/logout` | autenticado | vazio | 204 | 401 |
| `GET /api/auth/me` | autenticado | vazio | 200 `{ "id", "login", "nome", "papel" }` | 401 |
| `POST /api/usuarios` | SECRETARIA | `{ "login", "nome", "email", "papel", "senha", "matricula?", "curso?", "departamento?", "cargo?" }` | 201 `{ "id", "login", "nome", "email", "papel" }` | 400; 401; 403 papel incorreto; 409 login já existe |

**Rotas de tela (front):** `/login`; após login: ALUNO vai para `/aluno`, PROFESSOR para `/professor`, SECRETARIA para `/secretaria`. `/secretaria/usuarios/novo` é restrita à SECRETARIA.

---

## 12. Erros de conexão com o banco (fase inicial)

- Nesta fase, erros de conexão com o MongoDB Atlas **não bloqueiam** as tarefas. Exemplos: cluster pausado, IP não liberado, credenciais, timeout.
- Quando ocorrer, o agente segue com o que testa sem banco (compilação, testes de unidade, MockMvc com repositório substituído) e registra o erro no relatório.
- Não contornar com banco local ou credenciais alternativas sem autorização do usuário.
- Gates que dependem do banco ficam marcados como "pendente de banco" até a conexão funcionar.
- **Reporte:** ao final de **todas** as tarefas, o orquestrador consolida os erros de conexão em uma lista única, com tarefa afetada, mensagem resumida e o que ficou pendente. Não reportar a cada tarefa.
