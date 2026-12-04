package com.simulator.attempt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.simulator.TestcontainersConfiguration;
import com.simulator.attempt.repository.ExamAttemptRepository;
import com.simulator.role.entity.RoleName;
import com.simulator.role.repository.RoleRepository;
import com.simulator.user.entity.User;
import com.simulator.user.repository.UserRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Flujo del examen contra MySQL real con el banco provisional (V3): selección, límites de tiempo del servidor,
 * respuestas, reproducción única de Listening y cierre del intento.
 * La autenticación por cookie ya la cubre AuthFlowIT; aquí el JWT se simula con jwt().
 */
@SpringBootTest
@ActiveProfiles("it")
@Import({TestcontainersConfiguration.class, AttemptFlowIT.ClockConfig.class})
class AttemptFlowIT {

    /** Reloj que las pruebas pueden adelantar. */
    static class MutableClock extends Clock {
        private Instant now = Instant.now();

        void set(Instant instant) { now = instant; }
        void advance(Duration duration) { now = now.plus(duration); }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }

    @TestConfiguration
    static class ClockConfig {
        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock();
        }
    }

    @Autowired private WebApplicationContext context;
    @Autowired private MutableClock clock;
    @Autowired private UserRepository users;
    @Autowired private RoleRepository roles;
    @Autowired private ExamAttemptRepository attempts;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        clock.set(Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    // ---------------------------------------------------------------- helpers

    private Long newStudent() {
        User user = new User("Estudiante IT", "it-" + UUID.randomUUID() + "@evaly.test", "{noop}x",
                roles.findByName(RoleName.STUDENT).orElseThrow());
        return users.save(user).getId();
    }

    private static RequestPostProcessor as(Long userId) {
        return jwt().jwt(j -> j.subject(String.valueOf(userId))).authorities(new SimpleGrantedAuthority("ROLE_STUDENT"));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body).with(csrf());
    }

    private Long start(Long userId, String level) throws Exception {
        String body = mvc.perform(json(post("/api/attempts"), "{\"levelCode\":\"" + level + "\"}").with(as(userId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private String currentSection(Long userId, Long attemptId) throws Exception {
        return mvc.perform(get("/api/attempts/{id}/current-section", attemptId).with(as(userId)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private void finish(Long userId, Long attemptId, String section) throws Exception {
        mvc.perform(post("/api/attempts/{id}/sections/{s}/finish", attemptId, section).with(csrf()).with(as(userId)))
                .andExpect(status().isOk());
    }

    // ---------------------------------------------------------------- pruebas

    @Test
    void listsLevelsWithTheirSectionTimes() throws Exception {
        mvc.perform(get("/api/exams/levels").with(as(newStudent())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].code").value("LEVEL_1"))
                .andExpect(jsonPath("$[0].totalSeconds").value(7800))   // 2 h 10 min
                .andExpect(jsonPath("$[1].totalSeconds").value(5100));  // 1 h 25 min
    }

    @Test
    void startsOneAttemptAtATimeAndResumesIt() throws Exception {
        Long student = newStudent();
        Long attemptId = start(student, "LEVEL_2");

        mvc.perform(json(post("/api/attempts"), "{\"levelCode\":\"LEVEL_1\"}").with(as(student)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ATTEMPT_IN_PROGRESS"));
        mvc.perform(get("/api/attempts/current").with(as(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(attemptId))
                .andExpect(jsonPath("$.currentSection").value("LISTENING"));
    }

    @Test
    void listeningSectionKeepsGroupsAndHidesCorrectAnswers() throws Exception {
        Long student = newStudent();
        Long attemptId = start(student, "LEVEL_2");
        String body = currentSection(student, attemptId);

        assertThat((String) JsonPath.read(body, "$.section.section")).isEqualTo("LISTENING");
        assertThat((String) JsonPath.read(body, "$.section.deadlineAt"))
                .isEqualTo(clock.instant().plusSeconds(1500).toString());
        List<String> kinds = JsonPath.read(body, "$.section.groups[*].kind");
        assertThat(kinds).hasSize(6).containsOnly("AUDIO");                       // 3 A + 2 B + 1 C
        List<Integer> positions = JsonPath.read(body, "$.section.groups[*].questions[*].position");
        assertThat(positions).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9);
        assertThat(body).doesNotContain("correct").doesNotContain("explanation");

        // Recargar devuelve las mismas preguntas, el mismo orden de opciones y el mismo límite.
        clock.advance(Duration.ofSeconds(30));
        String reloaded = currentSection(student, attemptId);
        assertThat((Object) JsonPath.read(reloaded, "$.section.groups")).isEqualTo(JsonPath.read(body, "$.section.groups"));
        assertThat((String) JsonPath.read(reloaded, "$.section.deadlineAt"))
                .isEqualTo((String) JsonPath.read(body, "$.section.deadlineAt"));
    }

    @Test
    void answersAreAcceptedOnlyWhileTheSectionIsOpen() throws Exception {
        Long student = newStudent();
        Long attemptId = start(student, "LEVEL_2");
        String body = currentSection(student, attemptId);
        Integer questionId = JsonPath.read(body, "$.section.groups[0].questions[0].id");
        List<Integer> optionIds = JsonPath.read(body, "$.section.groups[0].questions[0].options[*].id");
        Integer foreignOption = JsonPath.read(body, "$.section.groups[1].questions[0].options[0].id");
        String answerUrl = "/api/attempts/" + attemptId + "/answers/" + questionId;

        mvc.perform(json(put(answerUrl), "{\"optionId\":" + optionIds.get(0) + "}").with(as(student)))
                .andExpect(status().isNoContent());
        // Se puede cambiar la respuesta dentro de la sección (A8).
        mvc.perform(json(put(answerUrl), "{\"optionId\":" + optionIds.get(1) + "}").with(as(student)))
                .andExpect(status().isNoContent());
        mvc.perform(json(put(answerUrl), "{\"optionId\":" + foreignOption + "}").with(as(student)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_OPTION"));
        assertThat((Integer) JsonPath.read(currentSection(student, attemptId), "$.section.groups[0].questions[0].selectedOptionId"))
                .isEqualTo(optionIds.get(1));

        // Dentro de la tolerancia de 5 s todavía se acepta.
        clock.advance(Duration.ofSeconds(1500 + 4));
        mvc.perform(json(put(answerUrl), "{\"optionId\":" + optionIds.get(0) + "}").with(as(student)))
                .andExpect(status().isNoContent());
        // Pasada la tolerancia, la sección vence y pasa a Grammar.
        clock.advance(Duration.ofSeconds(2));
        mvc.perform(json(put(answerUrl), "{\"optionId\":" + optionIds.get(1) + "}").with(as(student)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SECTION_CLOSED"));
        assertThat((String) JsonPath.read(currentSection(student, attemptId), "$.section.section")).isEqualTo("GRAMMAR");
    }

    @Test
    void listeningAudioIsServedOnlyOnce() throws Exception {
        Long student = newStudent();
        Long attemptId = start(student, "LEVEL_2");
        Integer audioId = JsonPath.read(currentSection(student, attemptId), "$.section.groups[0].audio.id");
        String url = "/api/attempts/" + attemptId + "/listening-audios/" + audioId;

        byte[] audio = mvc.perform(get(url).with(as(student)))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header().string("Content-Type", "audio/wav"))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(new String(audio, 0, 4)).isEqualTo("RIFF");
        mvc.perform(get(url).with(as(student)))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.code").value("AUDIO_ALREADY_PLAYED"));
        assertThat((Boolean) JsonPath.read(currentSection(student, attemptId), "$.section.groups[0].audio.played")).isTrue();
    }

    @Test
    void walksThroughAllSectionsUntilEvaluating() throws Exception {
        Long student = newStudent();
        Long attemptId = start(student, "LEVEL_2");
        currentSection(student, attemptId);
        finish(student, attemptId, "LISTENING");

        // La siguiente sección no arranca sola: empieza al entrar.
        String grammar = currentSection(student, attemptId);
        assertThat((String) JsonPath.read(grammar, "$.section.section")).isEqualTo("GRAMMAR");
        List<String> kinds = JsonPath.read(grammar, "$.section.groups[*].kind");
        assertThat(kinds).hasSize(10).containsOnly("SINGLE");                     // 6 SC + 4 EI

        // Terminar otra vez una sección cerrada es idempotente; una futura no se puede terminar.
        finish(student, attemptId, "LISTENING");
        mvc.perform(post("/api/attempts/{id}/sections/SPEAKING/finish", attemptId).with(csrf()).with(as(student)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SECTION_NOT_CURRENT"));

        finish(student, attemptId, "GRAMMAR");
        String reading = currentSection(student, attemptId);
        assertThat((String) JsonPath.read(reading, "$.section.groups[0].kind")).isEqualTo("PASSAGE");
        assertThat((String) JsonPath.read(reading, "$.section.groups[0].passage.title")).isNotBlank();
        finish(student, attemptId, "READING");

        String speaking = currentSection(student, attemptId);
        List<Integer> taskNumbers = JsonPath.read(speaking, "$.section.speakingTasks[*].taskNumber");
        assertThat(taskNumbers).containsExactly(1, 2, 3, 4);
        assertThat((String) JsonPath.read(speaking, "$.section.speakingTasks[0].type")).isEqualTo("READ_ALOUD");
        assertThat((Integer) JsonPath.read(speaking, "$.section.speakingTasks[0].responseSeconds")).isEqualTo(30);
        finish(student, attemptId, "SPEAKING");

        String done = currentSection(student, attemptId);
        assertThat((String) JsonPath.read(done, "$.attemptStatus")).isEqualTo("EVALUATING");
        assertThat((Object) JsonPath.read(done, "$.section")).isNull();
        mvc.perform(get("/api/attempts/current").with(as(student))).andExpect(status().isNoContent());
    }

    @Test
    void secondAttemptReusesUnitsBecauseTheProvisionalBankHasOneAttemptPerLevel() throws Exception {
        Long student = newStudent();
        Long first = start(student, "LEVEL_2");
        currentSection(student, first);
        for (String section : List.of("LISTENING", "GRAMMAR", "READING", "SPEAKING")) {
            currentSection(student, first);
            finish(student, first, section);
        }
        Long second = start(student, "LEVEL_2");
        assertThat(attempts.findById(first).orElseThrow().getReusedUnits()).isZero();
        // 3 + 2 + 1 audios, 6 + 4 preguntas, 1 pasaje, 4 tareas = 21 unidades (§4.2, recorte aprobado).
        assertThat(attempts.findById(second).orElseThrow().getReusedUnits()).isEqualTo(21);
    }

    @Test
    void studentsCannotSeeOtherStudentsAttemptsAndAdminsCannotTakeExams() throws Exception {
        Long owner = newStudent();
        Long attemptId = start(owner, "LEVEL_1");
        mvc.perform(get("/api/attempts/{id}/current-section", attemptId).with(as(newStudent())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ATTEMPT_NOT_FOUND"));
        mvc.perform(get("/api/attempts/current")
                        .with(jwt().jwt(j -> j.subject(String.valueOf(owner))).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void level1SelectsTheConfiguredStructure() throws Exception {
        Long student = newStudent();
        Long attemptId = start(student, "LEVEL_1");
        List<Integer> positions = JsonPath.read(currentSection(student, attemptId), "$.section.groups[*].questions[*].position");
        assertThat(positions).hasSize(15);                                        // 4 A + 3 B + 2 C × 4
    }
}
