# Histórias de Usuário: Sistema de Matrículas

Dec 3, 2026 · @João Pedro

## UC01: Autenticar no sistema

**Como** aluno, professor ou membro da secretaria, **quero** entrar no sistema com usuário e senha, **para** acessar as funcionalidades permitidas ao meu perfil.

**Critérios de aceitação:**

- [ ] O login exige usuário e senha.
- [ ] A senha é validada contra a credencial armazenada.
- [ ] Credenciais inválidas são rejeitadas com mensagem genérica.
- [ ] Cada perfil acessa apenas as funcionalidades correspondentes.

## UC02: Consultar disciplinas ofertadas

**Como** aluno, **quero** ver as disciplinas ofertadas no semestre com o período de matrícula aberto, **para** escolher quais disciplinas cursar.

**Critérios de aceitação:**

- [x] São exibidas apenas disciplinas do semestre com período de matrícula aberto.
- [x] Para cada disciplina, são exibidos nome, créditos, vagas restantes e se é obrigatória ou optativa.
- [x] Disciplinas com 60 alunos inscritos aparecem como encerradas.

## UC03: Matricular-se em disciplinas

**Como** aluno, **quero** me matricular em até 4 disciplinas obrigatórias e 2 optativas, **para** completar minha inscrição no semestre.

**Critérios de aceitação:**

- [x] A matrícula só é permitida durante o período de matrículas aberto.
- [x] São aceitas no máximo 4 matrículas como obrigatórias (1ª opção) e 2 como optativas (alternativas).
- [x] Não é permitido matricular-se em disciplina com 60 alunos inscritos ou com inscrições encerradas.
- [x] Não é permitido matricular-se duas vezes na mesma disciplina.
- [ ] Ao concluir a inscrição no semestre, o sistema dispara a notificação ao sistema de cobranças (UC10).

## UC04: Cancelar matrícula

**Como** aluno, **quero** cancelar uma matrícula feita anteriormente, **para** liberar a vaga e ajustar minha inscrição.

**Critérios de aceitação:**

- [x] O cancelamento só é permitido durante o período de matrículas aberto.
- [x] Ao cancelar, a vaga na disciplina é liberada para outros alunos.
- [x] O aluno só pode cancelar as próprias matrículas.

## UC05: Consultar alunos matriculados

**Como** professor, **quero** ver a lista de alunos matriculados em cada uma das minhas disciplinas, **para** acompanhar minha turma.

**Critérios de aceitação:**

- [ ] São listadas apenas as disciplinas que o professor ministra.
- [ ] Para cada disciplina, são exibidos os alunos matriculados e a quantidade total.

## UC06: Gerenciar período de matrículas

**Como** membro da secretaria, **quero** abrir e encerrar os períodos de matrícula, **para** controlar quando os alunos podem se matricular ou cancelar matrículas.

**Critérios de aceitação:**

- [ ] É possível definir data de início e fim do período para o semestre.
- [ ] Não há matrículas nem cancelamentos fora do período aberto.
- [ ] Ao encerrar o período, o sistema executa o processamento de disciplinas (UC09).

## UC07: Gerenciar currículo do semestre

**Como** membro da secretaria, **quero** cadastrar cursos, disciplinas e o currículo de cada semestre, **para** definir quais disciplinas são oferecidas.

**Critérios de aceitação:**

- [ ] Cada curso possui nome e número de créditos.
- [ ] Cada curso é composto por diversas disciplinas.
- [ ] Cada semestre possui um currículo com as disciplinas ofertadas.

## UC08: Gerenciar usuários

**Como** membro da secretaria, **quero** cadastrar e manter alunos e professores, incluindo suas credenciais, **para** manter o cadastro de usuários do sistema atualizado.

**Critérios de aceitação:**

- [ ] É possível cadastrar, alterar e desativar alunos e professores.
- [ ] Cada usuário recebe credencial de acesso (usuário e senha).
- [ ] A senha é armazenada de forma protegida, nunca em texto puro.

## UC09: Efetivar ou cancelar disciplinas ao fim do período

**Como** membro da secretaria, **quero** que o sistema efetive ou cancele cada disciplina ao final do período de matrículas, **para** que só ocorram disciplinas com número mínimo de alunos.

**Critérios de aceitação:**

- [ ] Disciplinas com pelo menos 3 alunos matriculados são efetivadas para o semestre seguinte.
- [ ] Disciplinas com menos de 3 alunos são canceladas.
- [ ] Os alunos das disciplinas canceladas são informados.

## UC10: Notificar sistema de cobranças

**Como** sistema de cobranças, **quero** receber a notificação de que um aluno se inscreveu em um semestre, **para** cobrar o aluno pelas disciplinas daquele semestre.

**Critérios de aceitação:**

- [ ] A notificação é enviada após a conclusão da inscrição do aluno no semestre.
- [ ] A notificação contém identificador do aluno, semestre e disciplinas matriculadas.
- [ ] Falhas de envio são registradas para nova tentativa.
