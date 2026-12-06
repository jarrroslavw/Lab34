package moonlab;

import java.util.Random;

// Исходные условия одного запуска. Все три значения задаются до начала истории.
record Conditions(Rocket.Damage damage, int reservePressureKpa, boolean neznaikaWillFaint) {
    // Сценарий по отрывку. Ракета лежит на боку. Четыре true задают потерю хвоста,
    // повреждение основного двигателя, разбитый иллюминатор и сломанный привод.
    static Conditions fromStory() {
        var damage = new Rocket.Damage(Rocket.Orientation.ON_SIDE, true, true, true, true);
        // У запасного скафандра 48 кПа. Последнее true означает обморок Незнайки.
        return new Conditions(damage, 48, true);
    }

    // Seed — начальный ключ генератора. Один и тот же ключ даст ту же последовательность значений.
    static Conditions fromSeed(long seed) {
        var random = new Random(seed);
        // Первая случайная монетка выбирает положение, следующие четыре — отдельные повреждения.
        var orientation = random.nextBoolean() ? Rocket.Orientation.ON_SIDE : Rocket.Orientation.UPRIGHT;
        boolean tailLost = random.nextBoolean();
        boolean mainEngineDamaged = random.nextBoolean();
        boolean portholeBroken = random.nextBoolean();
        boolean driveBroken = random.nextBoolean();
        var damage = new Rocket.Damage(orientation, tailLost, mainEngineDamaged, portholeBroken, driveBroken);
        // nextInt включает левую границу и останавливается перед правой. Давление лежит от 25 до 55.
        // Последняя монетка решает, потеряет ли Незнайка сознание.
        return new Conditions(damage, random.nextInt(25, 56), random.nextBoolean());
    }
}
