package com.simulator.question.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "question_options")
public class QuestionOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_id", nullable = false, insertable = false, updatable = false)
    private Long questionId;

    @Column(nullable = false, length = 1)
    private String label;

    @Column(name = "option_text", nullable = false, length = 500)
    private String optionText;

    @Column(name = "is_correct", nullable = false)
    private boolean correct;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    protected QuestionOption() {
    }

    public Long getId() { return id; }
    public Long getQuestionId() { return questionId; }
    public String getLabel() { return label; }
    public String getOptionText() { return optionText; }
    public boolean isCorrect() { return correct; }
    public int getDisplayOrder() { return displayOrder; }
}
