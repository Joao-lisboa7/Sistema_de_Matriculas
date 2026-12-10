package com.sistemadematriculas.backend;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.config.SecurityConfig;
import com.sistemadematriculas.backend.aluno.dto.DisciplinaOfertadaResponse;
import com.sistemadematriculas.backend.aluno.service.DisciplinaOfertadaService;
import com.sistemadematriculas.backend.matricula.dto.MatriculaResponse;
import com.sistemadematriculas.backend.matricula.dto.MatriculaRequest;
import com.sistemadematriculas.backend.matricula.enums.SituacaoMatricula;
import com.sistemadematriculas.backend.matricula.enums.TipoMatricula;
import com.sistemadematriculas.backend.matricula.service.MatriculaService;
import com.sistemadematriculas.backend.professor.dto.DisciplinaProfessorResponse;
import com.sistemadematriculas.backend.professor.service.ProfessorDisciplinaService;
import com.sistemadematriculas.backend.notificacao.dto.NotificacaoAlunoResponse;
import com.sistemadematriculas.backend.notificacao.service.NotificacaoAlunoService;
import com.sistemadematriculas.backend.semestre.dto.AtribuicaoDocenteResponse;
import com.sistemadematriculas.backend.semestre.dto.SubstituirAtribuicoesDocentesRequest;
import com.sistemadematriculas.backend.semestre.service.AtribuicaoDocenteService;
import com.sistemadematriculas.backend.curso.service.CursoService;
import com.sistemadematriculas.backend.disciplina.service.DisciplinaService;
import com.sistemadematriculas.backend.periodo.dto.CriarPeriodoMatriculaRequest;
import com.sistemadematriculas.backend.periodo.dto.PeriodoMatriculaResponse;
import com.sistemadematriculas.backend.periodo.service.PeriodoMatriculaService;
import com.sistemadematriculas.backend.semestre.service.SemestreService;
import com.sistemadematriculas.backend.usuario.dto.CriarUsuarioRequest;
import com.sistemadematriculas.backend.usuario.dto.UsuarioResponse;
import com.sistemadematriculas.backend.usuario.service.UsuarioService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest
@Import(SecurityConfig.class)
class AuthApiTests {

    private static final String CSRF_TOKEN = "test-csrf-token";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private CursoService cursoService;

    @MockitoBean
    private DisciplinaService disciplinaService;

    @MockitoBean
    private SemestreService semestreService;

    @MockitoBean
    private PeriodoMatriculaService periodoMatriculaService;

    @MockitoBean
    private DisciplinaOfertadaService disciplinaOfertadaService;

    @MockitoBean
    private MatriculaService matriculaService;

    @MockitoBean
    private AtribuicaoDocenteService atribuicaoDocenteService;

    @MockitoBean
    private ProfessorDisciplinaService professorDisciplinaService;

    @MockitoBean
    private NotificacaoAlunoService notificacaoAlunoService;

    private Usuario secretaria;

    @BeforeEach
    void setUp() {
        secretaria = new Usuario("id-1", "secretaria", "Secretaria", "sec@example.test", Papel.SECRETARIA, "hash");
    }

