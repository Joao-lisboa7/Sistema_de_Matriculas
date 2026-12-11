# Especificação do Sistema de Matrículas

**Status:** Rascunho consolidado  
**Escopo:** Sistema de Matriculas, UC01 a UC10  
**Fontes:** `docs/user-stories.md`, `docs/api/contrato.md` e resumo do projeto em `README.md`

## Scope Baseline / Base do escopo

- **Metodo de levantamento:** consolidacao das 10 historias de usuario e dos fluxos detalhados no contrato da API, fases 1 e 2A a 2G.
- **Itens identificados:** 10 casos de uso (UC01-UC10).
- **Itens incluidos:** todos os 10 casos de uso, incluindo os fluxos detalhados no contrato para atribuicao de docentes e consulta de notificacoes.
- **Fora do escopo:** autocadastro de alunos, cobranca/pagamento em si e funcionalidades que nao estejam descritas nas fontes acima.

Esta especificacao descreve o comportamento esperado do produto. O contrato da API continua sendo a referencia para rotas, formatos de dados e codigos de resposta; as instrucoes em `agents/` descrevem como os agentes devem trabalhar e nao substituem estes requisitos.

## User Scenarios & Testing / Cenários de usuário e testes

### Historia 1 - Acessar o sistema (Prioridade: P1)

Como aluno, professor ou membro da Secretaria, quero entrar com minhas credenciais para acessar somente as funcoes do meu perfil.

**Motivo da prioridade:** o acesso controlado e pre-requisito para as demais funcoes.

**Teste independente:** executar login valido e invalido para cada perfil e verificar o acesso resultante.

**Cenarios de aceitacao:**

1. **Dado** um usuario ativo com credenciais validas, **quando** ele entrar, **entao** sua identidade e seu perfil ficam disponiveis para a sessao.
2. **Dadas** credenciais invalidas, **quando** o usuario tentar entrar, **entao** o acesso e negado com a mesma mensagem generica, sem revelar qual dado falhou.
3. **Dado** um usuario autenticado, **quando** tentar usar uma funcao de outro perfil, **entao** o acesso e negado.

### Historia 2 - Preparar cadastros academicos e usuarios (Prioridade: P1)

Como membro da Secretaria, quero manter usuarios, cursos, disciplinas, semestres e curriculos para preparar a oferta academica.

**Motivo da prioridade:** os dados academicos e os usuarios sao necessarios para abrir e realizar matriculas.

**Teste independente:** cadastrar e atualizar os dados de um curso e de suas disciplinas, compor o curriculo de um semestre e manter usuarios de diferentes perfis.

**Cenarios de aceitacao:**

1. **Dado** um usuario Secretaria autenticado, **quando** cadastrar ou atualizar usuarios, **entao** pode definir perfil e dados pertinentes sem expor credenciais.
2. **Dado** um curso, **quando** a Secretaria mantiver suas disciplinas, **entao** cada disciplina fica associada a um curso e possui identificacao unica.
3. **Dado** um semestre, **quando** a Secretaria definir seu curriculo, **entao** somente disciplinas existentes e sem repeticao podem compo-lo.
4. **Dado** um aluno sem curso associado, **quando** a Secretaria cadastrar ou atualizar seus dados, **entao** deve associa-lo a um curso antes de ele consultar ofertas.

### Historia 3 - Controlar o periodo de matriculas (Prioridade: P1)

Como membro da Secretaria, quero definir e controlar o periodo de matriculas para determinar quando alunos podem se matricular ou cancelar.

**Motivo da prioridade:** as operacoes do aluno dependem do periodo vigente.

**Teste independente:** criar um periodo para um semestre, validar datas e verificar que matriculas e cancelamentos sao aceitos somente durante o intervalo aberto.

**Cenarios de aceitacao:**

1. **Dado** um semestre sem periodo cadastrado, **quando** a Secretaria criar um periodo com datas validas, **entao** ele inicia fechado.
2. **Dado** um periodo aberto, **quando** a data atual estiver entre as datas inicial e final, inclusive, **entao** matriculas e cancelamentos podem ser realizados.
3. **Dado** um periodo fechado, **quando** um aluno tentar matricular-se ou cancelar, **entao** a operacao e recusada.
4. **Dado** um periodo encerrado, **quando** a Secretaria consultar o estado, **entao** o processamento final das disciplinas daquele semestre foi iniciado.

