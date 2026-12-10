# Sistema de Matrículas

Aplicação web acadêmica para gerenciar a matrícula semestral de alunos. A Secretaria mantém usuários, cursos, disciplinas, semestres e períodos; o aluno consulta disciplinas e se matricula; o professor acompanha suas turmas; e o sistema efetiva ou cancela turmas e notifica o setor de cobranças ao fim do período.

## Stack

- Java 25
- Spring Boot 4.0.x (4.0.10 em `backend/pom.xml`)
- Maven, com Maven Wrapper em `backend/mvnw`
- React + Vite com TypeScript
- MongoDB Atlas

## Pré-requisitos

- JDK 25
- Maven ou o Maven Wrapper do projeto
- Node.js LTS
- Conta no MongoDB Atlas com cluster ativo e o IP da máquina liberado

## Configuração

### Backend

Copie `backend/.env.example` para `backend/.env` e preencha os valores. O `.env` é ignorado pelo Git; o `.env.example` é a referência versionada.

| Variável | Descrição |
| :--- | :--- |
| `MONGODB_URI` | String de conexão do MongoDB Atlas. |
| `MONGODB_DATABASE` | Nome do banco de dados. Valor padrão: `matriculas`. |
| `SERVER_PORT` | Porta HTTP do backend. Valor padrão: `8080`. |
| `APP_ADMIN_LOGIN` | Login da primeira Secretaria, criada na primeira inicialização. |
| `APP_ADMIN_PASSWORD` | Senha da primeira Secretaria. Obrigatória quando ainda não existe usuário com papel `SECRETARIA`. |
| `APP_CORS_ALLOWED_ORIGINS` | Origens permitidas no CORS, separadas por vírgula. O padrão é `http://localhost:5173` em `application.properties`. Para sobrescrever, defina a variável de ambiente; ela não está no `.env.example` atual. |

`MONGODB_URI`, `MONGODB_DATABASE`, `SERVER_PORT`, `APP_ADMIN_LOGIN` e `APP_ADMIN_PASSWORD` estão em `backend/.env.example`.

Na primeira inicialização, um `ApplicationRunner` cria a Secretaria com `APP_ADMIN_LOGIN` e `APP_ADMIN_PASSWORD` se não existir nenhum usuário com papel `SECRETARIA`. A senha é gravada com BCrypt e não é retornada pela API nem registrada em log.

## Como executar

### Backend

A partir de `backend`:

```bash
cd backend
./mvnw spring-boot:run
```

No Windows:

```bash
cd backend
mvnw.cmd spring-boot:run
```

Com Maven instalado:

```bash
cd backend
mvn spring-boot:run
```

O backend sobe em `http://localhost:8080`. O health check fica em `http://localhost:8080/actuator/health`.

### Frontend

A partir de `frontend`:

```bash
cd frontend
npm install
npm run dev
```

O frontend sobe em `http://localhost:5173`. O Vite encaminha `/api` para `http://localhost:8080` em desenvolvimento, conforme `frontend/vite.config.ts`. O backend configura o CORS em `app.cors.allowed-origins`, que pode ser sobrescrito por `APP_CORS_ALLOWED_ORIGINS`.

### Testes

A partir de `backend`:

```bash
cd backend
./mvnw test
```

## Perfis e autenticação

- `SECRETARIA`: gerencia usuários, cursos, disciplinas, semestres, currículos e períodos de matrícula.
- `PROFESSOR`: consulta as disciplinas que ministra e os alunos matriculados em cada uma.
- `ALUNO`: consulta disciplinas ofertadas, realiza e cancela matrículas e recebe notificações.
- Não há autocadastro. A Secretaria cadastra alunos, professores e demais usuários da Secretaria.
- O login usa usuário e senha. A senha é armazenada com BCrypt.
- A sessão usa cookie `HttpOnly` (`JSESSIONID`). Não há JWT.
- Credenciais inválidas recebem a mensagem genérica `Usuário ou senha inválidos.`, sem indicar se o usuário existe.
- Operações de escrita usam CSRF por cookie `XSRF-TOKEN` e header `X-XSRF-TOKEN`.

## Regras de negócio principais

