package com.simulator.attempt.entity;

import com.simulator.exam.entity.ExamLevel;
import com.simulator.exam.entity.Section;
import com.simulator.user.entity.User;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "exam_attempts")
public class ExamAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "level_id", nullable = false)
    private ExamLevel level;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttemptStatus status = AttemptStatus.IN_PROGRESS;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_section", length = 20)
    private Section currentSection;

    @Column(name = "reused_units", nullable = false)
    private int reusedUnits;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Version
    private long version;

    @OneToMany(mappedBy = "attempt", cascade = CascadeType.ALL)
    @OrderBy("orderIndex")
    private List<AttemptSection> sections = new ArrayList<>();

    protected ExamAttempt() {
    }

    public ExamAttempt(User user, ExamLevel level, Instant startedAt, int reusedUnits) {
        this.user = user;
        this.level = level;
        this.startedAt = startedAt;
        this.reusedUnits = reusedUnits;
    }

    public void addSection(Section section, int orderIndex, int durationSeconds) {
        sections.add(new AttemptSection(this, section, orderIndex, durationSeconds));
        if (currentSection == null || orderIndex < section(currentSection).orElseThrow().getOrderIndex()) {
            currentSection = section;
        }
    }

    public Optional<AttemptSection> section(Section section) {
        return sections.stream().filter(s -> s.getSection() == section).findFirst();
    }

    public Optional<AttemptSection> current() {
        return currentSection == null ? Optional.empty() : section(currentSection);
    }

    /**
     * Pasa a la siguiente sección. Si no hay más, el intento termina y queda en EVALUATING
     * hasta que se evalúe Speaking.
     */
    public void advance(Instant now) {
        AttemptSection current = current().orElseThrow();
        Optional<AttemptSection> next = sections.stream()
                .filter(s -> s.getOrderIndex() > current.getOrderIndex())
                .findFirst();
        if (next.isPresent()) {
            currentSection = next.get().getSection();
        } else {
            currentSection = null;
            status = AttemptStatus.EVALUATING;
            finishedAt = now;
        }
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public ExamLevel getLevel() { return level; }
    public AttemptStatus getStatus() { return status; }
    public Section getCurrentSection() { return currentSection; }
    public int getReusedUnits() { return reusedUnits; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public List<AttemptSection> getSections() { return sections; }
}
