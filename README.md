<!-- Este template foi criado para servir como referência e pode ser facilmente adaptado para diferentes projetos de desenvolvimento -->

---

# 🏷️ Sistema de Matrículas 👨‍💻

> [!NOTE]
> Aplicação web acadêmica para gerenciar matrículas semestrais de alunos, com autenticação por perfil, controle de período, disciplinas, vagas, efetivação de turmas e notificação ao sistema de cobranças.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        O <b>Sistema de Matrículas</b> foi desenvolvido como projeto da disciplina <b>Desenvolvimento de Aplicações Web (DIAW)</b> do curso de Engenharia de Software da PUC Minas. A aplicação resolve o fluxo completo de matrícula acadêmica: a Secretaria cadastra usuários, cursos, disciplinas, semestres e períodos; o aluno consulta as disciplinas ofertadas, realiza sua inscrição e pode cancelar matrículas; o professor acompanha os alunos de suas turmas; e o sistema processa o fim do período, efetivando ou cancelando disciplinas e notificando o setor de cobranças. O projeto utiliza <b>Spring Boot</b> no backend, <b>React + Vite</b> no frontend e <b>MongoDB Atlas</b> como banco de dados, com autenticação por sessão, autorização por papel e documentação do contrato da API.
      </div>
    </td>
    <td>
      <div>
        <img src="https://img.shields.io/badge/Sistema_de_Matr%C3%ADculas-007ec6?style=for-the-badge&logo=googleclassroom&logoColor=white" alt="Logo do Projeto" width="220px"/>
      </div>
    </td>
  </tr> 
</table>

---

## 🚧 Status do Projeto

Projeto concluído com as histórias de usuário **UC01 a UC10** atendidas.

### Exemplos de badges básicos:

[![Status](https://img.shields.io/badge/Status-Concluído-success)](https://github.com/Joao-lisboa7/Sistema_de_Matriculas)
[![Versão](https://img.shields.io/badge/Versão-v1.0.0-blue)](https://github.com/Joao-lisboa7/Sistema_de_Matriculas)
[![Licença](https://img.shields.io/badge/Licença-MIT-green)](#licença)
[![Último commit](https://img.shields.io/github/last-commit/Joao-lisboa7/Sistema_de_Matriculas?branch=main)](https://github.com/Joao-lisboa7/Sistema_de_Matriculas/commits/main)

### Outros exemplos de badges:

[![Versão](https://img.shields.io/badge/Versão-v1.0.0-blue?style=for-the-badge)](https://github.com/Joao-lisboa7/Sistema_de_Matriculas) ![React](https://img.shields.io/badge/React-19.3.1-007ec6?style=for-the-badge&logo=react&logoColor=white) ![TypeScript](https://img.shields.io/badge/TypeScript-6.0.3-007ec6?style=for-the-badge&logo=typescript&logoColor=white) ![Vite](https://img.shields.io/badge/Vite-8.4.0-007ec6?style=for-the-badge&logo=vite&logoColor=white) ![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.10-007ec6?style=for-the-badge&logo=springboot&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-3.10.2-007ec6?style=for-the-badge&logo=apachemaven&logoColor=white) ![MongoDB](https://img.shields.io/badge/MongoDB_Atlas-007ec6?style=for-the-badge&logo=mongodb&logoColor=white) ![GitHub repo size](https://img.shields.io/github/repo-size/Joao-lisboa7/Sistema_de_Matriculas?style=for-the-badge&logo=files) ![GitHub directory file count](https://img.shields.io/github/directory-file-count/Joao-lisboa7/Sistema_de_Matriculas?style=for-the-badge&logo=files) ![GitHub stars](https://img.shields.io/github/stars/Joao-lisboa7/Sistema_de_Matriculas?style=for-the-badge&logo=github) ![GitHub forks](https://img.shields.io/github/forks/Joao-lisboa7/Sistema_de_Matriculas?style=for-the-badge&logo=git) ![GitHub language count](https://img.shields.io/github/languages/count/Joao-lisboa7/Sistema_de_Matriculas?style=for-the-badge&logo=code) ![GitHub commit activity](https://img.shields.io/github/commit-activity/m/Joao-lisboa7/Sistema_de_Matriculas?style=for-the-badge&color=007ec6&logo=gitkraken) ![GitHub last commit](https://img.shields.io/github/last-commit/Joao-lisboa7/Sistema_de_Matriculas?style=for-the-badge&logo=clockify)

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
  - [Exemplos de diagramas](#exemplos-de-diagramas)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#-variáveis-de-ambiente)
     - [1 Back-end (Spring Boot)](#1-back-end-spring-boot)
     - [2 Front-end (React, Vite)](#2-front-end-react-vite)
     - [3 Exemplos de Variáveis de Ambiente na Vercel](#3-exemplos-de-variáveis-de-ambiente-na-vercel)
  - [Instalação de Dependências](#-instalação-de-dependências)
    - [Front-end (React)](#front-end-react)
    - [Back-end (Spring Boot)](#back-end-spring-boot)
  - [Inicialização do Banco de Dados (MongoDB Atlas)](#-inicialização-do-banco-de-dados-mongodb-atlas)
  - [Como Executar a Aplicação](#-como-executar-a-aplicação)
    - [Terminal 1: Back-end (Spring Boot)](#terminal-1-back-end-spring-boot)
    - [Terminal 2: Front-end (React, Vite)](#terminal-2-front-end-react-vite)
    - [Execução Local Completa com Docker Compose (Incluindo Banco de Dados)](#-execução-local-completa-com-docker-compose-incluindo-banco-de-dados)
    - [Passos para build, inicialização e execução](#-passos-para-build-inicialização-e-execução)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
  - [Aplicativo Mobile](#-aplicativo-mobile)
  - [Aplicação Web](#-aplicação-web)
  - [Exemplo de saída no Terminal (para Back-end, API, CLI)](#-exemplo-de-saída-no-terminal-para-back-end-api-cli)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
* 🌐 **Demo Online:** Não disponível no momento — a execução é feita localmente conforme a seção [Instalação e Execução](#-instalação-e-execução).
  > 💻 **Descrição:** O projeto ainda não possui deploy público. O frontend roda via Vite e o backend via Spring Boot.
* 📱 **Download Mobile:** Não se aplica.
  > 📱 **Descrição:** O projeto é uma aplicação web responsiva, sem versão mobile nativa.
* 📖 **Documentação:** [Contrato da API](./docs/api/contrato.md) | [Histórias de Usuário](./docs/user-stories.md) | [Diagrama de Classes](./docs/diagrams/class-diagram.pdf)
  > 📚 **Descrição:** Contrato entre frontend e backend, critérios de aceitação UC01–UC10 e diagrama de classes do sistema.

---

## 📝 Sobre o Projeto

O **Sistema de Matrículas** existe para organizar o processo de matrícula semestral de uma instituição de ensino, substituindo controles manuais por um fluxo único, rastreável e protegido por autenticação.

- **Por que ele existe:** atender ao enunciado do Lab 03 da disciplina DIAW, aplicando na prática conceitos de arquitetura em camadas, segurança, modelagem de domínio, integração entre frontend e backend e persistência em banco NoSQL.
- **Qual problema ele resolve:** centraliza o cadastro de usuários, cursos, disciplinas e semestres; controla o período de matrícula; aplica as regras de 4 disciplinas obrigatórias + 2 optativas; limita cada disciplina a 60 alunos; efetiva turmas com pelo menos 3 alunos; cancela turmas abaixo do mínimo; e notifica o sistema de cobranças.
- **Qual o contexto:** projeto acadêmico do 4º semestre de Engenharia de Software da PUC Minas, desenvolvido com separação entre backend, frontend e documentação.
- **Onde pode ser utilizado:** em cenários reais ou simulados de secretarias acadêmicas, instituições de ensino e protótipos de sistemas de gestão educacional.

O sistema atende três perfis:
- **SECRETARIA:** gerencia usuários, cursos, disciplinas, semestres, currículos, períodos de matrícula e atribuições de professores.
- **ALUNO:** consulta disciplinas ofertadas, realiza matrícula, cancela matrícula e recebe notificações.
- **PROFESSOR:** consulta as disciplinas que ministra e os alunos matriculados em cada uma.

> [!NOTE]
> Esta seção segue boas práticas de documentação profissional e deve ser ajustada conforme o tipo e o objetivo do seu projeto.

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação Segura:** login e logout com sessão em cookie `HttpOnly`, senha protegida com BCrypt e autorização por papel.
- 🛡️ **Proteção CSRF:** cookie `XSRF-TOKEN` e header `X-XSRF-TOKEN` nas operações de escrita.
- 👥 **Gestão de Usuários:** cadastro, alteração, desativação e troca de senha de alunos, professores e secretaria.
- 🎓 **Gestão Acadêmica:** CRUD de cursos, disciplinas e semestres, com currículo por semestre.
- 🗓️ **Período de Matrícula:** abertura e encerramento do período, com bloqueio de matrículas e cancelamentos fora do intervalo.
- 📚 **Consulta de Disciplinas Ofertadas:** nome, créditos, vagas restantes, tipo (obrigatória/optativa) e status de encerramento.
- 📝 **Matrícula do Aluno:** até 4 disciplinas obrigatórias e 2 optativas, com validação de duplicidade, limite de 60 vagas e período aberto.
- ❌ **Cancelamento de Matrícula:** altera a situação para `CANCELADA`, preserva o histórico e libera a vaga.
- 👨‍🏫 **Área do Professor:** lista das disciplinas ministradas, alunos matriculados e total por turma.
- ✅ **Processamento de Fim de Período:** efetiva disciplinas com 3 ou mais alunos e cancela as demais, notificando os alunos afetados.
- 🔔 **Notificações do Aluno:** consulta e marcação de notificações como lidas.
- 💳 **Notificação de Cobrança:** outbox durável com retentativa exponencial, idempotência e integração HTTP com o sistema de cobranças.
- 📱 **Interface Responsiva:** layout adaptável a telas de celular, sem rolagem horizontal.

---

## 🛠 Tecnologias Utilizadas

As seguintes ferramentas, frameworks e bibliotecas foram utilizados na construção deste projeto. Recomenda-se o uso das versões listadas (ou superiores) para garantir a compatibilidade.

### 💻 Front-end

* **Framework/Biblioteca:** React 19.3.1
* **Linguagem/Superset:** TypeScript 6.0.3
* **Estilização:** CSS Modules
* **Gerenciamento de Estado:** React Context API (`AuthContext`) e hooks
* **Roteamento:** React Router 8.5.3 (`createBrowserRouter`, rotas aninhadas e `lazy`)
* **Build Tool:** Vite 8.4.0
* **Ícones:** Lucide React
* **Testes:** Vitest 5.1.2, Testing Library e MSW 3.0.9

### 🖥️ Back-end

* **Linguagem/Runtime:** Java 25 (JDK)
* **Framework:** Spring Boot 4.0.10
* **Build:** Apache Maven 3.10.2 (via Maven Wrapper)
* **Banco de Dados:** MongoDB Atlas
* **Persistência:** Spring Data MongoDB
* **Autenticação:** Spring Security com sessão em cookie `HttpOnly` e CSRF por cookie
* **Validação:** Spring Boot Starter Validation (Bean Validation)
* **Integração HTTP:** Spring RestClient
* **Configuração de ambiente:** `springboot4-dotenv` 5.1.0
* **Utilitários:** Lombok
* **Observabilidade:** Spring Boot Actuator (`/actuator/health`)

### 📱 Mobile (Opcional)

* **Framework:** Não se aplica — o projeto é uma aplicação web responsiva.
* **Ferramentas:** Não se aplica.

### ⚙️ Infraestrutura & DevOps

* **Containerização:** Não utilizada no estado atual do projeto.
* **Orquestração:** Não utilizada.
* **Cloud:** MongoDB Atlas; frontend estático pode ser publicado na Vercel/Netlify e o backend em Render/Railway.
* **CI/CD:** Não configurado no momento.
* **Versionamento:** Git e GitHub.

---

## 🏗 Arquitetura

O sistema é um **monólito modular** com frontend e backend separados. O backend Spring Boot é organizado **por feature**, e cada feature contém as camadas internas necessárias (`controller`, `service`, `repository`, `dto`, `model`, `enums`). O frontend React é organizado por domínio em `features`, com roteamento centralizado, cliente HTTP único e componentes reutilizáveis.

- **Visão geral da arquitetura:** frontend SPA (React + Vite) consumindo uma API REST (Spring Boot) persistida no MongoDB Atlas. A comunicação em desenvolvimento é feita pelo proxy do Vite (`/api` → `http://localhost:8080`).
- **Principais componentes:**
  - `auth`: login, logout, sessão, usuário autenticado e papéis.
  - `usuario`: cadastro e manutenção de usuários pela Secretaria.
  - `curso`, `disciplina`, `semestre`: gestão acadêmica e currículo.
  - `periodo`: abertura e encerramento do período de matrícula.
  - `matricula`: regras de inscrição, cancelamento, ofertas e processamento de fim de período.
  - `professor`: disciplinas e alunos do professor autenticado.
  - `aluno`: consulta de disciplinas ofertadas.
  - `notificacao`: notificações persistentes do aluno.
  - `cobranca`: outbox durável e cliente HTTP do sistema de cobranças.
  - `infra`: segurança, bootstrap da primeira Secretaria e tratamento global de erros.
- **Padrões de design adotados:** MVC em camadas, Repository, Service Layer, DTOs de request/response, enums de domínio, tratamento global de exceções com `@RestControllerAdvice`, eventos de aplicação e padrão Outbox para integração com cobranças.
- **Fluxo de dados:** o frontend chama `lib/api.ts` → API REST → `controller` → `service` (regras de negócio) → `repository` → MongoDB. As respostas usam DTOs e nunca expõem entidades ou senhas.
- **Segurança:** Spring Security com `SecurityFilterChain`, sessão `JSESSIONID` em cookie `HttpOnly`, BCrypt para senhas, CSRF por cookie `XSRF-TOKEN` e autorização por papel no backend. O frontend é apenas uma conveniência de interface; a autorização real está no servidor.
- **Decisões arquiteturais importantes:** banco único MongoDB com coleções por domínio; índice único composto em matrícula (`alunoId`, `disciplinaId`, `semestreId`); índice único por semestre/disciplina em ofertas; validação do limite de 60 vagas com contagem de matrículas ativas e índice único; cancelamento sem exclusão do documento; outbox de cobrança com `Idempotency-Key`.
- **Trade-offs e limitações:** o monólito modular simplifica o desenvolvimento acadêmico, mas não oferece escalabilidade independente por serviço; a autenticação por sessão exige cuidado com CORS/proxy em produção; o projeto não possui CI/CD nem containerização configurados.

### Exemplos de diagramas

Para melhor visualização e entendimento da estrutura do sistema, os diagramas principais estão organizados lado a lado.

| Diagrama de Arquitetura | Detalhe da Arquitetura |
| :---: | :---: |
| **Visão Geral (Macro)** | **Camadas por Feature (Micro)** |
| Frontend React + Vite → API REST Spring Boot → MongoDB Atlas | `controller` → `service` → `repository` → MongoDB |
| **Modelo de Dados (Entidades)** | **Fluxo de Autenticação** |
| [Diagrama de Classes (PDF)](./docs/diagrams/class-diagram.pdf) | Login → `POST /api/auth/login` → sessão `JSESSIONID` + CSRF `XSRF-TOKEN` |
| **Histórias de Usuário** | **Contrato da API** |
| [UC01–UC10](./docs/user-stories.md) | [Contrato completo](./docs/api/contrato.md) |
| **Infraestrutura (Cloud)** | **Fluxo de Matrícula** |
| Frontend estático + Backend Spring Boot + MongoDB Atlas | Aluno → validação de período/limites → matrícula → evento de cobrança |

---

## 🔧 Instalação e Execução

### Pré-requisitos
Certifique-se de que o usuário tenha o ambiente configurado.

* **Java JDK:** Versão **25** ou superior (necessário para o backend Spring Boot).
* **Node.js:** Versão LTS (v20.19+ ou v22.12+) (necessário para o frontend React e para o Vite 8).
* **Gerenciador de Pacotes:** npm (o projeto possui `package-lock.json`).
* **MongoDB Atlas:** conta com um cluster criado e acesso liberado para o IP da máquina.
* **Git:** para clonar o repositório.
* **Docker** (opcional): não é necessário para o fluxo atual, pois o banco utilizado é o MongoDB Atlas.

---

### 🔑 Variáveis de Ambiente

Crie arquivos `.env` específicos e/ou configure as variáveis de ambiente no seu sistema para cada parte da aplicação.

#### 1 Back-end (Spring Boot)

Configure estas variáveis como **variáveis de ambiente do sistema** ou em um arquivo `.env` na pasta `backend/` (lido pelo `springboot4-dotenv`). O arquivo `backend/.env.example` contém os placeholders.

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | String de conexão do MongoDB Atlas. | `mongodb+srv://usuario:senha@cluster.mongodb.net/matriculas` |
| `MONGODB_DATABASE` | Nome do banco de dados. | `matriculas` |
| `SERVER_PORT` | Porta onde o backend será executado. | `8080` |
| `APP_ADMIN_LOGIN` | Login da primeira Secretaria criada no bootstrap. | `secretaria` |
| `APP_ADMIN_PASSWORD` | Senha da primeira Secretaria. | `senha-forte-123` |
| `BILLING_API_URL` | URL do sistema de cobranças (opcional). | `https://cobrancas.exemplo.com/api/inscricoes` |
| `BILLING_API_TOKEN` | Token Bearer do sistema de cobranças (opcional). | `token-do-sistema-de-cobrancas` |

> [!IMPORTANT]
> O `ApplicationRunner` cria a primeira SECRETARIA somente se ainda não existir nenhuma. A senha nunca é retornada pela API nem registrada em log.

#### 2 Front-end (React, Vite)

O frontend **não exige variáveis de ambiente obrigatórias**. Em desenvolvimento, o proxy configurado em `frontend/vite.config.ts` encaminha todas as chamadas `/api` para `http://localhost:8080`.

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `VITE_*` | Nenhuma variável `VITE_` é utilizada pelo código atual. | — |

> **Obs:** Caso o projeto passe a usar variáveis no frontend, elas precisam começar com `VITE_` para que o Vite as inclua no *bundle* do cliente.

---

#### 3. Exemplos de Variáveis de Ambiente na Vercel

A Vercel e outros provedores permitem configurar variáveis no painel (Project Settings > Environment Variables).
Aqui estão exemplos comuns utilizados em aplicações front-end e full-stack:

---

##### **Exemplo 1 – Back-end Spring Boot (Render/Railway)**

```
MONGODB_URI=mongodb+srv://usuario:senha@cluster.mongodb.net/matriculas
MONGODB_DATABASE=matriculas
SERVER_PORT=8080
APP_ADMIN_LOGIN=secretaria
APP_ADMIN_PASSWORD=senha-forte-123
BILLING_API_URL=https://cobrancas.exemplo.com/api/inscricoes
BILLING_API_TOKEN=token-do-sistema-de-cobrancas
```

---

##### **Exemplo 2 – Front-end Vite (Vercel/Netlify)**

```
# Nenhuma variável VITE_ é necessária no código atual.
# O frontend consome /api e depende de proxy/rewrite para o backend.
```

---

##### **Exemplo 3 – MongoDB Atlas**

```
MONGODB_URI=mongodb+srv://usuario:senha@cluster.mongodb.net/matriculas?retryWrites=true&w=majority
```

---

##### **Exemplo 4 – Integração com o sistema de cobranças**

```
BILLING_API_URL=https://cobrancas.exemplo.com/api/inscricoes
BILLING_API_TOKEN=token-do-sistema-de-cobrancas
```

> **Obs:** As variáveis de ambiente em projetos **Vite** precisam começar com `VITE_` para que o Vite as reconheça e as inclua no *bundle* do frontend; variáveis sem esse prefixo não ficam disponíveis no código do cliente.

---

Para adicionar essas variáveis:

1.  Acesse a página de Environment Variables do seu projeto no provedor (Project Settings > Environment Variables).
2.  Clique em **"Add"** para adicionar cada variável com o nome e valor correspondente.

Alternativamente, se estiver desenvolvendo localmente, crie um arquivo **`.env`** dentro da pasta **`backend`** do seu projeto com o seguinte conteúdo:

```
# Variável essencial para conectar ao MongoDB Atlas
MONGODB_URI=mongodb+srv://usuario:senha@cluster.mongodb.net/matriculas
MONGODB_DATABASE=matriculas

# Porta do backend
SERVER_PORT=8080

# Primeira Secretaria criada no bootstrap
APP_ADMIN_LOGIN=secretaria
APP_ADMIN_PASSWORD=senha-forte-123

# Integração opcional com o sistema de cobranças
BILLING_API_URL=https://cobrancas.exemplo.com/api/inscricoes
BILLING_API_TOKEN=token-do-sistema-de-cobrancas
```

> 💡 **Localização:** Garanta que este arquivo esteja em **`/backend/.env`**. O arquivo `.env` é ignorado pelo Git; use `backend/.env.example` como referência.

### 📦 Instalação de Dependências

Clone o repositório e instale as dependências.

1.  **Clone o Repositório:**

```bash
git clone https://github.com/Joao-lisboa7/Sistema_de_Matriculas.git
cd Sistema_de_Matriculas
```

2.  **Instale as Dependências (Monorepo):**

Como o projeto está dividido, você precisa instalar as dependências separadamente para o Front-end (React, usando npm) e garantir que o Back-end (Spring Boot, usando Maven Wrapper) tenha suas dependências resolvidas.

#### Front-end (React)

Acesse a pasta do Front-end e instale as dependências do Node.js:

```bash
cd frontend
npm install
cd .. # Retorna para a raiz
```

#### Back-end (Spring Boot)

O Spring Boot utiliza o **Maven Wrapper** (`./mvnw`) para gerenciar dependências. Execute o comando de instalação/build limpo antes de rodar.

* **Usando Maven (`pom.xml`):**
    ```bash
    cd backend
    ./mvnw clean install
    cd ..
    ```

* **No Windows (PowerShell/CMD):**
    ```bash
    cd backend
    mvnw.cmd clean install
    cd ..
    ```

---

### 💾 Inicialização do Banco de Dados (MongoDB Atlas)

O projeto utiliza **MongoDB Atlas**. Não há migrações SQL nem banco relacional.

1. **Crie o cluster no MongoDB Atlas:**
   - Acesse o [MongoDB Atlas](https://www.mongodb.com/atlas) e crie um cluster (o plano gratuito é suficiente para desenvolvimento).
   - Crie um usuário de banco de dados com permissão de leitura e escrita.
   - Em **Network Access**, libere o IP da sua máquina (ou `0.0.0.0/0` apenas em ambiente de desenvolvimento).

2. **Configure a conexão:**
   - Copie a string de conexão fornecida pelo Atlas.
   - Preencha `MONGODB_URI` e `MONGODB_DATABASE` no arquivo `backend/.env`.
   - O banco padrão é `matriculas`.

3. **Índices e coleções:**
   - O backend está configurado com `spring.data.mongodb.auto-index-creation=true`, portanto os índices declarados nas entidades são criados automaticamente na inicialização.
   - As principais coleções são: `usuarios`, `cursos`, `disciplinas`, `semestres`, `periodos_matricula`, `matriculas`, `ofertas_semestre`, `atribuicoes_docentes`, `notificacoes_aluno` e `outbox_cobranca`.
   - Não é necessário executar scripts de migração.

4. **Primeiro acesso:**
   - Ao subir o backend, o `ApplicationRunner` cria a primeira SECRETARIA com `APP_ADMIN_LOGIN` e `APP_ADMIN_PASSWORD`, desde que ainda não exista nenhuma SECRETARIA cadastrada.

---

### ⚡ Como Executar a Aplicação
Execute a aplicação em modo de desenvolvimento em **dois terminais separados**.

#### Terminal 1: Back-end (Spring Boot)

Inicie a API do Spring Boot. Ela tentará se conectar ao MongoDB Atlas configurado no `.env`.

```bash
cd backend
./mvnw spring-boot:run
```
🚀 *O Back-end estará disponível em **http://localhost:8080**.*
*O health check fica em **http://localhost:8080/actuator/health**.*

---

#### Terminal 2: Front-end (React, Vite)

Inicie o servidor de desenvolvimento do Front-end.

```bash
cd frontend
npm run dev
```
🎨 *O Front-end estará disponível em **http://localhost:5173**.*
*O proxy do Vite encaminha `/api` para `http://localhost:8080`.*

---

#### 🐳 Execução Local Completa com Docker Compose (Incluindo Banco de Dados)

O projeto **não possui `docker-compose.yml`** no estado atual. A execução local é feita com os dois terminais acima e o MongoDB Atlas. Esta seção fica reservada para uma futura containerização dos serviços.

- **No Mac/Windows**: não é necessário iniciar o Docker para o fluxo atual.
- **No Linux**: não é necessário iniciar o serviço Docker para o fluxo atual.

---

#### 📦 Passos para build, inicialização e execução

1. Acesse a pasta raiz do projeto:

```bash
cd Sistema_de_Matriculas
```

2. Suba o backend e o frontend conforme as seções anteriores:

```bash
# Terminal 1
cd backend
./mvnw spring-boot:run

# Terminal 2
cd frontend
npm run dev
```

> [!NOTE]
> 💡 O projeto não utiliza `docker-compose` no momento. O banco de dados é o MongoDB Atlas, configurado por variáveis de ambiente.

3. Verifique se o backend está saudável:

```bash
curl http://localhost:8080/actuator/health
```

4. Acesse o frontend no navegador:

```text
http://localhost:5173
```

5. Para encerrar, finalize os processos dos dois terminais (`Ctrl + C`).

✅ **Em resumo:** a execução local depende de Java 25, Node.js, Maven Wrapper, npm e uma conexão válida com o MongoDB Atlas.

---

## 🚀 Deploy
Instruções claras para deploy em produção.

1.  **Build do Projeto:**
    Execute o build separadamente para os dois artefatos (JAR para o Back-end e arquivos estáticos para o Front-end).

```bash
# 1. Build do Front-end (React/Vite) - Gera a pasta /dist com arquivos estáticos
cd frontend
npm run build

# 2. Build do Back-end (Spring Boot/Maven) - Gera o arquivo .jar executável em /target
cd ../backend
./mvnw clean package
```

2.  **Configuração do Ambiente de Produção:** Defina as variáveis de ambiente no seu provedor (e.g., Render, Railway, Heroku, DigitalOcean).

> 🔑 **Variáveis Cruciais:** Certifique-se de configurar as variáveis de **conexão com o MongoDB Atlas** (`MONGODB_URI`, `MONGODB_DATABASE`), a porta (`SERVER_PORT`), o bootstrap da Secretaria (`APP_ADMIN_LOGIN`, `APP_ADMIN_PASSWORD`) e, se aplicável, a integração de cobrança (`BILLING_API_URL`, `BILLING_API_TOKEN`). No frontend, configure o proxy/rewrite de `/api` para a URL pública do backend.

3.  **Execução em Produção:**
    A forma de execução depende do seu provedor, mas geralmente envolve o seguinte:

```bash
# ☕ Execução do Back-end Spring Boot (Java JAR)
# Este comando inicia a API usando o artefato JAR gerado.
java -jar backend/target/backend-0.0.1-SNAPSHOT.jar

# 🟢 Execução do Front-end (React/Vite)
# O Front-end (arquivos estáticos) não é executado via Node, mas servido por um servidor web.
# Exemplo de servidor de arquivos estáticos (usando Nginx, Vercel, Netlify, etc.)
# Para simular a produção localmente ou rodar em uma VPS simples, use o pacote 'serve':
npm install -g serve
serve -s frontend/dist
```

> [!IMPORTANT]
> Em produção, o frontend e o backend precisam estar sob a mesma origem ou com proxy reverso configurado para que o cookie de sessão `JSESSIONID` e o cookie CSRF `XSRF-TOKEN` funcionem corretamente.

---

## 📂 Estrutura de Pastas

Descreva o propósito das pastas principais.

```
.
├── .github/                     # 🤖 Configurações de automação do repositório.
├── .vscode/                     # ⚙️ Configurações de ambiente da IDE.
├── .gitignore                   # 🧹 Arquivos e pastas ignorados pelo Git.
├── README.md                    # 📘 Documentação principal do projeto.
├── agente-backend.md            # 🤖 Contexto do agente de backend.
├── agente-frontend.md           # 🤖 Contexto do agente de frontend.
├── orquestrador.md              # 🤖 Contexto do agente orquestrador.
│
├── /backend                     # 📁 Aplicação Spring Boot
│   ├── .env.example             # 🧩 Variáveis de ambiente do Back-end.
│   ├── .gitignore               # 🧹 Arquivos ignorados pelo Git no backend.
│   ├── .mvn/                    # 📦 Maven Wrapper.
│   ├── mvnw / mvnw.cmd          # 📦 Scripts do Maven Wrapper.
│   ├── pom.xml                  # 🛠️ Dependências e build Maven.
│   ├── HELP.md                  # 📄 Ajuda gerada pelo Spring Initializr.
│   │
│   ├── /src/main/java/com/sistemadematriculas/backend
│   │   ├── BackendApplication.java  # 🚀 Classe principal do Spring Boot.
│   │   ├── /aluno               # 🎓 Consulta de disciplinas ofertadas.
│   │   ├── /auth                # 🔐 Login, sessão, usuário e papéis.
│   │   ├── /cobranca            # 💳 Outbox e cliente do sistema de cobranças.
│   │   ├── /curso               # 📚 CRUD de cursos.
│   │   ├── /disciplina          # 📖 CRUD de disciplinas.
│   │   ├── /infra               # 🛡️ Segurança, bootstrap e erros globais.
│   │   ├── /matricula           # 📝 Matrícula, ofertas e fim de período.
│   │   ├── /notificacao         # 🔔 Notificações do aluno.
│   │   ├── /periodo             # 🗓️ Período de matrícula.
│   │   ├── /professor           # 👨‍🏫 Disciplinas e alunos do professor.
│   │   ├── /semestre            # 🗂️ Semestres, currículo e atribuições docentes.
│   │   └── /usuario             # 👥 Gestão de usuários pela Secretaria.
│   │
│   ├── /src/main/resources
│   │   └── application.properties   # ⚙️ Configuração da aplicação.
│   │
│   └── /src/test/java/com/sistemadematriculas/backend
│       ├── AuthApiTests.java                 # 🧪 Testes de autenticação e autorização.
│       ├── UsuarioServiceTests.java          # 🧪 Testes de usuários.
│       ├── Fase2AServiceTests.java           # 🧪 Testes de cursos, disciplinas e semestres.
│       ├── PeriodoMatriculaServiceTests.java # 🧪 Testes de período.
│       ├── MatriculaServiceTests.java        # 🧪 Testes de matrícula.
│       ├── DisciplinaOfertadaServiceTests.java # 🧪 Testes de ofertas.
│       ├── AtribuicaoDocenteServiceTests.java  # 🧪 Testes de atribuições.
│       ├── ProfessorDisciplinaServiceTests.java # 🧪 Testes do professor.
│       ├── ProcessamentoFimPeriodoServiceTests.java # 🧪 Testes de fim de período.
│       ├── NotificacaoAlunoServiceTests.java # 🧪 Testes de notificações.
│       ├── OutboxCobrancaServiceTests.java   # 🧪 Testes do outbox.
│       ├── RestClientBillingClientTests.java # 🧪 Testes do cliente de cobrança.
│       └── BootstrapAdminRunnerTests.java    # 🧪 Testes do bootstrap da Secretaria.
│
├── /frontend                    # 📁 Aplicação React + Vite
│   ├── .gitignore               # 🧹 Arquivos ignorados pelo Git no frontend.
│   ├── README.md                # 📘 Documentação padrão do Vite.
│   ├── index.html               # 🌐 Página HTML principal.
│   ├── package.json             # 📦 Dependências e scripts.
│   ├── package-lock.json        # 🔒 Lockfile das dependências.
│   ├── vite.config.ts           # ⚙️ Configuração do Vite, proxy e Vitest.
│   ├── tsconfig*.json           # 🧩 Configurações do TypeScript.
│   ├── eslint.config.js         # ✨ Regras do ESLint.
│   ├── /public                  # 📂 Arquivos estáticos públicos.
│   │
│   └── /src                     # 📂 Código-fonte React
│       ├── main.tsx             # 🚀 Ponto de entrada da aplicação.
│       ├── App.tsx              # 🧩 Componente raiz.
│       ├── index.css            # 🎨 Estilos globais.
│       ├── /app                 # 🧭 Router, ProtectedRoute e erro de rota.
│       ├── /assets              # 🖼️ Recursos estáticos.
│       ├── /components          # 🧱 Componentes reutilizáveis
│       │   ├── /layout          # 🧱 AppShell, Brand e RoleHome.
│       │   └── /ui              # 🧱 FieldError e StatusNotice.
│       ├── /features            # 🧩 Funcionalidades por domínio
│       │   ├── /aluno           # 🎓 Disciplinas ofertadas e notificações.
│       │   ├── /auth            # 🔐 Login, AuthContext e useAuth.
│       │   ├── /cursos          # 📚 Gestão de cursos.
│       │   ├── /disciplinas     # 📖 Gestão de disciplinas.
│       │   ├── /perfil          # 👤 Perfil do usuário.
│       │   ├── /periodos        # 🗓️ Períodos de matrícula.
│       │   ├── /professor       # 👨‍🏫 Disciplinas do professor.
│       │   ├── /secretaria      # 🏫 Atribuições docentes.
│       │   ├── /semestres       # 🗂️ Semestres e currículos.
│       │   └── /usuarios        # 👥 Gestão de usuários.
│       ├── /hooks               # 🎣 Hook useAsync.
│       ├── /lib                 # 🔌 Cliente HTTP central (api.ts).
│       ├── /test                # 🧪 Setup e handlers de teste (MSW).
│       └── /types               # ✉️ Tipos TypeScript.
│
├── /docs                        # 📚 Documentação do projeto
│   ├── /api                     # 🔌 Contrato da API
│   │   └── contrato.md          # 📄 Contrato entre frontend e backend.
│   ├── /diagrams                # 🧬 Diagramas do projeto.
│   │   └── class-diagram.pdf    # 🧬 Diagrama de classes.
│   ├── /images                  # 🖼️ Capturas de tela da aplicação.
│   │   ├── secretaria-usuarios.png             # 🖼️ Tela de gestão de usuários.
│   │   └── secretaria-semestres-curriculo.png  # 🖼️ Tela de semestres e currículo.
│   └── user-stories.md          # 📖 Histórias de usuário UC01–UC10.
│
└── /public                      # 📂 Arquivos públicos na raiz do repositório.
```

---

## 🎥 Demonstração

Use GIFs e prints para mostrar o projeto em ação.  

> [!WARNING]
> Dê preferência a hospedar suas imagens em um **CDN** (Content Delivery Network) ou no **GitHub Pages** para garantir que elas carreguem rapidamente e não quebrem. Saiba mais sobre o GitHub Pages clicando [aqui](https://github.com/joaopauloaramuni/joaopauloaramuni.github.io).

### 📱 Aplicativo Mobile

Não se aplica — o projeto é uma aplicação web responsiva.

### 🌐 Aplicação Web

Para melhor visualização, as telas principais estão organizadas lado a lado. As imagens abaixo são capturas reais da aplicação em execução local.

**Capturas de tela:**

| Gestão de Usuários | Semestres e Currículo |
| :---: | :---: |
| <img src="./docs/images/secretaria-usuarios.png" alt="Tela de gestão de usuários da Secretaria" width="100%"> | <img src="./docs/images/secretaria-semestres-curriculo.png" alt="Tela de semestres e currículo da Secretaria" width="100%"> |
| **Rota:** `/secretaria/usuarios` | **Rota:** `/secretaria/semestres` |

**Mapa de rotas:**

| Tela | Rota |
| :---: | :---: |
| **Página Inicial / Login** | `/login` |
| **Área da Secretaria** | `/secretaria` |
| **Gestão de Usuários** | `/secretaria/usuarios` |
| **Cadastro de Usuário** | `/secretaria/usuarios/novo` |
| **Gestão de Cursos** | `/secretaria/cursos` |
| **Gestão de Disciplinas** | `/secretaria/disciplinas` |
| **Gestão de Semestres** | `/secretaria/semestres` |
| **Períodos de Matrícula** | `/secretaria/periodos` |
| **Atribuições Docentes** | `/secretaria/atribuicoes-docentes` |
| **Área do Aluno** | `/aluno` |
| **Disciplinas Ofertadas / Matrícula** | `/aluno/disciplinas-ofertadas` |
| **Notificações do Aluno** | `/aluno/notificacoes` |
| **Área do Professor** | `/professor` |
| **Disciplinas do Professor** | `/professor/disciplinas` |
| **Perfil do Usuário** | `/perfil` |

### 💻 Exemplo de Saída no Terminal (para Back-end, API, CLI)

Caso o projeto seja focado em serviços de Back-end (API, microserviço, CLI), utilize esta seção para demonstrar a interação com o sistema e a resposta esperada.

#### 1. Demonstração da API (Exemplo com cURL)

Mostra uma chamada simples para um endpoint da API (ex: login e listagem de disciplinas ofertadas).

```bash
# Realiza login da Secretaria e armazena os cookies de sessão e CSRF
curl -i -c cookies-secretaria.txt -X POST 'http://localhost:8080/api/auth/login' \
     -H 'Content-Type: application/json' \
     -d '{"login":"secretaria","senha":"senha-forte-123"}'
```

**Saída Esperada:**
```http
HTTP/1.1 200
Set-Cookie: JSESSIONID=...
Set-Cookie: XSRF-TOKEN=...

{
  "id": "665f1a2b3c4d5e6f7a8b9c0d",
  "nome": "Secretaria",
  "papel": "SECRETARIA"
}
```

```bash
# Realiza login de um aluno cadastrado pela Secretaria
curl -i -c cookies-aluno.txt -X POST 'http://localhost:8080/api/auth/login' \
     -H 'Content-Type: application/json' \
     -d '{"login":"aluno","senha":"senha-aluno"}'
```

**Saída Esperada:**
```http
HTTP/1.1 200
Set-Cookie: JSESSIONID=...
Set-Cookie: XSRF-TOKEN=...

{
  "id": "665f1a2b3c4d5e6f7a8b9c0e",
  "nome": "Aluno Exemplo",
  "papel": "ALUNO"
}
```

```bash
# Consulta as disciplinas ofertadas para o aluno autenticado
curl -b cookies-aluno.txt 'http://localhost:8080/api/aluno/disciplinas-ofertadas'
```

**Saída Esperada:**
```json
[
  {
    "semestreId": "665f1a2b3c4d5e6f7a8b9c11",
    "semestreAno": 2026,
    "semestrePeriodo": 1,
    "id": "665f1a2b3c4d5e6f7a8b9c22",
    "codigo": "ESW001",
    "nome": "Engenharia de Software I",
    "creditos": 4,
    "vagasRestantes": 60,
    "tipo": "OBRIGATORIA",
    "inscricoesEncerradas": false
  }
]
```

```bash
# Realiza a matrícula em um semestre (o token CSRF deve ser enviado no header)
curl -b cookies-aluno.txt -X POST 'http://localhost:8080/api/aluno/semestres/665f1a2b3c4d5e6f7a8b9c11/matriculas' \
     -H 'Content-Type: application/json' \
     -H 'X-XSRF-TOKEN: <token-extraido-do-cookie-XSRF-TOKEN>' \
     -d '{"disciplinaIds":["665f1a2b3c4d5e6f7a8b9c22"]}'
```

**Saída Esperada:**
```json
[
  {
    "id": "665f1a2b3c4d5e6f7a8b9c33",
    "disciplinaId": "665f1a2b3c4d5e6f7a8b9c22",
    "nome": "Engenharia de Software I",
    "tipo": "OBRIGATORIA",
    "situacao": "ATIVA"
  }
]
```

---

#### 2. Demonstração de Execução de CLI/Script

Mostra como executar uma ferramenta de linha de comando ou um script de manutenção do projeto (ex: rodar os testes do backend ou verificar o health check).

```bash
# Verifica a saúde do backend
curl http://localhost:8080/actuator/health
```

**Saída Esperada:**
```json
{
  "status": "UP"
}
```

```bash
# Executa a suíte de testes do backend
cd backend
./mvnw test
```

**Saída Esperada:**
```text
[INFO] Tests run: <quantidade>, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## 🧪 Testes

### Testes Unitários e de Integração
Para rodar os testes da unidade e integração:

```
cd backend
./mvnw test
```
*Ferramenta utilizada: JUnit 5, Spring Boot Test, MockMvc e Spring Security Test.*

Para rodar os testes do frontend:

```
cd frontend
npm test
```
*Ferramenta utilizada: Vitest, Testing Library e MSW.*

### Testes End-to-End (E2E)
Não há suíte E2E configurada no momento. Os fluxos são validados por testes de integração no backend e testes de componente no frontend.

*Ferramenta utilizada: não se aplica.*

---

## 🔗 Documentações utilizadas

Liste aqui links para documentação técnica, referências de bibliotecas complexas ou guias de estilo que foram cruciais para o projeto.

* 📖 **Framework/Biblioteca (Front-end):** [Documentação Oficial do **React**](https://react.dev/reference/react)
* 📖 **Roteamento (Front-end):** [Documentação do **React Router**](https://reactrouter.com/)
* 📖 **Build Tool (Front-end):** [Guia de Configuração do **Vite**](https://vitejs.dev/config/)
* 📖 **Testes (Front-end):** [Documentação do **Vitest**](https://vitest.dev/) e [**Testing Library**](https://testing-library.com/)
* 📖 **Framework (Back-end):** [Documentação Oficial do **Spring Boot**](https://docs.spring.io/spring-boot/docs/current/reference/html/)
* 📖 **Segurança (Back-end):** [Documentação do **Spring Security**](https://docs.spring.io/spring-security/reference/)
* 📖 **Banco de Dados:** [Documentação do **MongoDB Atlas**](https://www.mongodb.com/docs/atlas/)
* 📖 **Persistência:** [Documentação do **Spring Data MongoDB**](https://docs.spring.io/spring-data/mongodb/docs/current/reference/html/)
* 📖 **Containerização:** [Documentação de Referência do **Docker**](https://docs.docker.com/)
* 📖 **Guia de Estilo:** [**Conventional Commits** (Padrão de Mensagens)](https://www.conventionalcommits.org/en/v1.0.0/)
* 📖 **Documentação Interna:** [Contrato da API](./docs/api/contrato.md) | [Histórias de Usuário](./docs/user-stories.md) | [Diagrama de Classes](./docs/diagrams/class-diagram.pdf)

---

## 👥 Autores
Liste os principais contribuidores. Você pode usar links para seus perfis.

Projeto desenvolvido por **João Pedro** — Engenharia de Software, PUC Minas.

| 👤 Nome | 🖼️ Foto | :octocat: GitHub | 💼 LinkedIn | 📤 Gmail |
|---------|----------|-----------------|-------------|-----------|
| João Pedro | <div align="center"><img src="https://github.com/Joao-lisboa7.png" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/Joao-lisboa7"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | <div align="center"><a href="https://www.linkedin.com/in/jo%C3%A3o-pedro-lisboa-augusto-de-brito-7abaa9345"><img src="https://joaopauloaramuni.github.io/image/linkedin2.png" width="50px" height="50px"></a></div> | <div align="center"><a href="mailto:jplisboa.dev@gmail.com"><img src="https://joaopauloaramuni.github.io/image/gmail3.png" width="50px" height="50px"></a></div> |

> [!TIP]
> 💡 **Dica:** Escolha uma foto profissional, preferencialmente de rosto, evitando imagens com baixa qualidade, filtros excessivos ou elementos distrativos.

---

## 🤝 Contribuição
Guia para contribuições ao projeto.

1.  Faça um `fork` do projeto.
2.  Crie uma branch para sua feature (`git checkout -b feature/minha-feature`).
3. Commit suas mudanças (`git commit -m 'feat: Adiciona nova funcionalidade X'`). **(Utilize [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/))**
4.  Faça o `push` para a branch (`git push origin feature/minha-feature`).
5.  Abra um **Pull Request (PR)**.

> [!IMPORTANT]
> 📝 **Regras:** O projeto ainda não possui um arquivo `CONTRIBUTING.md`. Siga o padrão **Conventional Commits** e descreva claramente a mudança no Pull Request.

---

## 🙏 Agradecimentos
Em ambiente acadêmico, citar fontes e inspirações é crucial (integridade acadêmica). Em ambiente profissional, mostra humildade e conexão com a comunidade.

Gostaria de agradecer aos seguintes canais e pessoas que foram fundamentais para o desenvolvimento deste projeto:

* [**Engenharia de Software PUC Minas**](https://www.instagram.com/engsoftwarepucminas/) - Pelo apoio institucional, estrutura acadêmica e fomento à inovação e boas práticas de engenharia.
* [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) - Pelos valiosos ensinamentos sobre **Arquitetura de Software** e **Padrões de Projeto**.
* **Comunidade Spring Boot, React e MongoDB** - Pela documentação oficial e pelo ecossistema open source que sustenta o projeto.

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](https://opensource.org/licenses/MIT)**.

---