- Matrícula em até 4 disciplinas obrigatórias (1ª opção) e 2 optativas (alternativas).
- Matrícula e cancelamento somente durante o período de matrículas aberto.
- Cada disciplina tem no máximo 60 inscritos; ao atingir o limite, as inscrições são encerradas.
- A disciplina só ocorre com pelo menos 3 alunos ao fim do período; abaixo disso, é cancelada e os alunos são avisados.
- Ao concluir a inscrição no semestre, o sistema notifica o sistema de cobranças. Falhas ficam registradas para nova tentativa.

## Arquitetura

O projeto separa `backend/`, `frontend/` e `docs/`. O backend é um monólito modular em Spring Boot, organizado por feature. O frontend é uma SPA React que consome a API REST.

### Backend

Pacote base: `com.sistemadematriculas.backend`.

Features na raiz do pacote: `aluno`, `auth`, `cobranca`, `curso`, `disciplina`, `matricula`, `notificacao`, `periodo`, `professor`, `semestre` e `usuario`.

As features que persistem dados próprios usam `controller`, `service`, `repository`, `dto` e `model`; algumas também têm `enums`. `aluno`, `professor` e `usuario` reutilizam modelos e repositórios de outras features e têm `controller`, `service` e `dto`.

Pacotes transversais:

- `config`: Spring Security, CORS e bootstrap da primeira Secretaria. A conexão com o MongoDB é configurada em `backend/src/main/resources/application.properties`.
- `exception`: `ApiError` e `RestExceptionHandler`, com tratamento global de erros.

Fluxo de uma requisição: `controller` -> `service` -> `repository` -> MongoDB. As bordas usam DTOs; entidades e senhas não são expostas.

### Frontend

Estrutura em `frontend/src`:

- `app`: router, `ProtectedRoute` e `RouteError`.
- `components/layout`: `AppShell`, `Brand` e `RoleHome`.
- `components/ui`: `FieldError` e `StatusNotice`.
- `features`: `aluno`, `auth`, `cursos`, `disciplinas`, `perfil`, `periodos`, `professor`, `secretaria`, `semestres` e `usuarios`.
- `hooks`: `useAsync`.
- `lib`: `api.ts`, cliente HTTP central.
- `test`: configuração dos testes.
- `types`: tipos TypeScript.
- `App.tsx`, `main.tsx` e `index.css` na raiz de `src`.

## Estrutura de pastas

