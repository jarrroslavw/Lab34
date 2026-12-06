package moonlab;

import java.util.Objects;

// Шлюз ракеты. Сам хранит состояние двери и решает, когда её можно открыть.
final class Airlock implements Repairable {
    // Enum задаёт полный набор состояний. CLOSED означает исправный привод и закрытую дверь.
    private enum State { CLOSED, JAMMED, OPEN }

    // Шлюз связан с одной ракетой. При создании дверь закрыта, привод исправен.
    private final String rocketName;
    private State state = State.CLOSED;

    // requireNonNull проверяет, что строка с именем ракеты задана.
    Airlock(String rocketName) {
        this.rocketName = Objects.requireNonNull(rocketName);
    }

    // После поломки дверь блокируется. При следующем открытии это состояние обработает open().
    void damageDrive() {
        state = State.JAMMED;
    }

    // throws указывает вызывающему коду, что операция может закончиться проверяемым исключением.
    boolean open() throws AirlockException {
        // switch выбирает действие по текущему состоянию и возвращает результат всей операции.
        return switch (state) {
            // При отказе привода сообщаем причину. Её обработает сценарий.
            case JAMMED -> throw new AirlockException("Электропривод не сработал. Дверь осталась закрыта.");
            case OPEN -> false; // false означает, что дверь уже была открыта.
            case CLOSED -> {
                state = State.OPEN;
                yield true; // yield отдаёт значение из блока CLOSED всему выражению switch.
            }
        };
    }

    // Для выгрузки важен прямой вопрос о закрытой двери. Состояние JAMMED тоже блокирует доступ.
    boolean isClosed() {
        return state != State.OPEN;
    }

    // Метод из интерфейса Repairable. Ремонт переводит заклинивший шлюз в состояние CLOSED.
    @Override
    public boolean repair() {
        if (state != State.JAMMED) return false; // Привод уже исправен. Работу по ремонту пропускаем.
        state = State.CLOSED;
        return true;
    }

    // В нашей модели у ракеты один шлюз, поэтому имя ракеты служит идентификатором шлюза.
    @Override
    public boolean equals(Object other) {
        // instanceof проверяет тип и сразу даёт переменную airlock с этим типом.
        return other instanceof Airlock airlock && rocketName.equals(airlock.rocketName);
    }

    // По тому же имени считаем хеш, чтобы равные шлюзы имели одинаковый hashCode.
    @Override
    public int hashCode() {
        return rocketName.hashCode();
    }

    // Строка для вывода и отладки. В ней видны ракета и состояние её шлюза.
    @Override
    public String toString() {
        return "Шлюз ракеты «%s» [%s]".formatted(rocketName, state);
    }
}
