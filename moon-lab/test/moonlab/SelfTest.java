package moonlab;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** Пять групп проверок. Этот класс запускается отдельно от самой истории. */
final class SelfTest {
    // У каждой группы свой метод. При успехе последняя строка подтвердит, что все проверки прошли.
    public static void main(String[] args) throws AirlockException {
        checksPressureBoundaryAndIdentity();
        checksAirlockAndInventory();
        checksPatientTransitions();
        checksStoryAndAlternatives();
        checksCommandLine();
        System.out.println("OK — 5 групп проверок");
    }

    // Проверяем порог давления и то, как коллекция узнаёт один и тот же скафандр после осмотра.
    private static void checksPressureBoundaryAndIdentity() {
        // Берём три соседних давления. Подстановка константы делает границу видимой в коде.
        var marginal = new Spacesuit("Луна-1", Spacesuit.MIN_SAFE_PRESSURE_KPA);
        var low = new Spacesuit("Бурмалда", Spacesuit.MIN_SAFE_PRESSURE_KPA - 1);
        var above = new Spacesuit("Луна-2", Spacesuit.MIN_SAFE_PRESSURE_KPA + 1);
        // Другой объект с позывным «Луна-1» представляет тот же комплект снаряжения.
        var sameSuit = new Spacesuit("Луна-1", 51);
        var seen = new HashSet<>(List.of(marginal));

        // Сначала проверяем начальное состояние, затем результаты на границе и по обе стороны от неё.
        require(marginal.inspection() == Spacesuit.Inspection.UNTESTED, "Начальное состояние скафандра");
        require(marginal.inspect() == Spacesuit.Inspection.READY, "Ровно порог — READY");
        require(low.inspect() == Spacesuit.Inspection.LEAK, "Ниже порога — LEAK");
        require(above.inspect() == Spacesuit.Inspection.READY, "Выше порога — READY");
        // Отдельно читаем именно сохранённое поле и повторяем осмотр.
        require(low.inspection() == Spacesuit.Inspection.LEAK, "Итог сохраняется в объекте");
        require(low.inspect() == Spacesuit.Inspection.LEAK, "Повторный осмотр стабилен");
        // Равенство должно работать в обе стороны. HashSet проверяет согласованность equals и hashCode.
        require(marginal.equals(sameSuit) && sameSuit.equals(marginal), "Симметрия equals");
        require(seen.contains(sameSuit) && seen.contains(marginal), "Стабильный хеш после осмотра");
    }

    // Запрещённые операции должны сообщить об ошибке. Успешные операции должны изменить состояние.
    private static void checksAirlockAndInventory() throws AirlockException {
        var suit = new Spacesuit("Луна-1", 50);
        var rocket = new Rocket("Лунная ракета", List.of(suit));
        rocket.sustain(Conditions.fromStory().damage());

        // Ожидаем исключение от open(). Если вызов завершился нормально, тест сообщает об ошибке.
        try {
            rocket.airlock().open();
            throw new AssertionError("Повреждённый привод открыл шлюз");
        } catch (AirlockException expected) {
            require(expected.getMessage().contains("Электропривод"), "Причина сбоя привода");
        }
        // Выгрузка тоже должна отказать. Затем проверим, сохранился ли скафандр в отсеке.
        try {
            rocket.unloadSpacesuits();
            throw new AssertionError("Шлюз пропустил выгрузку при закрытой двери");
        } catch (AirlockException expected) {
            require(expected.getMessage().contains("остаются в отсеке"), "Причина блокировки выгрузки");
        }

        // Первый ремонт и первое открытие меняют состояние. Повтор каждой операции возвращает false.
        require(rocket.airlock().repair() && !rocket.airlock().repair(), "Ремонт переводит JAMMED → CLOSED один раз");
        require(rocket.airlock().isClosed(), "Ремонт сам по себе не открыл дверь");
        require(rocket.airlock().open() && !rocket.airlock().open(), "Открытие меняет состояние один раз");
        // Первая выгрузка отдаёт исходный скафандр, вторая — пустой список.
        require(rocket.unloadSpacesuits().equals(List.of(suit)), "В отсеке после отказа сохранился груз");
        require(rocket.unloadSpacesuits().isEmpty(), "Выгрузка не дублирует скафандры");
    }