```text
.
├── .github/                     # Automação do repositório.
├── .vscode/                     # Configuração da IDE.
├── agents/                      # Contexto dos agentes do projeto.
│   ├── agente-backend.md
│   ├── agente-frontend.md
│   └── orquestrador.md
├── backend/                     # API Spring Boot.
│   ├── .mvn/                    # Maven Wrapper.
│   ├── .env.example             # Referência das variáveis de ambiente.
│   ├── .gitattributes
│   ├── .gitignore
│   ├── HELP.md
│   ├── mvnw
│   ├── mvnw.cmd
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/sistemadematriculas/backend/
│       │   │   ├── BackendApplication.java
│       │   │   ├── aluno/           # Consulta de disciplinas ofertadas.
│       │   │   ├── auth/            # Login, sessão e usuários.
│       │   │   ├── cobranca/        # Outbox e cliente de cobranças.
│       │   │   ├── config/          # Segurança, CORS e bootstrap.
│       │   │   ├── curso/           # Cursos.
│       │   │   ├── disciplina/      # Disciplinas.
│       │   │   ├── exception/       # Tratamento global de erros.
│       │   │   ├── matricula/       # Matrícula, ofertas e fim de período.
│       │   │   ├── notificacao/     # Notificações do aluno.
│       │   │   ├── periodo/         # Período de matrícula.
│       │   │   ├── professor/       # Turmas do professor.
│       │   │   ├── semestre/        # Semestres, currículo e atribuições.
│       │   │   └── usuario/         # Gestão de usuários pela Secretaria.
│       │   └── resources/
│       │       └── application.properties
│       └── test/java/com/sistemadematriculas/backend/
│           ├── AtribuicaoDocenteServiceTests.java
│           ├── AuthApiTests.java
│           ├── BootstrapAdminRunnerTests.java
│           ├── DisciplinaOfertadaServiceTests.java
│           ├── Fase2AServiceTests.java
│           ├── MatriculaServiceTests.java
│           ├── NotificacaoAlunoServiceTests.java
│           ├── OutboxCobrancaServiceTests.java
│           ├── PeriodoMatriculaServiceTests.java
│           ├── ProcessamentoFimPeriodoServiceTests.java
│           ├── ProfessorDisciplinaServiceTests.java
│           ├── RestClientBillingClientTests.java
│           └── UsuarioServiceTests.java
├── docs/                        # Documentação do projeto.
│   ├── api/
│   │   └── contrato.md
│   ├── diagrams/
│   │   └── class-diagram.pdf
│   ├── images/
│   │   ├── secretaria-semestres-curriculo.png
│   │   └── secretaria-usuarios.png
│   └── user-stories.md
├── frontend/                    # SPA React + Vite.
│   ├── public/
│   ├── src/
│   │   ├── app/                 # Router, ProtectedRoute e RouteError.
│   │   ├── assets/
│   │   ├── components/
│   │   │   ├── layout/          # AppShell, Brand e RoleHome.
│   │   │   └── ui/              # FieldError e StatusNotice.
│   │   ├── features/
│   │   │   ├── aluno/
│   │   │   ├── auth/
│   │   │   ├── cursos/
│   │   │   ├── disciplinas/
│   │   │   ├── perfil/
│   │   │   ├── periodos/
│   │   │   ├── professor/
│   │   │   ├── secretaria/
│   │   │   ├── semestres/
│   │   │   └── usuarios/
│   │   ├── hooks/               # useAsync.
│   │   ├── lib/                 # Cliente HTTP api.ts.
│   │   ├── test/                # Configuração e mocks dos testes.
│   │   ├── types/               # Tipos TypeScript.
│   │   ├── App.tsx
│   │   ├── index.css
│   │   └── main.tsx
│   ├── .gitignore
│   ├── eslint.config.js
│   ├── index.html
│   ├── package-lock.json
│   ├── package.json
│   ├── README.md
│   ├── tsconfig.app.json
│   ├── tsconfig.json
│   ├── tsconfig.node.json
│   └── vite.config.ts
├── .gitignore
└── README.md
```

Pastas geradas, como `target/`, `node_modules/` e `dist/`, e o arquivo `backend/.env` não são listados.

## Capturas de tela

### Gestão de usuários

<img src="docs/images/secretaria-usuarios.png" alt="Tela de gestão de usuários da Secretaria" width="100%">

Rota: `/secretaria/usuarios`

### Semestres e currículo

<img src="docs/images/secretaria-semestres-curriculo.png" alt="Tela de semestres e currículo da Secretaria" width="100%">

Rota: `/secretaria/semestres`

## Histórias de usuário

Conteúdo de `docs/user-stories.md`.

### UC01: Autenticar no sistema

**Como** aluno, professor ou membro da secretaria, **quero** entrar no sistema com usuário e senha, **para** acessar as funcionalidades permitidas ao meu perfil.

**Critérios de aceitação:**

- O login exige usuário e senha.
- A senha é validada contra a credencial armazenada.
- Credenciais inválidas são rejeitadas com mensagem genérica.
- Cada perfil acessa apenas as funcionalidades correspondentes.

### UC02: Consultar disciplinas ofertadas

**Como** aluno, **quero** ver as disciplinas ofertadas no semestre com o período de matrícula aberto, **para** escolher quais disciplinas cursar.

**Critérios de aceitação:**

- São exibidas apenas disciplinas do semestre com período de matrícula aberto.
- Para cada disciplina, são exibidos nome, créditos, vagas restantes e se é obrigatória ou optativa.
- Disciplinas com 60 alunos inscritos aparecem como encerradas.

### UC03: Matricular-se em disciplinas

**Como** aluno, **quero** me matricular em até 4 disciplinas obrigatórias e 2 optativas, **para** completar minha inscrição no semestre.

**Critérios de aceitação:**

