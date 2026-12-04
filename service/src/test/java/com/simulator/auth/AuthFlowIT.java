package com.simulator.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.simulator.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Flujo completo de autenticación contra MySQL real (Testcontainers):
 * CSRF, registro, login, cookie, /me, roles, origen y logout.
 */
@SpringBootTest
@ActiveProfiles("it")
@Import(TestcontainersConfiguration.class)
class AuthFlowIT {

    private static final String ORIGIN = "http://localhost:5173";

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    /** Token CSRF obtenido como lo hace el frontend: GET /api/auth/csrf. */
    private record Csrf(Cookie cookie, String header, String token) {
    }

    private Csrf csrf() throws Exception {
        MvcResult result = mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andReturn();
        String body = result.getResponse().getContentAsString();
        String setCookie = setCookie(result, "EVALY_XSRF").orElseThrow();
        assertThat(setCookie).contains("HttpOnly").contains("Path=/api/");
        // Spring Security escribe SameSite como atributo del Cookie (Tomcat lo serializa en el encabezado
        // real; MockHttpServletResponse no lo imprime), así que se verifica sobre el objeto.
        assertThat(result.getResponse().getCookie("EVALY_XSRF").getAttribute("SameSite")).isEqualTo("Lax");
        return new Csrf(new Cookie("EVALY_XSRF", cookieValue(setCookie)),
                JsonPath.read(body, "$.headerName"), JsonPath.read(body, "$.token"));
    }

    private MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder request, Csrf csrf) {
        return request.header("Origin", ORIGIN).cookie(csrf.cookie()).header(csrf.header(), csrf.token());
    }

    private static Optional<String> setCookie(MvcResult result, String name) {
        List<String> headers = result.getResponse().getHeaders("Set-Cookie");
        return headers.stream().filter(h -> h.startsWith(name + "=")).findFirst();
    }

    private static String cookieValue(String setCookie) {
        return setCookie.substring(setCookie.indexOf('=') + 1, setCookie.indexOf(';'));
    }

    private static String uniqueEmail() {
        return "student-" + UUID.randomUUID() + "@evaly.test";
    }

    private static String registerJson(String email) {
        return """
                {"fullName":"Ana Prueba","email":"%s","password":"password-123"}""".formatted(email);
    }

    private static String loginJson(String email, String password) {
        return """
                {"email":"%s","password":"%s"}""".formatted(email, password);
    }

    @Test
    void postWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/api/auth/register").header("Origin", ORIGIN)
                        .contentType(MediaType.APPLICATION_JSON).content(registerJson(uniqueEmail())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_INVALID"));
    }

    @Test
    void postFromForeignOriginIsRejected() throws Exception {
        Csrf csrf = csrf();
        mvc.perform(post("/api/auth/register").header("Origin", "https://attacker.example.com")
                        .cookie(csrf.cookie()).header(csrf.header(), csrf.token())
                        .contentType(MediaType.APPLICATION_JSON).content(registerJson(uniqueEmail())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ORIGIN_NOT_ALLOWED"));
    }

    @Test
    void registerSetsHttpOnlySessionCookieWithoutReturningToken() throws Exception {
        String email = uniqueEmail();
        MvcResult result = mvc.perform(withCsrf(post("/api/auth/register"), csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(registerJson(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andReturn();

        String sessionCookie = setCookie(result, "EVALY_AUTH").orElseThrow();
        assertThat(sessionCookie)
                .contains("HttpOnly").contains("Secure").contains("SameSite=Lax").contains("Path=/api/")
                .contains("Max-Age=28800").doesNotContain("Domain=");
        String body = result.getResponse().getContentAsString();
        assertThat(body).doesNotContain(cookieValue(sessionCookie)).doesNotContainIgnoringCase("token");
    }

    @Test
    void duplicateEmailReturnsConflict() throws Exception {
        String email = uniqueEmail();
        mvc.perform(withCsrf(post("/api/auth/register"), csrf())
                .contentType(MediaType.APPLICATION_JSON).content(registerJson(email))).andExpect(status().isCreated());

        mvc.perform(withCsrf(post("/api/auth/register"), csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(registerJson(email.toUpperCase())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_TAKEN"));
    }

    @Test
    void invalidRegistrationReturnsFieldErrors() throws Exception {
        mvc.perform(withCsrf(post("/api/auth/register"), csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"\",\"email\":\"no-es-correo\",\"password\":\"corta\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void loginThenMeThenLogout() throws Exception {
        String email = uniqueEmail();
        mvc.perform(withCsrf(post("/api/auth/register"), csrf())
                .contentType(MediaType.APPLICATION_JSON).content(registerJson(email))).andExpect(status().isCreated());

        mvc.perform(withCsrf(post("/api/auth/login"), csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(loginJson(email, "incorrecta-123")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));

        MvcResult login = mvc.perform(withCsrf(post("/api/auth/login"), csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(loginJson(email, "password-123")))
                .andExpect(status().isOk())
                .andReturn();
        Cookie session = new Cookie("EVALY_AUTH", cookieValue(setCookie(login, "EVALY_AUTH").orElseThrow()));
        // Al iniciar sesión se descarta el token CSRF anterior.
        assertThat(setCookie(login, "EVALY_XSRF").orElseThrow()).contains("Max-Age=0");

        mvc.perform(get("/api/auth/me").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));

        MvcResult logout = mvc.perform(withCsrf(post("/api/auth/logout"), csrf()).cookie(session))
                .andExpect(status().isNoContent())
                .andReturn();
        assertThat(setCookie(logout, "EVALY_AUTH").orElseThrow())
                .contains("Max-Age=0").contains("HttpOnly").contains("Path=/api/");
    }

    @Test
    void meWithoutOrWithInvalidCookieIsUnauthorized() throws Exception {
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        mvc.perform(get("/api/auth/me").cookie(new Cookie("EVALY_AUTH", "no-es-un-jwt")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void staleCookieDoesNotBlockLogin() throws Exception {
        mvc.perform(withCsrf(post("/api/auth/login"), csrf()).cookie(new Cookie("EVALY_AUTH", "jwt-vencido"))
                        .contentType(MediaType.APPLICATION_JSON).content(loginJson("admin@evaly.test", "it-admin-password-123")))
                .andExpect(status().isOk());
    }

    @Test
    void adminRoutesRequireAdminRole() throws Exception {
        String email = uniqueEmail();
        MvcResult student = mvc.perform(withCsrf(post("/api/auth/register"), csrf())
                .contentType(MediaType.APPLICATION_JSON).content(registerJson(email))).andReturn();
        Cookie studentSession = new Cookie("EVALY_AUTH", cookieValue(setCookie(student, "EVALY_AUTH").orElseThrow()));

        mvc.perform(get("/api/admin/users").cookie(studentSession))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
    }

    @Test
    void initialAdminIsCreatedFromEnvironment() throws Exception {
        MvcResult login = mvc.perform(withCsrf(post("/api/auth/login"), csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(loginJson("admin@evaly.test", "it-admin-password-123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();
        assertThat(setCookie(login, "EVALY_AUTH")).isPresent();
    }
}
