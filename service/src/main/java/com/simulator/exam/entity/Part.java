package com.simulator.exam.entity;

/**
 * Partes de las secciones de opción múltiple. Las partes agrupadas seleccionan unidades completas
 * (un audio o un pasaje con todas sus preguntas); las demás seleccionan preguntas sueltas.
 */
public enum Part {
    LISTENING_A(Section.LISTENING, Grouping.AUDIO),
    LISTENING_B(Section.LISTENING, Grouping.AUDIO),
    LISTENING_C(Section.LISTENING, Grouping.AUDIO),
    SENTENCE_COMPLETION(Section.GRAMMAR, Grouping.NONE),
    ERROR_IDENTIFICATION(Section.GRAMMAR, Grouping.NONE),
    READING_PASSAGE(Section.READING, Grouping.PASSAGE);

    public enum Grouping { AUDIO, PASSAGE, NONE }

    private final Section section;
    private final Grouping grouping;

    Part(Section section, Grouping grouping) {
        this.section = section;
        this.grouping = grouping;
    }

    public Section section() {
        return section;
    }

    public Grouping grouping() {
        return grouping;
    }
}
