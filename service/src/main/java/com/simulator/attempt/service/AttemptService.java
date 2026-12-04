package com.simulator.attempt.service;

import com.simulator.attempt.dto.AttemptSummary;
import com.simulator.attempt.dto.CurrentSectionResponse;
import com.simulator.attempt.dto.CurrentSectionResponse.AudioInfo;
import com.simulator.attempt.dto.CurrentSectionResponse.GroupKind;
import com.simulator.attempt.dto.CurrentSectionResponse.OptionView;
import com.simulator.attempt.dto.CurrentSectionResponse.PassageInfo;
import com.simulator.attempt.dto.CurrentSectionResponse.QuestionGroup;
import com.simulator.attempt.dto.CurrentSectionResponse.QuestionView;
import com.simulator.attempt.dto.CurrentSectionResponse.SectionState;
import com.simulator.attempt.dto.CurrentSectionResponse.SpeakingTaskView;
import com.simulator.attempt.entity.AttemptListeningPlay;
import com.simulator.attempt.entity.AttemptQuestion;
import com.simulator.attempt.entity.AttemptSection;
import com.simulator.attempt.entity.AttemptStatus;
import com.simulator.attempt.entity.ExamAttempt;
import com.simulator.attempt.entity.SectionStatus;
import com.simulator.attempt.entity.SpeakingResponse;
import com.simulator.attempt.repository.AttemptListeningPlayRepository;
import com.simulator.attempt.repository.AttemptQuestionRepository;
import com.simulator.attempt.repository.ExamAttemptRepository;
import com.simulator.attempt.repository.SpeakingResponseRepository;
import com.simulator.common.exception.ApiException;
import com.simulator.config.ExamProperties;
import com.simulator.config.SpeakingProperties;
import com.simulator.exam.entity.ExamLevel;
import com.simulator.exam.entity.LevelPartConfig;
import com.simulator.exam.entity.LevelSectionConfig;
import com.simulator.exam.entity.Part;
import com.simulator.exam.entity.Section;
import com.simulator.exam.repository.ExamLevelRepository;
import com.simulator.exam.repository.LevelPartConfigRepository;
import com.simulator.exam.repository.LevelSectionConfigRepository;
import com.simulator.question.entity.ListeningAudio;
import com.simulator.question.entity.Question;
import com.simulator.question.entity.QuestionOption;
import com.simulator.question.entity.SpeakingTask;
import com.simulator.question.entity.SpeakingTaskType;
import com.simulator.question.repository.ListeningAudioRepository;
import com.simulator.question.repository.QuestionOptionRepository;
import com.simulator.question.repository.QuestionRepository;
import com.simulator.question.repository.SpeakingTaskRepository;
import com.simulator.storage.ContentStorage;
import com.simulator.user.entity.User;
import com.simulator.user.repository.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ciclo de vida de un intento: selección de preguntas, secciones con límite de tiempo del servidor,
 * respuestas y reproducción única de Listening. Ver docs/ARCHITECTURE.md §4 y §7.
 */
@Service
public class AttemptService {

    /** El README define exactamente cuatro tareas de Speaking (Task 1 a Task 4). */
    static final int SPEAKING_TASKS = 4;

    private static final Logger log = LoggerFactory.getLogger(AttemptService.class);

    private final ExamAttemptRepository attempts;
    private final AttemptQuestionRepository attemptQuestions;
    private final AttemptListeningPlayRepository plays;
    private final SpeakingResponseRepository speakingResponses;
    private final ExamLevelRepository levels;
    private final LevelSectionConfigRepository sectionConfigs;
    private final LevelPartConfigRepository partConfigs;
    private final QuestionRepository questions;
    private final QuestionOptionRepository options;
    private final SpeakingTaskRepository speakingTasks;
    private final ListeningAudioRepository audios;
    private final UserRepository users;
    private final ContentStorage storage;
    private final ExamProperties examProperties;
    private final SpeakingProperties speakingProperties;
    private final Clock clock;
    private final RandomGenerator random = RandomGenerator.getDefault();