### Historia 4 - Consultar ofertas e realizar matricula (Prioridade: P1)

Como aluno, quero consultar as disciplinas disponiveis e ajustar minha matricula para organizar meus estudos no semestre.

**Motivo da prioridade:** matricular-se e o fluxo central do sistema.

**Teste independente:** preparar um curriculo e periodo aberto, consultar as ofertas e testar matricula, limite de vagas e cancelamento.

**Cenarios de aceitacao:**

1. **Dado** um aluno associado a um curso e um periodo ativo, **quando** consultar as ofertas, **entao** ve as disciplinas do curriculo, seu tipo (obrigatoria ou optativa), vagas restantes e estado das inscricoes.
2. **Dado** um lote de disciplinas elegiveis, **quando** o aluno solicitar matricula, **entao** todas as disciplinas sao validadas antes de qualquer alteracao e o lote e aceito por inteiro ou recusado por inteiro.
3. **Dado** um aluno em um semestre, **quando** solicitar disciplinas, **entao** nao pode ultrapassar 4 obrigatorias nem 2 optativas, repetir disciplina ativa, escolher disciplina fora do curriculo ou exceder a capacidade de 60 matriculas ativas por oferta.
4. **Dada** uma matricula ativa do aluno, **quando** ele a cancelar durante o periodo aberto, **entao** somente sua propria matricula e cancelada e a vaga volta a ficar disponivel.
5. **Dada** uma matricula cancelada, **quando** o aluno solicitar novamente a mesma disciplina e as regras ainda forem satisfeitas, **entao** a matricula pode ser reativada sem criar duplicidade.

### Historia 5 - Acompanhar turmas como professor (Prioridade: P2)

Como professor, quero consultar as disciplinas atribuidas a mim e seus alunos para acompanhar minhas turmas.

**Motivo da prioridade:** oferece acompanhamento academico apos a configuracao das ofertas e matriculas.

**Teste independente:** atribuir uma disciplina a um professor e comparar a lista consultada por ele com as matriculas ativas da oferta.

**Cenarios de aceitacao:**

1. **Dado** um semestre com curriculo definido, **quando** a Secretaria atribuir um professor ativo a uma disciplina do curriculo, **entao** a atribuicao fica associada a oferta daquele semestre.
2. **Dado** um professor autenticado, **quando** consultar suas turmas, **entao** ve somente as disciplinas atribuidas a ele e somente alunos com matricula ativa.

### Historia 6 - Processar ofertas ao fim do periodo (Prioridade: P1)

Como membro da Secretaria, quero que as ofertas sejam efetivadas ou canceladas ao encerrar o periodo para informar os alunos sobre a realizacao das disciplinas.

**Motivo da prioridade:** define quais ofertas acontecem e permite avisar os alunos afetados.

**Teste independente:** encerrar periodos com ofertas que tenham abaixo do minimo e no minimo o numero exigido de matriculas ativas.

**Cenarios de aceitacao:**

1. **Dada** uma oferta com pelo menos 3 matriculas ativas, **quando** o periodo for encerrado, **entao** a oferta e efetivada para aquele semestre.
2. **Dada** uma oferta com menos de 3 matriculas ativas, **quando** o periodo for encerrado, **entao** a oferta e cancelada, suas matriculas ativas sao canceladas e cada aluno afetado recebe uma notificacao.
3. **Dado** um processamento ja realizado, **quando** ele for repetido, **entao** nao duplica efeitos nem notificacoes.
4. **Dado** um aluno com notificacoes, **quando** consultar ou marcar uma notificacao como lida, **entao** pode acessar e alterar somente as proprias notificacoes.

### Historia 7 - Notificar o sistema de cobrancas (Prioridade: P1)

Como sistema de cobrancas, quero receber os dados da inscricao concluida para cobrar o aluno pelas disciplinas daquele semestre.

**Motivo da prioridade:** a integracao deve acompanhar a conclusao da inscricao sem perder eventos diante de falhas externas.

**Teste independente:** concluir uma matricula, simular sucesso e falha do sistema externo e verificar o registro e a nova tentativa do evento.

**Cenarios de aceitacao:**

