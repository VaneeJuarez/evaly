-- Módulo de examen: niveles, configuración, banco de preguntas, intentos y respuestas.
-- Los enums se guardan como VARCHAR (los valores válidos viven en los enums de Java).
-- Ver docs/ARCHITECTURE.md §4 (banco y selección) y §7 (tiempos).

-- ---------- Niveles y configuración (valores provisionales, §4.1 y §7.2) ----------

CREATE TABLE exam_levels (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    code        VARCHAR(20)  NOT NULL,
    name        VARCHAR(80)  NOT NULL,
    description VARCHAR(255) NOT NULL,
    cefr_range  VARCHAR(20)  NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_exam_levels PRIMARY KEY (id),
    CONSTRAINT uk_exam_levels_code UNIQUE (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE level_section_config (
    id               BIGINT      NOT NULL AUTO_INCREMENT,
    level_id         BIGINT      NOT NULL,
    section          VARCHAR(20) NOT NULL,
    order_index      INT         NOT NULL,
    duration_seconds INT         NOT NULL,
    CONSTRAINT pk_level_section_config PRIMARY KEY (id),
    CONSTRAINT uk_level_section UNIQUE (level_id, section),
    CONSTRAINT fk_lsc_level FOREIGN KEY (level_id) REFERENCES exam_levels (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- unit_count: preguntas sueltas, o audios/pasajes/tareas en las partes agrupadas.
CREATE TABLE level_part_config (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    level_id    BIGINT      NOT NULL,
    part        VARCHAR(30) NOT NULL,
    order_index INT         NOT NULL,
    unit_count  INT         NOT NULL,
    CONSTRAINT pk_level_part_config PRIMARY KEY (id),
    CONSTRAINT uk_level_part UNIQUE (level_id, part),
    CONSTRAINT fk_lpc_level FOREIGN KEY (level_id) REFERENCES exam_levels (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

INSERT INTO exam_levels (code, name, description, cefr_range) VALUES
    ('LEVEL_1', 'Level 1 — Intermediate to Advanced', 'Vocabulario académico y técnico, textos científicos y estructuras avanzadas.', 'A1–C1'),
    ('LEVEL_2', 'Level 2 — High-beginner to Intermediate', 'Vocabulario cotidiano, textos generales y estructuras fundamentales.', 'Below A2–B1');

INSERT INTO level_section_config (level_id, section, order_index, duration_seconds)
SELECT l.id, s.section, s.order_index, CASE l.code WHEN 'LEVEL_1' THEN s.l1 ELSE s.l2 END
FROM exam_levels l
CROSS JOIN (
    SELECT 'LISTENING' AS section, 1 AS order_index, 2100 AS l1, 1500 AS l2
    UNION ALL SELECT 'GRAMMAR',   2, 1500, 1080
    UNION ALL SELECT 'READING',   3, 3480, 1920
    UNION ALL SELECT 'SPEAKING',  4,  720,  600
) s;

INSERT INTO level_part_config (level_id, part, order_index, unit_count)
SELECT l.id, p.part, p.order_index, CASE l.code WHEN 'LEVEL_1' THEN p.l1 ELSE p.l2 END
FROM exam_levels l
CROSS JOIN (
    SELECT 'LISTENING_A' AS part, 1 AS order_index, 4 AS l1, 3 AS l2
    UNION ALL SELECT 'LISTENING_B',          2, 3, 2
    UNION ALL SELECT 'LISTENING_C',          3, 2, 1
    UNION ALL SELECT 'SENTENCE_COMPLETION',  4, 8, 6
    UNION ALL SELECT 'ERROR_IDENTIFICATION', 5, 6, 4
    UNION ALL SELECT 'READING_PASSAGE',      6, 2, 1
) p;

-- ---------- Banco ----------

CREATE TABLE listening_audios (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    code             VARCHAR(40)   NOT NULL,
    level_id         BIGINT        NOT NULL,
    part             VARCHAR(30)   NOT NULL,
    file_path        VARCHAR(255)  NOT NULL,
    mime_type        VARCHAR(50)   NOT NULL,
    duration_seconds DECIMAL(7, 2) NOT NULL,
    transcript       TEXT          NOT NULL,
    content_source   VARCHAR(20)   NOT NULL,
    active           BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_listening_audios PRIMARY KEY (id),
    CONSTRAINT uk_listening_audios_code UNIQUE (code),
    CONSTRAINT fk_la_level FOREIGN KEY (level_id) REFERENCES exam_levels (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE reading_passages (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    code           VARCHAR(40)  NOT NULL,
    level_id       BIGINT       NOT NULL,
    title          VARCHAR(200) NOT NULL,
    content        TEXT         NOT NULL,
    content_source VARCHAR(20)  NOT NULL,
    active         BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_reading_passages PRIMARY KEY (id),
    CONSTRAINT uk_reading_passages_code UNIQUE (code),
    CONSTRAINT fk_rp_level FOREIGN KEY (level_id) REFERENCES exam_levels (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE questions (
    id                 BIGINT      NOT NULL AUTO_INCREMENT,
    code               VARCHAR(40) NOT NULL,
    level_id           BIGINT      NOT NULL,
    section            VARCHAR(20) NOT NULL,
    part               VARCHAR(30) NOT NULL,
    question_type      VARCHAR(40) NOT NULL,
    stem               TEXT        NOT NULL,
    explanation        TEXT        NOT NULL,
    listening_audio_id BIGINT      NULL,
    reading_passage_id BIGINT      NULL,
    group_order        INT         NOT NULL DEFAULT 1,
    shuffle_options    BOOLEAN     NOT NULL DEFAULT TRUE,
    content_source     VARCHAR(20) NOT NULL,
    active             BOOLEAN     NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_questions PRIMARY KEY (id),
    CONSTRAINT uk_questions_code UNIQUE (code),
    CONSTRAINT fk_q_level FOREIGN KEY (level_id) REFERENCES exam_levels (id),
    CONSTRAINT fk_q_audio FOREIGN KEY (listening_audio_id) REFERENCES listening_audios (id),
    CONSTRAINT fk_q_passage FOREIGN KEY (reading_passage_id) REFERENCES reading_passages (id),
    INDEX ix_questions_level_part (level_id, part, active)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE question_options (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    question_id   BIGINT       NOT NULL,
    label         CHAR(1)      NOT NULL,
    option_text   VARCHAR(500) NOT NULL,
    is_correct    BOOLEAN      NOT NULL,
    display_order INT          NOT NULL,
    CONSTRAINT pk_question_options PRIMARY KEY (id),
    CONSTRAINT uk_question_options_order UNIQUE (question_id, display_order),
    CONSTRAINT fk_qo_question FOREIGN KEY (question_id) REFERENCES questions (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE speaking_tasks (
    id                      BIGINT        NOT NULL AUTO_INCREMENT,
    code                    VARCHAR(40)   NOT NULL,
    level_id                BIGINT        NOT NULL,
    task_number             INT           NOT NULL,
    task_type               VARCHAR(20)   NOT NULL,
    prompt                  TEXT          NOT NULL,
    reading_text            TEXT          NULL,
    reference_audio_path    VARCHAR(255)  NULL,
    reference_audio_seconds DECIMAL(7, 2) NULL,
    prep_seconds            INT           NOT NULL,
    response_seconds        INT           NOT NULL,
    keywords                VARCHAR(500)  NULL,
    content_source          VARCHAR(20)   NOT NULL,
    active                  BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_speaking_tasks PRIMARY KEY (id),
    CONSTRAINT uk_speaking_tasks_code UNIQUE (code),
    CONSTRAINT fk_st_level FOREIGN KEY (level_id) REFERENCES exam_levels (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Intentos ----------

CREATE TABLE exam_attempts (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    user_id         BIGINT      NOT NULL,
    level_id        BIGINT      NOT NULL,
    status          VARCHAR(20) NOT NULL,
    current_section VARCHAR(20) NULL,
    reused_units    INT         NOT NULL DEFAULT 0,
    started_at      DATETIME(6) NOT NULL,
    finished_at     DATETIME(6) NULL,
    completed_at    DATETIME(6) NULL,
    version         BIGINT      NOT NULL DEFAULT 0,
    CONSTRAINT pk_exam_attempts PRIMARY KEY (id),
    CONSTRAINT fk_ea_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_ea_level FOREIGN KEY (level_id) REFERENCES exam_levels (id),
    INDEX ix_attempts_user_level (user_id, level_id, started_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE attempt_sections (
    id               BIGINT      NOT NULL AUTO_INCREMENT,
    attempt_id       BIGINT      NOT NULL,
    section          VARCHAR(20) NOT NULL,
    order_index      INT         NOT NULL,
    status           VARCHAR(20) NOT NULL,
    duration_seconds INT         NOT NULL,
    started_at       DATETIME(6) NULL,
    deadline_at      DATETIME(6) NULL,
    finished_at      DATETIME(6) NULL,
    CONSTRAINT pk_attempt_sections PRIMARY KEY (id),
    CONSTRAINT uk_attempt_section UNIQUE (attempt_id, section),
    CONSTRAINT fk_as_attempt FOREIGN KEY (attempt_id) REFERENCES exam_attempts (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- La respuesta vive en la misma fila (relación 1 a 1): selected_option_id, is_correct, answered_at.
CREATE TABLE attempt_questions (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    attempt_id         BIGINT       NOT NULL,
    question_id        BIGINT       NOT NULL,
    section            VARCHAR(20)  NOT NULL,
    position           INT          NOT NULL,
    option_order       VARCHAR(100) NOT NULL,
    selected_option_id BIGINT       NULL,
    is_correct         BOOLEAN      NULL,
    answered_at        DATETIME(6)  NULL,
    CONSTRAINT pk_attempt_questions PRIMARY KEY (id),
    CONSTRAINT uk_attempt_question UNIQUE (attempt_id, question_id),
    CONSTRAINT uk_attempt_question_position UNIQUE (attempt_id, section, position),
    CONSTRAINT fk_aq_attempt FOREIGN KEY (attempt_id) REFERENCES exam_attempts (id),
    CONSTRAINT fk_aq_question FOREIGN KEY (question_id) REFERENCES questions (id),
    CONSTRAINT fk_aq_option FOREIGN KEY (selected_option_id) REFERENCES question_options (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- Reproducción única de Listening (A9): una fila por audio servido. La UNIQUE impide servirlo dos veces.
CREATE TABLE attempt_listening_plays (
    id                 BIGINT      NOT NULL AUTO_INCREMENT,
    attempt_id         BIGINT      NOT NULL,
    listening_audio_id BIGINT      NOT NULL,
    served_at          DATETIME(6) NOT NULL,
    CONSTRAINT pk_attempt_listening_plays PRIMARY KEY (id),
    CONSTRAINT uk_attempt_listening_play UNIQUE (attempt_id, listening_audio_id),
    CONSTRAINT fk_alp_attempt FOREIGN KEY (attempt_id) REFERENCES exam_attempts (id),
    CONSTRAINT fk_alp_audio FOREIGN KEY (listening_audio_id) REFERENCES listening_audios (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- Una fila por tarea de Speaking del intento, creada junto con el intento.
-- Las columnas de evaluación las usa el módulo de Speaking (§6).
CREATE TABLE speaking_responses (
    id                    BIGINT        NOT NULL AUTO_INCREMENT,
    attempt_id            BIGINT        NOT NULL,
    speaking_task_id      BIGINT        NOT NULL,
    position              INT           NOT NULL,
    prep_started_at       DATETIME(6)   NULL,
    response_deadline_at  DATETIME(6)   NULL,
    audio_path            VARCHAR(255)  NULL,
    mime_type             VARCHAR(50)   NULL,
    duration_ms           INT           NULL,
    size_bytes            BIGINT        NULL,
    recorded_at           DATETIME(6)   NULL,
    capture_failure       VARCHAR(30)   NULL,
    eval_status           VARCHAR(20)   NOT NULL,
    eval_attempts         INT           NOT NULL DEFAULT 0,
    next_retry_at         DATETIME(6)   NULL,
    processing_started_at DATETIME(6)   NULL,
    last_error            VARCHAR(500)  NULL,
    evaluation_mode       VARCHAR(20)   NULL,
    transcript            TEXT          NULL,
    pronunciation         DECIMAL(5, 2) NULL,
    fluency               DECIMAL(5, 2) NULL,
    grammar               DECIMAL(5, 2) NULL,
    vocabulary            DECIMAL(5, 2) NULL,
    coherence             DECIMAL(5, 2) NULL,
    task_relevance        DECIMAL(5, 2) NULL,
    overall_score         DECIMAL(5, 2) NULL,
    feedback              TEXT          NULL,
    metrics_raw           JSON          NULL,
    evaluated_at          DATETIME(6)   NULL,
    CONSTRAINT pk_speaking_responses PRIMARY KEY (id),
    CONSTRAINT uk_speaking_response UNIQUE (attempt_id, speaking_task_id),
    CONSTRAINT uk_speaking_response_position UNIQUE (attempt_id, position),
    CONSTRAINT fk_sr_attempt FOREIGN KEY (attempt_id) REFERENCES exam_attempts (id),
    CONSTRAINT fk_sr_task FOREIGN KEY (speaking_task_id) REFERENCES speaking_tasks (id),
    INDEX ix_speaking_queue (eval_status, next_retry_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