    @Test
    void loginComCredenciaisValidasRetornaUsuarioESessao() throws Exception {
        when(authenticationManager.authenticate(any()))
                .thenReturn(UsernamePasswordAuthenticationToken.authenticated(
                        "secretaria", null, AuthorityUtils.createAuthorityList("ROLE_SECRETARIA")));
        when(usuarioService.buscarPorLogin("secretaria")).thenReturn(secretaria);

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .cookie(csrfCookie())
                        .header("X-XSRF-TOKEN", CSRF_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"secretaria","senha":"correta"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("id-1"))
                .andExpect(jsonPath("$.nome").value("Secretaria"))
                .andExpect(jsonPath("$.papel").value("SECRETARIA"))
                .andExpect(jsonPath("$.senhaHash").doesNotExist())
                .andReturn();

        mockMvc.perform(get("/api/auth/me")
                        .session((MockHttpSession) loginResult.getRequest().getSession(false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("secretaria"));
    }

    @Test
    void credenciaisInvalidasRetornam401Generico() throws Exception {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("invalid"));

        mockMvc.perform(post("/api/auth/login")
                        .cookie(csrfCookie())
                        .header("X-XSRF-TOKEN", CSRF_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"ausente","senha":"incorreta"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("Usuário ou senha inválidos."));
    }

    @Test
    void meSemSessaoRetorna401EEmiteCookieCsrf() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }

    @Test
    void meAutenticadoRetornaDadosDoUsuario() throws Exception {
        when(usuarioService.buscarPorLogin("secretaria")).thenReturn(secretaria);

        mockMvc.perform(get("/api/auth/me").with(user("secretaria").roles("SECRETARIA")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("secretaria"))
                .andExpect(jsonPath("$.nome").value("Secretaria"))
                .andExpect(jsonPath("$.papel").value("SECRETARIA"));
    }

    @Test
    void cadastroExigeSecretaria() throws Exception {
        String body = """
                {"login":"aluno1","nome":"Aluno","email":"aluno@example.test","papel":"ALUNO","senha":"senha"}
                """;

        mockMvc.perform(post("/api/usuarios")
                        .cookie(csrfCookie())
                        .header("X-XSRF-TOKEN", CSRF_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").exists());

        mockMvc.perform(post("/api/usuarios")
                        .with(user("professor").roles("PROFESSOR"))
                        .cookie(csrfCookie())
                        .header("X-XSRF-TOKEN", CSRF_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensagem").value("Acesso não permitido."));
    }

    @Test
    void secretariaPodeCadastrarUsuarioSemExporSenha() throws Exception {
        when(usuarioService.criar(any(CriarUsuarioRequest.class)))
                .thenReturn(new UsuarioResponse("id-2", "aluno1", "Aluno", "aluno@example.test", Papel.ALUNO));

        mockMvc.perform(post("/api/usuarios")
                        .with(user("secretaria").roles("SECRETARIA"))
                        .cookie(csrfCookie())
                        .header("X-XSRF-TOKEN", CSRF_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"aluno1","nome":"Aluno","email":"aluno@example.test","papel":"ALUNO","senha":"segredo"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("id-2"))
                .andExpect(jsonPath("$.papel").value("ALUNO"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void loginDuplicadoRetorna409() throws Exception {
        when(usuarioService.criar(any(CriarUsuarioRequest.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT, "Já existe um usuário com esse login."));

        mockMvc.perform(post("/api/usuarios")
                        .with(user("secretaria").roles("SECRETARIA"))
                        .cookie(csrfCookie())
                        .header("X-XSRF-TOKEN", CSRF_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"aluno1","nome":"Aluno","email":"aluno@example.test","papel":"ALUNO","senha":"segredo"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("Já existe um usuário com esse login."));
    }

    @Test
    void gestaoAcademicaExigeSecretariaEProtegeEscritaComCsrf() throws Exception {
        mockMvc.perform(get("/api/cursos"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/cursos").with(user("professor").roles("PROFESSOR")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/cursos")
                        .with(user("secretaria").roles("SECRETARIA"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Computação\",\"numeroCreditos\":120}"))
                .andExpect(status().isForbidden());

        when(cursoService.criar(any())).thenReturn(
                new com.sistemadematriculas.backend.curso.dto.CursoResponse("curso-1", "Computação", 120));
        mockMvc.perform(post("/api/cursos")
                        .with(user("secretaria").roles("SECRETARIA"))
                        .cookie(csrfCookie())
                        .header("X-XSRF-TOKEN", CSRF_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Computação\",\"numeroCreditos\":120}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("curso-1"));
    }

    @Test
    void periodoMatriculaExigeSecretariaEProtegeAberturaComCsrf() throws Exception {
        mockMvc.perform(get("/api/periodos-matricula"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/periodos-matricula").with(user("professor").roles("PROFESSOR")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/periodos-matricula/periodo-1/abrir")
                        .with(user("secretaria").roles("SECRETARIA")))
                .andExpect(status().isForbidden());

        when(periodoMatriculaService.abrir("periodo-1")).thenReturn(new PeriodoMatriculaResponse(
                "periodo-1",
                "semestre-1",
                java.time.LocalDate.parse("2026-03-01"),
                java.time.LocalDate.parse("2026-03-10"),
                true));
        mockMvc.perform(post("/api/periodos-matricula/periodo-1/abrir")
                        .with(user("secretaria").roles("SECRETARIA"))
                        .cookie(csrfCookie())
                        .header("X-XSRF-TOKEN", CSRF_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aberto").value(true));
    }

    @Test
    void secretariaCadastraPeriodoComDatasIsoEIniciaFechado() throws Exception {
        when(periodoMatriculaService.criar(any(CriarPeriodoMatriculaRequest.class)))
                .thenReturn(new PeriodoMatriculaResponse(
                        "periodo-1",
                        "semestre-1",
                        java.time.LocalDate.parse("2026-03-01"),
                        java.time.LocalDate.parse("2026-03-10"),
                        false));

        mockMvc.perform(post("/api/periodos-matricula")
                        .with(user("secretaria").roles("SECRETARIA"))
                        .cookie(csrfCookie())
                        .header("X-XSRF-TOKEN", CSRF_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"semestreId":"semestre-1","dataInicio":"2026-03-01","dataFim":"2026-03-10"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dataInicio").value("2026-03-01"))
                .andExpect(jsonPath("$.dataFim").value("2026-03-10"))
                .andExpect(jsonPath("$.aberto").value(false));
    }

    @Test
    void ofertaDeDisciplinasExigeAlunoEUsaAlunoAutenticado() throws Exception {
        mockMvc.perform(get("/api/aluno/disciplinas-ofertadas"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/aluno/disciplinas-ofertadas")
                        .with(user("professor").roles("PROFESSOR")))
                .andExpect(status().isForbidden());

        when(disciplinaOfertadaService.listar("aluno"))
                .thenReturn(java.util.List.of(new DisciplinaOfertadaResponse(
                        "semestre-1", 2026, 1, "disc-1", "CS101", "Fundamentos", 4,
                        59, DisciplinaOfertadaResponse.TipoOferta.OBRIGATORIA, false)));
        mockMvc.perform(get("/api/aluno/disciplinas-ofertadas")
                        .with(user("aluno").roles("ALUNO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].semestreId").value("semestre-1"))
                .andExpect(jsonPath("$[0].tipo").value("OBRIGATORIA"));
        org.mockito.Mockito.verify(disciplinaOfertadaService).listar("aluno");
    }

    @Test
    void matriculasExigemAlunoEUsamIdentidadeDaSessao() throws Exception {
        mockMvc.perform(get("/api/aluno/semestres/sem-1/matriculas"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/aluno/semestres/sem-1/matriculas")
                        .with(user("professor").roles("PROFESSOR")))
                .andExpect(status().isForbidden());

        when(matriculaService.listar("aluno", "sem-1")).thenReturn(java.util.List.of(
                new MatriculaResponse("mat-1", "disc-1", "Fundamentos", TipoMatricula.OBRIGATORIA, SituacaoMatricula.ATIVA)));
        mockMvc.perform(get("/api/aluno/semestres/sem-1/matriculas")
                        .with(user("aluno").roles("ALUNO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].disciplinaId").value("disc-1"))
                .andExpect(jsonPath("$[0].situacao").value("ATIVA"));
        org.mockito.Mockito.verify(matriculaService).listar("aluno", "sem-1");

        when(matriculaService.matricular(
                        org.mockito.ArgumentMatchers.eq("aluno"),
                        org.mockito.ArgumentMatchers.eq("sem-1"),
                        any(MatriculaRequest.class)))
                .thenReturn(java.util.List.of(new MatriculaResponse(
                        "mat-1", "disc-1", "Fundamentos", TipoMatricula.OBRIGATORIA, SituacaoMatricula.ATIVA)));
        mockMvc.perform(post("/api/aluno/semestres/sem-1/matriculas")
                        .with(user("aluno").roles("ALUNO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"disciplinaIds\":[\"disc-1\"]}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/aluno/semestres/sem-1/matriculas")
                        .with(user("aluno").roles("ALUNO"))
                        .cookie(csrfCookie())
                        .header("X-XSRF-TOKEN", CSRF_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"disciplinaIds\":[\"disc-1\"]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].situacao").value("ATIVA"));

        when(matriculaService.cancelar("aluno", "mat-1")).thenReturn(new MatriculaResponse(
                "mat-1", "disc-1", "Fundamentos", TipoMatricula.OBRIGATORIA, SituacaoMatricula.CANCELADA));
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/aluno/matriculas/mat-1")
                        .with(user("aluno").roles("ALUNO"))
                        .cookie(csrfCookie())
                        .header("X-XSRF-TOKEN", CSRF_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("CANCELADA"));
    }

    @Test
    void secretariaGerenciaAtribuicoesComCsrfEProfessorConsultaSomenteSuaSessao() throws Exception {
        mockMvc.perform(get("/api/semestres/sem-1/atribuicoes-docentes"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/semestres/sem-1/atribuicoes-docentes")
                        .with(user("professor").roles("PROFESSOR")))
                .andExpect(status().isForbidden());

        when(atribuicaoDocenteService.listar("sem-1"))
                .thenReturn(java.util.List.of(new AtribuicaoDocenteResponse("disc-1", "prof-1", "Professor")));
        mockMvc.perform(get("/api/semestres/sem-1/atribuicoes-docentes")
                        .with(user("secretaria").roles("SECRETARIA")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].professorNome").value("Professor"));

        when(atribuicaoDocenteService.substituir(
                        org.mockito.ArgumentMatchers.eq("sem-1"),
                        any(SubstituirAtribuicoesDocentesRequest.class)))
                .thenReturn(java.util.List.of(new AtribuicaoDocenteResponse("disc-1", "prof-1", "Professor")));
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/semestres/sem-1/atribuicoes-docentes")
                        .with(user("secretaria").roles("SECRETARIA"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"atribuicoes\":[]}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/semestres/sem-1/atribuicoes-docentes")
                        .with(user("secretaria").roles("SECRETARIA"))
                        .cookie(csrfCookie())
                        .header("X-XSRF-TOKEN", CSRF_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"atribuicoes\":[{\"disciplinaId\":\"disc-1\",\"professorId\":\"prof-1\"}]}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/professor/disciplinas"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/professor/disciplinas")
                        .with(user("aluno").roles("ALUNO")))
                .andExpect(status().isForbidden());
        when(professorDisciplinaService.listar("professor")).thenReturn(java.util.List.of(
                new DisciplinaProfessorResponse("sem-1", 2026, 1, "disc-1", "CS1", "Fundamentos", java.util.List.of(), 0)));
        mockMvc.perform(get("/api/professor/disciplinas")
                        .with(user("professor").roles("PROFESSOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].totalAlunos").value(0));
        org.mockito.Mockito.verify(professorDisciplinaService).listar("professor");
    }

    @Test
    void notificacoesExigemAlunoEMarcacaoComoLidaUsaSessaoECSRF() throws Exception {
        mockMvc.perform(get("/api/aluno/notificacoes"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/aluno/notificacoes")
                        .with(user("professor").roles("PROFESSOR")))
                .andExpect(status().isForbidden());

        when(notificacaoAlunoService.listar("aluno")).thenReturn(java.util.List.of(new NotificacaoAlunoResponse(
                "n-1", "Disciplina cancelada", "Mensagem", java.time.Instant.parse("2026-12-01T10:00:00Z"),
                false, "sem-1", "disc-1")));
        mockMvc.perform(get("/api/aluno/notificacoes")
                        .with(user("aluno").roles("ALUNO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].semestreId").value("sem-1"));

        when(notificacaoAlunoService.marcarLida("aluno", "n-1")).thenReturn(new NotificacaoAlunoResponse(
                "n-1", "Disciplina cancelada", "Mensagem", java.time.Instant.parse("2026-12-01T10:00:00Z"),
                true, "sem-1", "disc-1"));
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/aluno/notificacoes/n-1/lida")
                        .with(user("aluno").roles("ALUNO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lida\":true}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/aluno/notificacoes/n-1/lida")
                        .with(user("aluno").roles("ALUNO"))
                        .cookie(csrfCookie())
                        .header("X-XSRF-TOKEN", CSRF_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lida\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lida").value(true));
        org.mockito.Mockito.verify(notificacaoAlunoService).listar("aluno");
        org.mockito.Mockito.verify(notificacaoAlunoService).marcarLida("aluno", "n-1");
    }

    private Cookie csrfCookie() {
        return new Cookie("XSRF-TOKEN", CSRF_TOKEN);
    }
}
