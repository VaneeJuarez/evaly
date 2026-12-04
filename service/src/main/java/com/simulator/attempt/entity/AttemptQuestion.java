package com.simulator.attempt.entity;

import com.simulator.exam.entity.Section;
import com.simulator.question.entity.Question;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** Pregunta seleccionada para un intento, con el orden de opciones persistido y la respuesta. */
@Entity
@Table(name = "attempt_questions")
public class AttemptQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private ExamAttempt attempt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Section section;

    @Column(nullable = false)
    private int position;

    @Column(name = "option_order", nullable = false, length = 100)
    private String optionOrder;

    @Column(name = "selected_option_id")
    private Long selectedOptionId;

    @Column(name = "is_correct")
    private Boolean correct;

    @Column(name = "answered_at")
    private Instant answeredAt;

    protected AttemptQuestion() {
    }

    public AttemptQuestion(ExamAttempt attempt, Question question, int position, List<Long> optionOrder) {
        this.attempt = attempt;
        this.question = question;
        this.section = question.getSection();
        this.position = position;
        this.optionOrder = optionOrder.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    public List<Long> optionOrder() {
        return Arrays.stream(optionOrder.split(",")).map(Long::valueOf).toList();
    }

    public void answer(Long optionId, boolean isCorrect, Instant now) {
        this.selectedOptionId = optionId;
        this.correct = isCorrect;
        this.answeredAt = now;
    }

    public Long getId() { return id; }
    public ExamAttempt getAttempt() { return attempt; }
    public Question getQuestion() { return question; }
    public Section getSection() { return section; }
    public int getPosition() { return position; }
    public Long getSelectedOptionId() { return selectedOptionId; }
    public Boolean getCorrect() { return correct; }
    public Instant getAnsweredAt() { return answeredAt; }
}
