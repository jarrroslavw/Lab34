package moonlab;

import java.util.Objects;

// Один скафандр. У него есть позывной, давление и результат осмотра.
final class Spacesuit {
    // Сразу после создания скафандр ещё не проверен. Осмотр переводит его в READY или LEAK.
    enum Inspection { UNTESTED, READY, LEAK }

    // Порог годности для этой модели. Сравнение включает само значение 40.
    static final int MIN_SAFE_PRESSURE_KPA = 40;

    // final делает позывной и давление постоянными для созданного скафандра.
    private final String callsign;
    private final int pressureKpa;
    private Inspection inspection = Inspection.UNTESTED;

    // Проверяем входные данные один раз при создании. Затем методы работают с уже заданным давлением.
    Spacesuit(String callsign, int pressureKpa) {
        if (pressureKpa < 0) throw new IllegalArgumentException("Давление скафандра должно быть неотрицательным.");
        this.callsign = Objects.requireNonNull(callsign);
        this.pressureKpa = pressureKpa;
    }

    // Это основной метод скафандра. Сначала сохраняем результат, затем возвращаем его вызывающему коду.
    Inspection inspect() {
        // Если давление хотя бы 40, выбираем READY. При меньшем давлении выбираем LEAK.
        inspection = pressureKpa >= MIN_SAFE_PRESSURE_KPA ? Inspection.READY : Inspection.LEAK;
        return inspection;
    }

    // Доступ к последнему результату проверки. Повторный осмотр для чтения поля не нужен.
    Inspection inspection() {
        return inspection;
    }

    // Сценарий подставляет позывной в сообщение о годности скафандра.
    String callsign() {
        return callsign;
    }

    // Два объекта с одним позывным представляют один и тот же комплект снаряжения.
    @Override
    public boolean equals(Object other) {
        return other instanceof Spacesuit suit && callsign.equals(suit.callsign);
    }

    // Для хеша используем тот же позывной, что и в equals. Осмотр скафандра сохраняет эту идентичность.
    @Override
    public int hashCode() {
        return callsign.hashCode();
    }

    // Читаемое описание с позывным, давлением и текущим результатом осмотра.
    @Override
    public String toString() {
        return "«%s», %d кПа [%s]".formatted(callsign, pressureKpa, inspection);
    }
}
