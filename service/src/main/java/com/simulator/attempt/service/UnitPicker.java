package com.simulator.attempt.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.random.RandomGenerator;

/**
 * Selección aleatoria de unidades (§4.3). Una unidad es una pregunta suelta, un audio o un pasaje
 * con todas sus preguntas, o una tarea de Speaking.
 *
 * <p>Primero se toman unidades que no estuvieron en el intento anterior. Si no alcanzan, el faltante
 * se completa al azar con unidades del intento anterior y se cuenta como reutilizado.
 */
public final class UnitPicker {

    public record Picked<T>(List<T> units, int reused) {
    }

    private UnitPicker() {
    }

    /** @return vacío si ni el banco completo alcanza para {@code count} unidades */
    public static <T> Optional<Picked<T>> pick(List<T> available, Set<String> previousKeys,
            Function<T, String> key, int count, RandomGenerator random) {
        if (available.size() < count) {
            return Optional.empty();
        }
        List<T> fresh = new ArrayList<>();
        List<T> used = new ArrayList<>();
        for (T unit : available) {
            (previousKeys.contains(key.apply(unit)) ? used : fresh).add(unit);
        }
        shuffle(fresh, random);
        shuffle(used, random);
        List<T> result = new ArrayList<>(fresh.subList(0, Math.min(count, fresh.size())));
        int missing = count - result.size();
        result.addAll(used.subList(0, missing));
        shuffle(result, random);
        return Optional.of(new Picked<>(List.copyOf(result), missing));
    }

    static <T> void shuffle(List<T> list, RandomGenerator random) {
        for (int i = list.size() - 1; i > 0; i--) {
            Collections.swap(list, i, random.nextInt(i + 1));
        }
    }
}