1. **Dada** uma matricula de semestre concluida com sucesso, **quando** o sistema de cobrancas for notificado, **entao** recebe o identificador do aluno, o semestre e todas as disciplinas ativas daquele aluno no semestre.
2. **Dada** uma falha de comunicacao ou resposta malsucedida, **quando** o envio falhar, **entao** a tentativa fica registrada para nova tentativa sem perder os dados do evento.
3. **Dado** um evento reenviado, **quando** o sistema externo o receber novamente, **entao** o identificador do evento permite reconhecer a repeticao.

### Casos de borda

- Uma oferta sem periodo ativo nao aparece na consulta do aluno.
- Uma disciplina com 60 matriculas ativas nao aceita novas matriculas; cancelamentos liberam vaga.
- Um lote com qualquer disciplina invalida nao deixa matriculas parciais.
- Um aluno nao pode cancelar matricula de outro aluno.
- Disciplina cancelada por nao atingir o minimo nao altera o estado global da disciplina para outros semestres.
- Repetir o processamento final ou o envio de um evento nao deve duplicar notificacoes nem cobrancas.
- Login inexistente e senha incorreta devem produzir a mesma resposta observavel.

## Requirements / Requisitos

### Requisitos funcionais

- **REQ-001**: O sistema deve autenticar alunos, professores e membros da Secretaria por credenciais individuais e disponibilizar o perfil autenticado.
- **REQ-002**: O sistema deve negar credenciais invalidas com uma mensagem generica que nao permita distinguir usuario inexistente de senha incorreta.
- **REQ-003**: O sistema deve restringir cada funcao e conjunto de dados aos perfis autorizados, aplicando a restricao tambem nas operacoes do sistema, nao apenas na interface.
- **REQ-004**: A Secretaria deve poder cadastrar, consultar, alterar e desativar usuários, atribuir seus perfis e definir ou atualizar suas credenciais.
- **REQ-005**: O sistema deve manter identificadores de login unicos e exigir que cada aluno esteja associado a um curso antes de consultar ofertas ou matricular-se.
- **REQ-006**: A Secretaria deve poder criar, consultar, alterar e excluir cursos, mantendo nome e número positivo de créditos e respeitando a existência de disciplinas vinculadas.
- **REQ-007**: A Secretaria deve poder criar, consultar, alterar e excluir disciplinas, mantendo código único, nome, número positivo de créditos, curso associado e proteção contra exclusão de dados referenciados.
- **REQ-008**: A Secretaria deve poder criar semestres e definir o conjunto de disciplinas do curriculo de cada semestre, sem duplicatas ou referencias inexistentes.
- **REQ-009**: O sistema deve permitir no maximo um periodo de matriculas por semestre, com datas validas, inicialmente fechado e com operacoes de abertura e encerramento controladas pela Secretaria.
- **REQ-010**: O sistema deve aceitar matriculas e cancelamentos somente quando o periodo do semestre estiver aberto e a data atual estiver dentro do intervalo definido, incluindo os limites.
- **REQ-011**: O aluno deve consultar as ofertas do curriculo de semestres cujo periodo esteja ativo, identificando para cada oferta o tipo da disciplina, vagas restantes e se novas inscricoes estao encerradas.
- **REQ-012**: O sistema deve classificar como obrigatoria a disciplina associada ao curso do aluno e como optativa as demais disciplinas ofertadas no curriculo.
- **REQ-013**: O sistema deve limitar cada aluno a no maximo 4 disciplinas obrigatorias e 2 optativas por semestre, considerando matriculas ativas existentes e solicitadas.
- **REQ-014**: O sistema deve validar integralmente um lote de matricula antes de efetiva-lo e recusa-lo sem alteracoes parciais quando qualquer item for invalido.
- **REQ-015**: O sistema deve impedir matricula duplicada ativa, matricula fora do curriculo e matricula em oferta encerrada ou com 60 matriculas ativas.
- **REQ-016**: O aluno deve poder cancelar somente suas proprias matriculas durante o periodo aberto; o cancelamento deve liberar vaga, preservar o registro e permitir reativacao quando as regras forem atendidas.
- **REQ-017**: A Secretaria deve poder atribuir no maximo um professor ativo a cada disciplina de um curriculo semestral; o professor deve consultar somente suas atribuicoes e os alunos com matricula ativa.
- **REQ-018**: Ao encerrar o periodo, o sistema deve efetivar ofertas com pelo menos 3 matriculas ativas e cancelar ofertas com menos de 3; o estado deve pertencer a oferta do semestre, sem alterar a disciplina global.
- **REQ-019**: O sistema deve cancelar as matriculas das ofertas canceladas e disponibilizar notificacoes persistentes aos alunos afetados, permitindo que cada aluno consulte e marque como lidas somente as proprias notificacoes.
- **REQ-020**: Ao concluir uma inscricao, o sistema deve registrar um evento de cobranca contendo aluno, semestre e disciplinas ativas daquele aluno; falhas de envio devem manter o evento para nova tentativa e repeticoes devem ser reconheciveis.

