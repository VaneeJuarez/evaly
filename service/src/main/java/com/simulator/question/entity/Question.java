package com.simulator.question.entity;

import com.simulator.exam.entity.Part;
import com.simulator.exam.entity.Section;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/** Pregunta de opción múltiple del banco. Nunca se borra: se desactiva con active = false (§4.4). */
@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(name = "level_id", nullable = false)
    private Long levelId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Section section;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Part part;

    @Column(name = "question_type", nullable = false, length = 40)
    private String questionType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String stem;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String explanation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "listening_audio_id")
    private ListeningAudio listeningAudio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reading_passage_id")
    private ReadingPassage readingPassage;

    @Column(name = "group_order", nullable = false)
    private int groupOrder;

    @Column(name = "shuffle_options", nullable = false)
    private boolean shuffleOptions;

    @Enumerated(EnumType.STRING)
    @Column(name = "content_source", nullable = false, length = 20)
    private ContentSource contentSource;

    @Column(nullable = false)
    private boolean active;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id")
    @OrderBy("displayOrder")
    private List<QuestionOption> options = new ArrayList<>();

    protected Question() {
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public Long getLevelId() { return levelId; }
    public Section getSection() { return section; }
    public Part getPart() { return part; }
    public String getQuestionType() { return questionType; }
    public String getStem() { return stem; }
    public String getExplanation() { return explanation; }
    public ListeningAudio getListeningAudio() { return listeningAudio; }
    public ReadingPassage getReadingPassage() { return readingPassage; }
    public int getGroupOrder() { return groupOrder; }
    public boolean isShuffleOptions() { return shuffleOptions; }
    public ContentSource getContentSource() { return contentSource; }
    public boolean isActive() { return active; }
    public List<QuestionOption> getOptions() { return options; }
}