    public AttemptService(ExamAttemptRepository attempts, AttemptQuestionRepository attemptQuestions,
            AttemptListeningPlayRepository plays, SpeakingResponseRepository speakingResponses,
            ExamLevelRepository levels, LevelSectionConfigRepository sectionConfigs,
            LevelPartConfigRepository partConfigs, QuestionRepository questions, QuestionOptionRepository options,
            SpeakingTaskRepository speakingTasks, ListeningAudioRepository audios, UserRepository users,
            ContentStorage storage, ExamProperties examProperties, SpeakingProperties speakingProperties,
            Clock clock) {
        this.attempts = attempts;
        this.attemptQuestions = attemptQuestions;
        this.plays = plays;
        this.speakingResponses = speakingResponses;
        this.levels = levels;
        this.sectionConfigs = sectionConfigs;
        this.partConfigs = partConfigs;
        this.questions = questions;
        this.options = options;
        this.speakingTasks = speakingTasks;
        this.audios = audios;
        this.users = users;
        this.storage = storage;
        this.examProperties = examProperties;
        this.speakingProperties = speakingProperties;
        this.clock = clock;
    }

    // ------------------------------------------------------------------ inicio

    @Transactional
    public AttemptSummary start(Long userId, String levelCode) {
        // Bloquea al usuario: dos solicitudes simultáneas no pueden crear dos intentos en curso.
        User user = users.findByIdForUpdate(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Inicia sesión para continuar."));
        attempts.findFirstByUserIdAndStatus(userId, AttemptStatus.IN_PROGRESS).ifPresent(a -> {
            throw new ApiException(HttpStatus.CONFLICT, "ATTEMPT_IN_PROGRESS",
                    "Ya tienes un examen en curso. Continúalo antes de iniciar otro.");
        });
        ExamLevel level = levels.findByCodeAndActiveTrue(levelCode)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "LEVEL_NOT_FOUND", "El nivel no existe."));

        Set<String> previous = attempts.findFirstByUserIdAndLevelIdOrderByStartedAtDescIdDesc(userId, level.getId())
                .map(this::unitKeysOf).orElse(Set.of());

        int reused = 0;
        List<Question> selected = new ArrayList<>();
        Map<Part, List<List<Question>>> unitsByPart = unitsByPart(questions.findByLevelIdAndActiveTrue(level.getId()));
        for (LevelPartConfig config : partConfigs.findByLevelIdOrderByOrderIndex(level.getId())) {
            List<List<Question>> available = unitsByPart.getOrDefault(config.getPart(), List.of());
            UnitPicker.Picked<List<Question>> picked = pickOrFail(available, previous, unit -> unitKey(unit.get(0)),
                    config.getUnitCount(), level, config.getPart().name());
            reused += picked.reused();
            picked.units().forEach(selected::addAll);
        }

        List<SpeakingTask> tasks = new ArrayList<>();
        Map<Integer, List<SpeakingTask>> tasksByNumber = speakingTasks.findByLevelIdAndActiveTrue(level.getId()).stream()
                .collect(Collectors.groupingBy(SpeakingTask::getTaskNumber, TreeMap::new, Collectors.toList()));
        for (int number = 1; number <= SPEAKING_TASKS; number++) {
            UnitPicker.Picked<SpeakingTask> picked = pickOrFail(tasksByNumber.getOrDefault(number, List.of()), previous,
                    task -> "T" + task.getId(), 1, level, "SPEAKING_TASK_" + number);
            reused += picked.reused();
            tasks.addAll(picked.units());
        }

        Instant now = clock.instant();
        ExamAttempt attempt = new ExamAttempt(user, level, now, reused);
        for (LevelSectionConfig config : sectionConfigs.findByLevelIdOrderByOrderIndex(level.getId())) {
            attempt.addSection(config.getSection(), config.getOrderIndex(), config.getDurationSeconds());
        }
        attempts.save(attempt);

        Map<Long, List<QuestionOption>> optionsByQuestion = optionsByQuestion(selected);
        Map<Section, Integer> positions = new LinkedHashMap<>();
        List<AttemptQuestion> rows = new ArrayList<>();
        for (Question question : selected) {
            int position = positions.merge(question.getSection(), 1, Integer::sum);
            rows.add(new AttemptQuestion(attempt, question, position, optionOrder(question, optionsByQuestion)));
        }
        attemptQuestions.saveAll(rows);
        for (int i = 0; i < tasks.size(); i++) {
            speakingResponses.save(new SpeakingResponse(attempt, tasks.get(i), i + 1));
        }

