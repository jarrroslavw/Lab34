package moonlab;

import java.util.List;
import java.util.function.Consumer;

// Расставляет события истории по порядку и передаёт результаты действий в консоль.
final class Scenario {
    // Сценарий запускается статическим методом play. Создавать экземпляр Scenario не требуется.
    private Scenario() {}

    // conditions содержит начальные данные, а tell принимает каждую строку рассказа.
    // В обычном запуске tell печатает в консоль. В тестах он добавляет строку в список.
    static void play(Conditions conditions, Consumer<String> tell) throws AirlockException {
        // Знайка и профессор — два отдельных объекта Navigator со своими именами и состоянием.
        // List<CrewMember> позволяет обращаться к обоим через общее действие act().
        List<CrewMember> navigators = List.of(new Navigator("Знайка"), new Navigator("Профессор Звёздочкин"));
        for (var member : navigators) tell.accept(member.act());

        // var оставляет тип переменной на вывод компилятору. Здесь reserveSuit имеет тип Spacesuit.
        var reserveSuit = new Spacesuit("Бурмалда", conditions.reservePressureKpa());
        // У первых двух скафандров фиксированное давление. Результат проверки «Бурмалды» зависит от запуска.
        var rocket = new Rocket("Лунная ракета", List.of(
                new Spacesuit("Луна-1", 50), new Spacesuit("Луна-2", 47), reserveSuit));
        // Ракета запоминает свои повреждения. При отказе привода меняется и состояние двери шлюза.
        rocket.sustain(conditions.damage());
        tell.accept("Ночью раздался взрыв. К рассвету коротышки расчистили место у ангара.");
        tell.accept(rocket.damage().describe());

        // К выгрузке скафандров переходим после успешного открытия шлюза.
        openAirlock(rocket, tell);
        var unloadedSuits = rocket.unloadSpacesuits(); // Освобождаем отсек и получаем то, что вынесли.
        tell.accept("Дверь шлюза открыта. Коротышки вынесли скафандры.");

        // По очереди осматриваем вынесенные скафандры и считаем годные комплекты.
        int readySuits = 0;
        for (var suit : unloadedSuits) {
            // inspect сохраняет результат в самом скафандре, затем возвращает его в сценарий.
            if (suit.inspect() == Spacesuit.Inspection.READY) {
                readySuits++; // Увеличиваем счётчик на один.
                tell.accept("Скафандр «%s» прошёл проверку.".formatted(suit.callsign()));
            } else {
                // Про негодный комплект выводим отдельную строку, как в журнале осмотра.
                tell.accept("Скафандр «%s» не держит нужное давление. Его отложили.".formatted(suit.callsign()));
            }
        }
        tell.accept("Исправных скафандров %d.".formatted(readySuits));

        // Эти две реплики связывают проверку снаряжения с эпизодом прощания.
        tell.accept("К полудню вернулись Винтик, Шпунтик, Козлик и Пончик. Винтик и Шпунтик подарили Козлику вездеход.");
        tell.accept("Космонавты продолжили подготовку. Нееловцы пришли проститься с друзьями.");
        // Доктору передаём того же Незнайку. Поэтому он увидит состояние пациента после первого act().
        var neznaika = new Cosmonaut("Незнайка", conditions.neznaikaWillFaint());
        List<CrewMember> farewell = List.of(neznaika, new Doctor("Пилюлькин", neznaika));
        // Сначала act() вызывается у Незнайки, затем у доктора. Java выбирает нужный метод по типу объекта.
        for (var member : farewell) tell.accept(member.act());
    }

    // Оба пилота управляют одним шлюзом. Если оба получают отказ, его чинит Клёпка.
    private static void openAirlock(Rocket rocket, Consumer<String> tell) throws AirlockException {
        List<CrewMember> pilots = List.of(new Pilot("Фуксия", rocket.airlock()), new Pilot("Селёдочка", rocket.airlock()));
        for (var pilot : pilots) {
            tell.accept("%s нажала кнопку шлюза.".formatted(pilot.name()));
            try {
                tell.accept(pilot.act());
                return; // Первая успешная попытка завершает весь метод.
            } catch (AirlockException blocked) {
                // Отказ обработан. После этой строки цикл попробует следующего пилота.
                tell.accept(blocked.getMessage());
            }
        }
        // Сюда доходим после двух отказов. Клёпка чинит привод, после ремонта дверь открывается командой open().
        CrewMember engineer = new Engineer("Клёпка", rocket);
        tell.accept(engineer.act());
        rocket.airlock().open();
    }
}
