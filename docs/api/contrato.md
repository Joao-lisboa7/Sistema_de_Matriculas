# Contrato da API — Fase 1

Base `/api`; JSON em UTF-8. A sessão usa o cookie `JSESSIONID` (HttpOnly).

## Autenticação

CSRF usa o cookie `XSRF-TOKEN`; enviar `X-XSRF-TOKEN` em requisições `POST`,
`PUT`, `PATCH` e `DELETE`.
Na carga inicial, `GET /api/auth/me` também emite `XSRF-TOKEN`, inclusive quando
responde `401`, para permitir o login sem uma rota adicional de bootstrap.

Papéis: `SECRETARIA`, `PROFESSOR`, `ALUNO`.

Erros usam `{ "mensagem": "texto para o usuário", "campos": { "campo": "motivo" } }`.
`campos` é opcional e aparece somente em erros de validação.

| Método e rota | Acesso | Entrada | Sucesso | Erros |
|---|---|---|---|---|
| `POST /api/auth/login` | Público | `{ "login", "senha" }` | 200 `{ "id", "nome", "papel" }` | 400 dados inválidos; 401 `"Usuário ou senha inválidos."` para qualquer falha |
| `POST /api/auth/logout` | Autenticado | Vazio | 204 | 401 |
| `GET /api/auth/me` | Autenticado | Vazio | 200 `{ "id", "login", "nome", "papel" }` | 401 |
| `POST /api/usuarios` | `SECRETARIA` | `{ "login", "nome", "email", "papel", "senha", "matricula?", "cursoId?", "curso?", "departamento?", "cargo?" }` | 201 `{ "id", "login", "nome", "email", "papel" }` | 400; 401; 403 papel incorreto; 409 login existente |

## Rotas da interface

- `/login`
- Após login: `ALUNO` → `/aluno`, `PROFESSOR` → `/professor`, `SECRETARIA` → `/secretaria`
- `/secretaria/usuarios/novo` é restrita à `SECRETARIA`.

## Fase 2A — Gestão acadêmica e de usuários

Todas as rotas abaixo exigem sessão autenticada como `SECRETARIA` e CSRF conforme a seção Autenticação. Respostas nunca incluem senha ou hash. Erros seguem o formato comum: `400` validação, `401` sem sessão, `403` papel incorreto, `404` recurso inexistente e `409` conflito.

| Método e rota | Entrada | Sucesso | Erros adicionais |
|---|---|---|---|
| `GET /api/cursos` | — | 200 lista `{ id, nome, numeroCreditos }` | — |
| `POST /api/cursos` | `{ nome, numeroCreditos }` | 201 `{ id, nome, numeroCreditos }` | — |
| `PUT /api/cursos/{cursoId}` | `{ nome, numeroCreditos }` | 200 `{ id, nome, numeroCreditos }` | — |
| `DELETE /api/cursos/{cursoId}` | — | 204 | 409 se houver disciplinas vinculadas |
| `GET /api/disciplinas` | — | 200 lista `{ id, codigo, nome, creditos, cursoId, situacao }` | — |
| `POST /api/disciplinas` | `{ codigo, nome, creditos, cursoId }` | 201 `{ id, codigo, nome, creditos, cursoId, situacao }` | 409 código já cadastrado |
| `PUT /api/disciplinas/{disciplinaId}` | `{ codigo, nome, creditos, cursoId }` | 200 `{ id, codigo, nome, creditos, cursoId, situacao }` | 409 código em uso |
| `DELETE /api/disciplinas/{disciplinaId}` | — | 204 | 409 se vinculada a currículo ou matrícula |
| `GET /api/semestres` | — | 200 lista `{ id, ano, periodo, disciplinaIds }` | — |
| `POST /api/semestres` | `{ ano, periodo }` (inteiros) | 201 `{ id, ano, periodo, disciplinaIds }` | 409 semestre já cadastrado |
| `PUT /api/semestres/{semestreId}/curriculo` | `{ disciplinaIds }` (substitui o currículo completo) | 200 `{ id, ano, periodo, disciplinaIds }` | 409 disciplina duplicada ou semestre inválido |
| `GET /api/usuarios` | — | 200 lista `{ id, login, nome, email, papel, ativo, matricula?, cursoId?, curso?, departamento?, cargo? }` | — |
| `PUT /api/usuarios/{usuarioId}` | `{ login, nome, email, papel, matricula?, cursoId?, curso?, departamento?, cargo? }` | 200 usuário atualizado, sem credenciais | 409 login em uso |
| `PATCH /api/usuarios/{usuarioId}/status` | `{ ativo }` | 200 usuário atualizado, sem credenciais | — |
| `PUT /api/usuarios/{usuarioId}/senha` | `{ senha }` | 204 | — |