        if (reused > 0) {
            log.info("Intento {} (usuario {}, {}): el banco no alcanzó para excluir el intento anterior; {} unidades repetidas.",
                    attempt.getId(), userId, level.getCode(), reused);
        }
        return AttemptSummary.from(attempt);
    }

    @Transactional
    public Optional<AttemptSummary> currentAttempt(Long userId) {
        return attempts.findFirstByUserIdAndStatus(userId, AttemptStatus.IN_PROGRESS)
                .map(a -> attempts.findByIdAndUserId(a.getId(), userId).orElseThrow())
                .map(attempt -> {
                    refresh(attempt, clock.instant());
                    return AttemptSummary.from(attempt);
                });
    }

    // ------------------------------------------------------------------ sección actual

    /** Devuelve la sección actual. Si todavía no empezó, la inicia y fija su límite en el servidor. */
    @Transactional
    public CurrentSectionResponse currentSection(Long userId, Long attemptId) {
        ExamAttempt attempt = load(userId, attemptId);
        Instant now = clock.instant();
        refresh(attempt, now);
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            return new CurrentSectionResponse(attempt.getId(), attempt.getLevel().getCode(), attempt.getStatus(), null);
        }
        AttemptSection section = attempt.current().orElseThrow();
        if (section.getStatus() == SectionStatus.PENDING) {
            section.start(now);
        }
        return new CurrentSectionResponse(attempt.getId(), attempt.getLevel().getCode(), attempt.getStatus(),
                sectionState(attempt, section, now));
    }

    /**
     * Cierra la sección (Q5: el estudiante puede terminar antes, con confirmación en el frontend).
     * La siguiente sección no arranca aquí: su reloj empieza cuando el estudiante entra (GET current-section).
     */
    @Transactional
    public AttemptSummary finishSection(Long userId, Long attemptId, Section sectionName) {
        ExamAttempt attempt = load(userId, attemptId);
        Instant now = clock.instant();
        refresh(attempt, now);
        AttemptSection section = attempt.section(sectionName)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SECTION_NOT_FOUND", "La sección no existe."));
        if (section.getStatus() == SectionStatus.IN_PROGRESS && attempt.getCurrentSection() == sectionName) {
            section.finish(now);
            advance(attempt, now);
        } else if (!section.getStatus().isClosed()) {
            throw new ApiException(HttpStatus.CONFLICT, "SECTION_NOT_CURRENT", "Esa sección no está en curso.");
        }
        // Si ya estaba cerrada (por ejemplo, venció), se responde con el estado actual: la operación es idempotente.
        return AttemptSummary.from(attempt);
    }

    // ------------------------------------------------------------------ respuestas

    /** Guarda o cambia la respuesta. Solo dentro de la sección en curso y antes del límite más la tolerancia. */
    @Transactional
    public void answer(Long userId, Long attemptId, Long attemptQuestionId, Long optionId) {
        ExamAttempt attempt = load(userId, attemptId);
        Instant now = clock.instant();
        refresh(attempt, now);
        AttemptQuestion row = attemptQuestions.findByIdAndAttemptId(attemptQuestionId, attemptId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "QUESTION_NOT_FOUND", "La pregunta no pertenece a este intento."));
        AttemptSection section = openSection(attempt, row.getSection(), now);
        if (!row.optionOrder().contains(optionId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_OPTION", "La opción no pertenece a la pregunta.");
        }
        QuestionOption option = options.findById(optionId).orElseThrow();
        row.answer(optionId, option.isCorrect(), now);
        log.debug("Respuesta registrada: intento {}, sección {}, pregunta {}", attemptId, section.getSection(), row.getId());
    }

    // ------------------------------------------------------------------ audios de Listening

    /**
     * Entrega un audio de Listening una sola vez por intento (A9, opción B). Registrar la entrega y servir
     * el archivo ocurren en la misma transacción; la restricción UNIQUE cubre solicitudes simultáneas.
     */
    @Transactional
    public ListeningAudioFile serveListeningAudio(Long userId, Long attemptId, Long audioId) {
        ExamAttempt attempt = load(userId, attemptId);
        Instant now = clock.instant();
        refresh(attempt, now);
        openSection(attempt, Section.LISTENING, now);
        if (!attemptQuestions.existsByAttemptIdAndQuestion_ListeningAudio_Id(attemptId, audioId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "AUDIO_NOT_FOUND", "El audio no pertenece a este intento.");
        }
        if (plays.existsByAttemptIdAndListeningAudioId(attemptId, audioId)) {
            throw new ApiException(HttpStatus.GONE, "AUDIO_ALREADY_PLAYED", "Este audio ya se reprodujo.");
        }
        ListeningAudio audio = audios.findById(audioId).orElseThrow();
        Resource resource = storage.load(audio.getFilePath());
        plays.saveAndFlush(new AttemptListeningPlay(attemptId, audioId, now));
        return new ListeningAudioFile(resource, audio.getMimeType());
    }

    public record ListeningAudioFile(Resource resource, String mimeType) {
    }

    // ------------------------------------------------------------------ tiempo

    /** Cierre perezoso (§7.1): si la sección actual pasó su límite más la tolerancia, vence y se avanza. */
    private void refresh(ExamAttempt attempt, Instant now) {
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            return;
        }
        attempt.current().filter(s -> s.isOverdue(now, examProperties.latencyTolerance())).ifPresent(section -> {
            section.expire();
            advance(attempt, now);
        });
    }

    private void advance(ExamAttempt attempt, Instant now) {
        attempt.advance(now);
        if (attempt.getStatus() == AttemptStatus.EVALUATING) {
            speakingResponses.findByAttemptIdOrderByPosition(attempt.getId())
                    .forEach(SpeakingResponse::closeForEvaluation);
        }
    }

    private AttemptSection openSection(ExamAttempt attempt, Section sectionName, Instant now) {
        AttemptSection section = attempt.section(sectionName).orElseThrow();
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS || attempt.getCurrentSection() != sectionName
                || !section.acceptsAnswersAt(now, examProperties.latencyTolerance())) {
            throw new ApiException(HttpStatus.CONFLICT, "SECTION_CLOSED",
                    "La sección ya terminó: no se aceptan más respuestas.");
        }
        return section;
    }

    private ExamAttempt load(Long userId, Long attemptId) {
        return attempts.findByIdAndUserId(attemptId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ATTEMPT_NOT_FOUND", "El intento no existe."));
    }

    // ------------------------------------------------------------------ vistas

    private SectionState sectionState(ExamAttempt attempt, AttemptSection section, Instant now) {
        List<QuestionGroup> groups = List.of();
        List<SpeakingTaskView> tasks = List.of();
        if (section.getSection() == Section.SPEAKING) {
            tasks = speakingResponses.findByAttemptIdOrderByPosition(attempt.getId()).stream()
                    .map(this::speakingView).toList();
        } else {
            groups = questionGroups(attempt.getId(), section.getSection());
        }
        return new SectionState(section.getSection(), attempt.getSections().indexOf(section) + 1,
                attempt.getSections().size(), section.getStatus(), section.getStartedAt(), section.getDeadlineAt(),
                now, groups, tasks);
    }

    private List<QuestionGroup> questionGroups(Long attemptId, Section section) {
        List<AttemptQuestion> rows = attemptQuestions.findByAttemptIdAndSectionOrderByPosition(attemptId, section);
        Map<Long, QuestionOption> optionById = options.findByQuestionIdIn(
                rows.stream().map(r -> r.getQuestion().getId()).toList()).stream()
                .collect(Collectors.toMap(QuestionOption::getId, Function.identity()));
        Set<Long> played = new HashSet<>();
        plays.findByAttemptId(attemptId).forEach(p -> played.add(p.getListeningAudioId()));

        List<QuestionGroup> groups = new ArrayList<>();
        String currentKey = null;
        List<QuestionView> currentQuestions = null;
        for (AttemptQuestion row : rows) {
            Question question = row.getQuestion();
            String key = unitKey(question);
            if (!key.equals(currentKey)) {
                currentKey = key;
                currentQuestions = new ArrayList<>();
                groups.add(newGroup(question, played, currentQuestions));
            }
            List<OptionView> optionViews = row.optionOrder().stream()
                    .map(id -> new OptionView(id, optionById.get(id).getOptionText())).toList();
            currentQuestions.add(new QuestionView(row.getId(), row.getPosition(), question.getQuestionType(),
                    question.getStem(), optionViews, row.getSelectedOptionId()));
        }
        return groups;
    }

    private static QuestionGroup newGroup(Question question, Set<Long> played, List<QuestionView> questions) {
        return switch (question.getPart().grouping()) {
            case AUDIO -> new QuestionGroup(GroupKind.AUDIO, question.getPart(),
                    new AudioInfo(question.getListeningAudio().getId(), played.contains(question.getListeningAudio().getId())),
                    null, questions);
            case PASSAGE -> new QuestionGroup(GroupKind.PASSAGE, question.getPart(), null,
                    new PassageInfo(question.getReadingPassage().getId(), question.getReadingPassage().getTitle(),
                            question.getReadingPassage().getContent()),
                    questions);
            case NONE -> new QuestionGroup(GroupKind.SINGLE, question.getPart(), null, null, questions);
        };
    }

    private SpeakingTaskView speakingView(SpeakingResponse response) {
        SpeakingTask task = response.getTask();
        Double referenceSeconds = task.getReferenceAudioSeconds() == null ? null : task.getReferenceAudioSeconds().doubleValue();
        int responseSeconds = task.getTaskType() == SpeakingTaskType.READ_ALOUD && referenceSeconds != null
                ? speakingProperties.readAloud().responseSeconds(referenceSeconds)
                : task.getResponseSeconds();
        return new SpeakingTaskView(response.getId(), response.getPosition(), task.getTaskNumber(), task.getTaskType(),
                task.getPrompt(), task.getReadingText(), task.getReferenceAudioPath() != null, referenceSeconds,
                task.getPrepSeconds(), responseSeconds, response.getEvalStatus());
    }

    // ------------------------------------------------------------------ selección

    /** Agrupa el banco en unidades por parte; las preguntas de un audio o pasaje quedan juntas y en orden. */
    private static Map<Part, List<List<Question>>> unitsByPart(List<Question> bank) {
        Map<Part, Map<String, List<Question>>> grouped = new LinkedHashMap<>();
        for (Question question : bank) {
            if (question.getListeningAudio() != null && !question.getListeningAudio().isActive()
                    || question.getReadingPassage() != null && !question.getReadingPassage().isActive()) {
                continue;
            }
            grouped.computeIfAbsent(question.getPart(), p -> new LinkedHashMap<>())
                    .computeIfAbsent(unitKey(question), k -> new ArrayList<>()).add(question);
        }
        Map<Part, List<List<Question>>> result = new LinkedHashMap<>();
        grouped.forEach((part, units) -> result.put(part, units.values().stream()
                .peek(unit -> unit.sort(Comparator.comparingInt(Question::getGroupOrder)))
                .toList()));
        return result;
    }

    static String unitKey(Question question) {
        return switch (question.getPart().grouping()) {
            case AUDIO -> "A" + question.getListeningAudio().getId();
            case PASSAGE -> "P" + question.getReadingPassage().getId();
            case NONE -> "Q" + question.getId();
        };
    }

    private Set<String> unitKeysOf(ExamAttempt previous) {
        Set<String> keys = new HashSet<>();
        attemptQuestions.findByAttemptIdOrderBySectionAscPositionAsc(previous.getId())
                .forEach(row -> keys.add(unitKey(row.getQuestion())));
        speakingResponses.findByAttemptIdOrderByPosition(previous.getId())
                .forEach(response -> keys.add("T" + response.getTask().getId()));
        return keys;
    }

    private <T> UnitPicker.Picked<T> pickOrFail(List<T> available, Set<String> previous, Function<T, String> key,
            int count, ExamLevel level, String part) {
        return UnitPicker.pick(available, previous, key, count, random).orElseThrow(() -> {
            log.error("Banco insuficiente: {} {} requiere {} unidades y hay {} activas.", level.getCode(), part, count,
                    available.size());
            return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "BANK_INSUFFICIENT",
                    "El banco de preguntas de este nivel está incompleto. Avisa al administrador.");
        });
    }

    private Map<Long, List<QuestionOption>> optionsByQuestion(List<Question> selected) {
        return options.findByQuestionIdIn(selected.stream().map(Question::getId).toList()).stream()
                .collect(Collectors.groupingBy(QuestionOption::getQuestionId));
    }

    /** Orden de opciones del intento (§4.3 paso 6). Error Identification conserva el orden de la oración. */
    private List<Long> optionOrder(Question question, Map<Long, List<QuestionOption>> optionsByQuestion) {
        List<QuestionOption> list = new ArrayList<>(optionsByQuestion.getOrDefault(question.getId(), List.of()));
        list.sort(Comparator.comparingInt(QuestionOption::getDisplayOrder));
        if (question.isShuffleOptions()) {
            UnitPicker.shuffle(list, random);
        }
        return list.stream().map(QuestionOption::getId).toList();
    }
}
