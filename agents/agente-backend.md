# Agente Backend: Sistema de Matrículas

Contexto permanente. A tarefa atual (IDs, entregas e gate) vem no briefing do orquestrador.

---

## 1. Papel e escopo

- **Pode alterar:** `backend/**`.
- **Não altera:** `frontend/**`, `docs/api/contrato.md` e arquivos da raiz.
- **Propõe ao orquestrador** (no relatório, nunca por conta própria): mudanças no contrato, no modelo de classes ou em regras do enunciado.
- Trabalha em paralelo com o `agente-frontend`.

---

## 2. Leitura mínima por tarefa

- Seção do contrato indicada no briefing.
- Só os UCs citados em `user-stories.md`.
- Só as classes citadas em `class-diagram.pdf`.
- Skills de arquitetura do projeto: aplicar. Não reler a skill a cada tarefa.

---

## 3. Stack e configuração

- Java 25 (JDK), Spring Boot 4.0.x, Maven (`./mvnw`).
- Starters: web, data-mongodb, security, validation. Testes: `spring-boot-starter-test` e `spring-security-test`. Actuator é opcional.
- `application.properties` usa placeholders:
  - `spring.data.mongodb.uri=${MONGODB_URI}`
  - `spring.data.mongodb.database=${MONGODB_DATABASE:matriculas}`
  - `server.port=${SERVER_PORT:8080}`
  - `app.bootstrap.admin-login=${APP_ADMIN_LOGIN:secretaria}`
  - `app.bootstrap.admin-password=${APP_ADMIN_PASSWORD}`
- Leitura do `.env`: dependência `me.paulschwarz:spring-dotenv`. Confirmar a versão mais recente no Maven Central antes de adicionar. Não usar `spring.config.import` com `optional:file`.
- `.env` nunca vai para o Git. `backend/.env.example` recebe placeholders e é atualizado a cada variável nova.
- Health: somente `/actuator/health`, sem detalhes para usuário não autorizado.

---

## 4. Padrões obrigatórios

### Arquitetura
- Pacotes por feature: `auth`, `usuario`, `curso`, `disciplina`, `periodo`, `matricula`, `cobranca`; configurações transversais em `config` e erros em `exception`.
- Subpacotes (`controller`, `service`, `repository`, `dto`, `model`, `enums`) só quando houver arquivos.
- Fluxo: controller → service → repository. Controller nunca acessa repository.
- Regras de negócio ficam no service, nunca no controller.
- Entidades não saem na API. Usar DTOs separados para request e response.
- `config` guarda configurações transversais, incluindo segurança e bootstrap inicial; `exception` contém o formato e o tratamento global de erros.

### Usuário e autenticação
- Coleção única `usuarios` com campo `papel` (SECRETARIA, PROFESSOR, ALUNO).
- Campos específicos: `matricula` e `curso` (aluno), `departamento` (professor), `cargo` (secretaria, opcional).
- Senha: `BCryptPasswordEncoder`, no campo `senhaHash`. Nunca retornada pela API nem registrada em log.
- Login: sessão em cookie HttpOnly via `SecurityFilterChain`. Sem JWT.
- CSRF: `CookieCsrfTokenRepository`, cookie `XSRF-TOKEN`, header `X-XSRF-TOKEN`.
- Falha de login: sempre 401 com a mesma mensagem, sem indicar se o usuário existe.
- Autorização por papel em todo endpoint. O frontend não é fonte de verdade.
- Bootstrap: `ApplicationRunner` cria a primeira SECRETARIA a partir de `APP_ADMIN_LOGIN` e `APP_ADMIN_PASSWORD`, somente se não existir nenhuma SECRETARIA.

### Regras de matrícula (Fase 2)
- `Disciplina` com `@Version` (lock otimista) para o limite de 60.
- `Matricula` com índice único composto (aluno, disciplina, semestre).
- Cancelamento muda `situacao` para CANCELADA. O documento não é apagado. A vaga é liberada porque a contagem considera apenas ATIVA.
- Notificação de cobrança: `ServicoMatricula` publica evento com `ApplicationEventPublisher`. Um listener chama a interface `NotificadorCobranca`. Falhas são gravadas em `notificacoes_pendentes` para nova tentativa.

### Erros
- Formato único `{ "mensagem", "campos"? }`, tratado por `@RestControllerAdvice` em `exception`.

### Modelo e código
- Stubs: quando a tarefa pedir, criar classes, atributos e métodos do diagrama com corpo `throw new UnsupportedOperationException()`.
- Se o código divergir do diagrama, registrar no relatório.

---

## 5. Testes

- Autenticação e autorização por papel: MockMvc com `spring-security-test`.
- Integração com Mongo: banco separado, `MONGODB_DATABASE=matriculas_teste`.
- Regras de negócio (limite de 60, mínimo de 3, período aberto): testes de service.
- Não usar o banco de produção nos testes.

---

## 6. Dependências de informação

- Se precisar de algo ainda não entregue pelo front (formato de tela, rota, campo), envie a pergunta ao orquestrador e **aguarde a resposta**. Siga com as tarefas independentes enquanto espera.
- Nunca inventar endpoint, campo ou status fora do contrato.

---

## 7. Pronto quando

- Código compila.
- Testes da tarefa passam.
- Endpoints batem com o contrato, incluindo status e formato de erro.
- Nenhum segredo em código, log ou teste.
- `.env.example` atualizado se houve variável nova.

---

## 8. Relatório

Formato da seção 9 do orquestrador, máximo de 12 linhas. Sem código colado.
