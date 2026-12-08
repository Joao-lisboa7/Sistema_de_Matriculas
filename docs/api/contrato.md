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

Cada semestre possui no máximo um período. Datas são ISO `YYYY-MM-DD`; `dataInicio` deve ser anterior ou igual a `dataFim`. O cadastro inicia fechado; só períodos fechados podem ter as datas alteradas. Matrículas e cancelamentos só serão aceitos quando o período estiver aberto e a data atual estiver dentro do intervalo inclusivo. O encerramento do período executa o processamento UC09.

## Fase 2C — Consultar disciplinas ofertadas

| Método e rota | Acesso | Entrada | Sucesso | Erros |
|---|---|---|---|---|
| `GET /api/aluno/disciplinas-ofertadas` | `ALUNO` | — | 200 lista `{ semestreId, semestreAno, semestrePeriodo, id, codigo, nome, creditos, vagasRestantes, tipo, inscricoesEncerradas }` | 401; 403; 409 aluno sem curso associado |

A lista contém as disciplinas do currículo de cada semestre cujo período estiver aberto e dentro do intervalo de datas; sem períodos ativos, retorna `200 []`. `semestreId`, `semestreAno` e `semestrePeriodo` identificam a oferta para a matrícula. `tipo` é `OBRIGATORIA` quando `disciplina.cursoId` corresponde ao `cursoId` do aluno e `OPTATIVA` caso contrário. `vagasRestantes` é `max(0, limiteVagas - matriculas ATIVAS da disciplina naquele semestre)`, com limite 60. `inscricoesEncerradas` é verdadeiro quando a disciplina está globalmente `ENCERRADA`, a oferta do semestre já foi processada ou atinge 60 matrículas ativas.

## Fase 2D — Matrícula e cancelamento (UC03/UC04)

| Método e rota | Acesso | Entrada | Sucesso | Erros |
|---|---|---|---|---|
| `GET /api/aluno/semestres/{semestreId}/matriculas` | `ALUNO` | — | 200 lista de matrículas ativas `{ id, disciplinaId, nome, tipo, situacao }` | 401; 403; 404 semestre inexistente |
| `POST /api/aluno/semestres/{semestreId}/matriculas` | `ALUNO` | `{ disciplinaIds }` (lista não vazia) | 201 lista `{ id, disciplinaId, nome, tipo, situacao: "ATIVA" }` | 400 lista/limite inválido; 401; 403; 404 semestre/disciplina inexistente; 409 período fechado, aluno sem curso, disciplina fora do currículo, duplicidade, disciplina encerrada ou sem vaga |
| `DELETE /api/aluno/matriculas/{matriculaId}` | `ALUNO` | — | 200 matrícula com `situacao: "CANCELADA"` | 401; 403 matrícula alheia; 404 inexistente; 409 período fechado ou já cancelada |

O POST valida o lote inteiro antes de gravar, sem matrícula parcial. No semestre, cada aluno pode manter no máximo 4 disciplinas `OBRIGATORIA` e 2 `OPTATIVA`; a validação considera as matrículas ativas existentes e as solicitadas. O aluno só pode matricular disciplinas do currículo de semestre com período aberto e dentro das datas, sem duplicar IDs no lote ou exceder 60 matrículas ativas por disciplina. Matrículas canceladas não ocupam vaga nem contam para os limites; solicitar novamente a mesma disciplina reativa o registro existente se todas as regras ainda forem satisfeitas. O cancelamento altera o estado para `CANCELADA`, preservando o registro e liberando a vaga.

## Fase 2E — Consultar alunos por disciplina (UC05)

| Método e rota | Acesso | Entrada | Sucesso | Erros |
|---|---|---|---|---|
| `GET /api/semestres/{semestreId}/atribuicoes-docentes` | `SECRETARIA` | — | 200 lista `{ disciplinaId, professorId, professorNome }` | 401; 403; 404 semestre inexistente |
| `PUT /api/semestres/{semestreId}/atribuicoes-docentes` | `SECRETARIA` | `{ atribuicoes: [{ disciplinaId, professorId }] }` (substitui o conjunto) | 200 lista atualizada `{ disciplinaId, professorId, professorNome }` | 400 entrada inválida; 401; 403; 404 semestre/disciplina/professor inexistente; 409 disciplina fora do currículo, duplicada ou usuário não é PROFESSOR ativo |
| `GET /api/professor/disciplinas` | `PROFESSOR` | — | 200 lista `{ semestreId, semestreAno, semestrePeriodo, disciplinaId, codigo, nome, alunos: [{ id, nome, matricula? }], totalAlunos }` | 401; 403 |

Cada oferta de disciplina possui no máximo um professor responsável por semestre. A Secretaria só pode atribuir disciplinas que pertençam ao currículo daquele semestre e usuários ativos com papel `PROFESSOR`; omitir uma atribuição na substituição a remove. O professor consulta apenas as atribuições vinculadas ao seu usuário autenticado. `alunos` e `totalAlunos` consideram somente matrículas `ATIVA`; matrículas canceladas não são exibidas nem contadas.

## Fase 2F — Processar disciplinas e avisar alunos (UC09)

| Método e rota | Acesso | Entrada | Sucesso | Erros |
|---|---|---|---|---|
| `GET /api/aluno/notificacoes` | `ALUNO` | — | 200 lista `{ id, titulo, mensagem, criadaEm, lida, semestreId?, disciplinaId? }` | 401; 403 |
| `PATCH /api/aluno/notificacoes/{notificacaoId}/lida` | `ALUNO` | `{ lida: true }` | 200 notificação atualizada | 401; 403 alheia; 404 inexistente |

O encerramento do período processa as disciplinas do currículo do semestre correspondente, contando matrículas `ATIVA`. Com 3 ou mais alunos, a oferta daquele semestre fica `EFETIVADA`; abaixo de 3, fica `CANCELADA`, as matrículas ativas são canceladas e cada aluno afetado recebe uma notificação persistente no sistema. O estado é por semestre, não altera `Disciplina.situacao` global. O processamento e a criação das notificações são idempotentes para o mesmo semestre/disciplina/aluno. O aluno consulta apenas as próprias notificações.

## Fase 2G — Notificar sistema de cobranças (UC10)

Após cada `POST /api/aluno/semestres/{semestreId}/matriculas` bem-sucedido, o backend cria um evento durável de cobrança com snapshot de `{ alunoId, semestreId, disciplinaIds }`, incluindo todas as disciplinas ativas do aluno naquele semestre. O envio é feito por HTTP `POST` para `BILLING_API_URL`; quando `BILLING_API_TOKEN` estiver definido, é enviado como `Authorization: Bearer`. Cada evento envia seu identificador em `Idempotency-Key`.

Sem `BILLING_API_URL`, o evento permanece pendente sem tentativa de rede. Respostas não-2xx e falhas de transporte são registradas no outbox com contagem de tentativas, último erro e próxima tentativa, e retentadas automaticamente com espera exponencial limitada. O evento só é concluído quando o sistema de cobranças responder com 2xx. Nenhuma URL externa é presumida.