Cursos requerem `nome` não vazio e `numeroCreditos` positivo. Disciplinas requerem código único, nome não vazio, créditos positivos e curso existente; vagas máximas (60) e mínimo (3) seguem os valores do domínio. `ano` e `periodo` são inteiros; como as histórias e o diagrama não definem uma faixa válida para `periodo`, não restringir a valores convencionais (por exemplo, 1 ou 2). Semestres são identificados unicamente por `{ ano, periodo }`; o currículo não pode repetir disciplina nem referenciar disciplina inexistente. Exclusões não removem dados já referenciados.

As alterações de usuário preservam as regras da Fase 1: login único, senha armazenada com BCrypt e autorização aplicada no backend. `cursoId` referencia `Curso`; para novos usuários ALUNO, é obrigatório e deve apontar para curso existente. O campo textual `curso` é preservado para compatibilidade e preenchido com o nome do curso associado. Alunos antigos sem `cursoId` precisam ser associados pela Secretaria antes de consultar ofertas.

## Fase 2B — Período de matrículas

Todas as rotas abaixo exigem sessão autenticada como `SECRETARIA` e CSRF conforme a seção Autenticação. Erros seguem o formato comum: `400` validação, `401` sem sessão, `403` papel incorreto, `404` recurso inexistente e `409` conflito.

| Método e rota | Entrada | Sucesso | Erros adicionais |
|---|---|---|---|
| `GET /api/periodos-matricula` | — | 200 lista `{ id, semestreId, dataInicio, dataFim, aberto }` | — |
| `POST /api/periodos-matricula` | `{ semestreId, dataInicio, dataFim }` | 201 período criado fechado `{ id, semestreId, dataInicio, dataFim, aberto }` | 409 semestre já possui período |
| `PUT /api/periodos-matricula/{periodoId}` | `{ dataInicio, dataFim }` | 200 período atualizado | 409 período aberto |
| `POST /api/periodos-matricula/{periodoId}/abrir` | vazio | 200 período aberto | 409 período já aberto |
| `POST /api/periodos-matricula/{periodoId}/encerrar` | vazio | 200 período encerrado | 409 período já encerrado |

Cada semestre possui no máximo um período. Datas são ISO `YYYY-MM-DD`; `dataInicio` deve ser anterior ou igual a `dataFim`. O cadastro inicia fechado; só períodos fechados podem ter as datas alteradas. Matrículas e cancelamentos só serão aceitos quando o período estiver aberto e a data atual estiver dentro do intervalo inclusivo. O encerramento do período será integrado ao processamento UC09 no bloco 2F.

## Fase 2C — Consultar disciplinas ofertadas

| Método e rota | Acesso | Entrada | Sucesso | Erros |
|---|---|---|---|---|
| `GET /api/aluno/disciplinas-ofertadas` | `ALUNO` | — | 200 lista `{ semestreId, semestreAno, semestrePeriodo, id, codigo, nome, creditos, vagasRestantes, tipo, inscricoesEncerradas }` | 401; 403; 409 aluno sem curso associado |

A lista contém as disciplinas do currículo de cada semestre cujo período estiver aberto e dentro do intervalo de datas; sem períodos ativos, retorna `200 []`. `semestreId`, `semestreAno` e `semestrePeriodo` identificam a oferta para a matrícula. `tipo` é `OBRIGATORIA` quando `disciplina.cursoId` corresponde ao `cursoId` do aluno e `OPTATIVA` caso contrário. `vagasRestantes` é `max(0, limiteVagas - matriculas ATIVAS da disciplina naquele semestre)`, com limite 60. `inscricoesEncerradas` é verdadeiro quando a disciplina está `ENCERRADA` ou atinge 60 matrículas ativas.