### Requisitos de qualidade e seguranca

- **REQ-021**: O sistema nao deve armazenar nem expor senhas em texto puro; respostas e notificacoes operacionais nao devem revelar credenciais.
- **REQ-022**: A interface nao deve persistir senhas ou tokens de sessao em armazenamento acessivel a scripts do navegador.
- **REQ-023**: Falhas de autenticacao, autorizacao, validacao ou conflito devem ser comunicadas sem conceder acesso ou indicar sucesso quando a operacao nao ocorreu.

### Entidades principais

- **Usuario:** pessoa que acessa o sistema, com identidade, perfil, estado ativo e dados especificos do papel.
- **Curso:** agrupamento academico ao qual um aluno e associado e que define disciplinas relacionadas.
- **Disciplina:** unidade academica pertencente a um curso e disponivel em um ou mais curriculos.
- **Semestre:** periodo academico identificado por ano e periodo, com seu curriculo.
- **Oferta de disciplina:** disciplina incluida no curriculo de um semestre, com estado e capacidade aplicaveis a esse semestre.
- **Periodo de matriculas:** janela temporal que controla matriculas e cancelamentos de um semestre.
- **Matricula:** vinculo de um aluno a uma oferta, com situacao ativa ou cancelada.
- **Atribuicao docente:** vinculo entre professor e oferta de disciplina em um semestre.
- **Notificacao:** mensagem persistente destinada a um aluno, com estado de leitura.
- **Evento de cobranca:** registro da inscricao concluida destinado ao sistema externo de cobrancas.

## Success Criteria / Critérios de sucesso

### Measurable Outcomes / Resultados mensuráveis

- **SC-001**: Os dez casos de uso UC01-UC10 possuem pelo menos um cenario de aceitacao verificavel e todos os cenarios documentados passam.
- **SC-002**: Em todos os testes de autorizacao, um usuario sem o perfil exigido e impedido de executar a acao ou consultar os dados protegidos.
- **SC-003**: O sistema aceita no maximo 4 matriculas obrigatorias, 2 optativas e 60 matriculas ativas por oferta; tentativas acima dos limites nao alteram dados.
- **SC-004**: Todas as operacoes de matricula e cancelamento fora do intervalo aberto sao recusadas; operacoes nas datas inicial e final sao permitidas se as demais regras forem atendidas.
- **SC-005**: No processamento final, ofertas com 3 ou mais matriculas ativas sao efetivadas e ofertas com menos de 3 sao canceladas, sem duplicar efeitos em reprocessamento.
- **SC-006**: Cada inscricao concluida gera um evento de cobranca com os dados exigidos; falhas de envio ficam registradas para nova tentativa.
- **SC-007**: Em testes de lote, uma solicitacao invalida nao resulta em matriculas parciais.

## Premissas e decisoes registradas

- O cadastro de usuarios e feito pela Secretaria; nao ha autocadastro de alunos.
- Cada usuario possui um perfil entre SECRETARIA, PROFESSOR e ALUNO.
- O limite de matriculas e tratado como maximo: nao e necessario preencher todas as vagas permitidas para concluir a solicitacao.
- O processamento de fim de periodo define o estado da oferta naquele semestre; nao altera o estado global da disciplina.
- Detalhes de rotas, payloads, codigos de resposta e campos permanecem definidos em `docs/api/contrato.md`.
- Metas de desempenho, disponibilidade e retencao de dados nao foram definidas nas fontes e nao sao inventadas nesta especificacao.
