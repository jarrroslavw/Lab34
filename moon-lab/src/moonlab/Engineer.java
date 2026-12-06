package moonlab;

// Инженер Клёпка. Восстанавливает привод двери конкретной ракеты.
final class Engineer extends CrewMember {
    // Эта ссылка даёт получить и шлюз, и сведения о разбитом иллюминаторе.
    private final Rocket rocket;

    Engineer(String name, Rocket rocket) {
        super(name);
        this.rocket = rocket;
    }

    // Представляем шлюз как Repairable. Для ремонта достаточно метода из этого интерфейса.
    @Override
    String act() {
        Repairable drive = rocket.airlock();
        if (drive.repair()) {
            // После успешного ремонта в рассказе указываем, каким путём Клёпка добрался до привода.
            String access = rocket.damage().portholeBroken()
                    ? "попал в кабину через разбитый иллюминатор"
                    : "добрался до привода через служебный люк";
            return "%s %s и восстановил электропривод шлюза.".formatted(name(), access);
        }
        // Если привод уже был исправен, repair возвращает false.
        return "%s убедился, что привод исправен.".formatted(name());
    }
}