- A matrícula só é permitida durante o período de matrículas aberto.
- São aceitas no máximo 4 matrículas como obrigatórias (1ª opção) e 2 como optativas (alternativas).
- Não é permitido matricular-se em disciplina com 60 alunos inscritos ou com inscrições encerradas.
- Não é permitido matricular-se duas vezes na mesma disciplina.
- Ao concluir a inscrição no semestre, o sistema dispara a notificação ao sistema de cobranças (UC10).

### UC04: Cancelar matrícula

**Como** aluno, **quero** cancelar uma matrícula feita anteriormente, **para** liberar a vaga e ajustar minha inscrição.

**Critérios de aceitação:**

- O cancelamento só é permitido durante o período de matrículas aberto.
- Ao cancelar, a vaga na disciplina é liberada para outros alunos.
- O aluno só pode cancelar as próprias matrículas.

### UC05: Consultar alunos matriculados

**Como** professor, **quero** ver a lista de alunos matriculados em cada uma das minhas disciplinas, **para** acompanhar minha turma.

**Critérios de aceitação:**

- São listadas apenas as disciplinas que o professor ministra.
- Para cada disciplina, são exibidos os alunos matriculados e a quantidade total.

### UC06: Gerenciar período de matrículas

**Como** membro da secretaria, **quero** abrir e encerrar os períodos de matrícula, **para** controlar quando os alunos podem se matricular ou cancelar matrículas.

**Critérios de aceitação:**

- É possível definir data de início e fim do período para o semestre.
- Não há matrículas nem cancelamentos fora do período aberto.
- Ao encerrar o período, o sistema executa o processamento de disciplinas (UC09).

### UC07: Gerenciar currículo do semestre

**Como** membro da secretaria, **quero** cadastrar cursos, disciplinas e o currículo de cada semestre, **para** definir quais disciplinas são oferecidas.

**Critérios de aceitação:**

- Cada curso possui nome e número de créditos.
- Cada curso é composto por diversas disciplinas.
- Cada semestre possui um currículo com as disciplinas ofertadas.

### UC08: Gerenciar usuários

**Como** membro da secretaria, **quero** cadastrar e manter alunos e professores, incluindo suas credenciais, **para** manter o cadastro de usuários do sistema atualizado.

**Critérios de aceitação:**

- É possível cadastrar, alterar e desativar alunos e professores.
- Cada usuário recebe credencial de acesso (usuário e senha).
- A senha é armazenada de forma protegida, nunca em texto puro.

### UC09: Efetivar ou cancelar disciplinas ao fim do período

**Como** membro da secretaria, **quero** que o sistema efetive ou cancele cada disciplina ao final do período de matrículas, **para** que só ocorram disciplinas com número mínimo de alunos.

**Critérios de aceitação:**

- Disciplinas com pelo menos 3 alunos matriculados são efetivadas para o semestre seguinte.
- Disciplinas com menos de 3 alunos são canceladas.
- Os alunos das disciplinas canceladas são informados.

### UC10: Notificar sistema de cobranças

**Como** sistema de cobranças, **quero** receber a notificação de que um aluno se inscreveu em um semestre, **para** cobrar o aluno pelas disciplinas daquele semestre.

**Critérios de aceitação:**

- A notificação é enviada após a conclusão da inscrição do aluno no semestre.
- A notificação contém identificador do aluno, semestre e disciplinas matriculadas.
- Falhas de envio são registradas para nova tentativa.

## Diagramas

Não há imagens SVG ou PNG dos diagramas em `docs/diagrams/`.

| Diagrama | Situação |
| :--- | :--- |
| Casos de uso | Pendente. Não há imagem nem arquivo fonte em `docs/diagrams/`. |
| Classes | Arquivo fonte em PDF: <a href="docs/diagrams/class-diagram.pdf">class-diagram.pdf</a>. Não há SVG ou PNG para exibição no README. |

Ação necessária: exportar os dois diagramas para SVG ou PNG, ou fornecer os fontes PlantUML ou Mermaid em `docs/diagrams/`.

## Contrato da API

O contrato entre frontend e backend está em <a href="docs/api/contrato.md">docs/api/contrato.md</a>.

## Autor

Projeto desenvolvido por João Pedro — Engenharia de Software, PUC Minas.