    // Проверяем состояние до и после помощи, а также узнаваемость персонажа в коллекции.
    private static void checksPatientTransitions() {
        var neznaika = new Cosmonaut("Незнайка", true);
        CrewMember otherNeznaika = new Cosmonaut("Незнайка", false);
        var seen = new HashSet<>(List.of(neznaika));
        neznaika.act(); // Для этого экземпляра willFaint задан как true.
        require(neznaika.health() == Cosmonaut.Health.FAINTED, "Обморок меняет состояние");
        new Doctor("Пилюлькин", neznaika).act(); // Передаём врачу того же пациента, которого проверяем.
        require(neznaika.health() == Cosmonaut.Health.RECOVERED, "Врач переводит пациента в RECOVERED");
        require(!neznaika.recover(), "Повторная помощь не меняет состояние");
        require(seen.contains(otherNeznaika), "Состояние не входит в идентичность персонажа");
    }

    // Здесь проверяем целые запуски. Ищем ключевые строки и их порядок.
    private static void checksStoryAndAlternatives() throws AirlockException {
        String base = play(Conditions.fromStory());
        require(base.contains("Селёдочка нажала") && base.contains("через разбитый иллюминатор"), "Ветвь по отрывку");
        // indexOf возвращает позицию текста, а при его отсутствии — минус один.
        int repairPosition = base.indexOf("восстановил электропривод");
        require(repairPosition >= 0 && base.indexOf("Дверь шлюза открыта") > repairPosition, "Ремонт перед открытием");
        require(base.contains("Исправных скафандров 3") && base.contains("пришёл в себя"), "Итог базовой ветви");

        // В этой ветке привод исправен, а давление запасного скафандра ниже порога.
        var intact = new Rocket.Damage(Rocket.Orientation.UPRIGHT, false, false, false, false);
        String withoutRepair = play(new Conditions(intact, 39, false));
        require(!withoutRepair.contains("Клёпка") && withoutRepair.contains("Исправных скафандров 2"), "Целый привод и дефект скафандра");
        require(withoutRepair.contains("остался на ногах"), "Ветвь без обморока");

        // Теперь ломаем только привод. Целый иллюминатор направляет инженера к служебному люку.
        var intactWindow = new Rocket.Damage(Rocket.Orientation.UPRIGHT, false, false, false, true);
        require(play(new Conditions(intactWindow, 48, true)).contains("через служебный люк"), "Запасной путь к приводу");
        // Два запуска с одинаковым ключом должны дать одинаковый текст целиком.
        require(play(Conditions.fromSeed(10114)).equals(play(Conditions.fromSeed(10114))), "Ключ воспроизводит вывод");
    }

    // run позволяет проверить обработку команд и посмотреть, куда ушло сообщение об ошибке.
    private static void checksCommandLine() {
        var output = new ArrayList<String>();
        var errors = new ArrayList<String>();
        // output::add и errors::add сохраняют строки в списках. В рабочем запуске они ушли бы в консоль.
        require(Main.run(new String[] {"бурмалда"}, output::add, errors::add) == 2, "Ввод плохого ключа");
        require(output.isEmpty() && errors.get(0).contains("целым числом"), "Обработано unchecked-исключение");
        require(Main.run(new String[] {"1", "2"}, output::add, errors::add) == 2, "Лишний аргумент");
        require(Main.run(new String[] {"--help"}, output::add, errors::add) == 0, "Справка доступна");
        require(Main.run(new String[] {"--story"}, output::add, errors::add) == 0, "Базовый сценарий запускается");
    }

    // Собираем вывод запуска в одну строку, чтобы тесты могли сравнить результаты.
    private static String play(Conditions conditions) throws AirlockException {
        var lines = new ArrayList<String>();
        Scenario.play(conditions, lines::add);
        return String.join("\n", lines);
    }

    // У всех проверок одна форма. Если условие ложно, получаем AssertionError с названием проверки.
    private static void require(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
