package moonlab;

// Пилот, который пытается открыть шлюз. Эту роль играют Фуксия и Селёдочка
final class Pilot extends CrewMember {
    // Ссылка на дверь ракеты. Оба пилота получают один и тот же объект Airlock.
    private final Airlock airlock;

    Pilot(String name, Airlock airlock) {
        super(name);
        this.airlock = airlock;
    }

    // Результат open() выбирает текст. AirlockException при отказе передаётся в Scenario.
    @Override
    String act() throws AirlockException {
        return airlock.open()
                ? "%s привела шлюз в действие.".formatted(name())
                : "%s убедилась, что шлюз уже открыт.".formatted(name());
    }
}
