package com.simulator.attempt;

import static org.assertj.core.api.Assertions.assertThat;

import com.simulator.attempt.service.UnitPicker;
import com.simulator.config.SpeakingProperties;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class UnitPickerTest {

    private final Random random = new Random(42);

    @Test
    void prefersUnitsNotUsedInThePreviousAttempt() {
        var picked = UnitPicker.pick(List.of("a", "b", "c", "d"), Set.of("a", "b"), Function.identity(), 2, random)
                .orElseThrow();
        assertThat(picked.units()).containsExactlyInAnyOrder("c", "d");
        assertThat(picked.reused()).isZero();
    }

    @Test
    void completesWithPreviousUnitsWhenTheBankIsShort() {
        var picked = UnitPicker.pick(List.of("a", "b", "c"), Set.of("a", "b"), Function.identity(), 2, random)
                .orElseThrow();
        assertThat(picked.units()).contains("c").hasSize(2).doesNotHaveDuplicates();
        assertThat(picked.reused()).isEqualTo(1);
    }

    @Test
    void failsWhenTheWholeBankIsNotEnough() {
        assertThat(UnitPicker.pick(List.of("a"), Set.of(), Function.identity(), 2, random)).isEmpty();
    }

    @Test
    void readAloudResponseTimeFollowsTheProvisionalFormula() {
        var readAloud = new SpeakingProperties.ReadAloud(1.5, 30, 90, 5);
        assertThat(readAloud.responseSeconds(28)).isEqualTo(45);   // ejemplo de §7.3
        assertThat(readAloud.responseSeconds(10.9)).isEqualTo(30); // mínimo
        assertThat(readAloud.responseSeconds(70)).isEqualTo(90);   // máximo
        assertThat(readAloud.responseSeconds(30)).isEqualTo(45);   // 45 exacto no se redondea
    }
}
