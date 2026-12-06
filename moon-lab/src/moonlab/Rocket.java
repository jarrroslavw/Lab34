package moonlab;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Ракета, её шлюз, повреждения и скафандры, которые лежат в отсеке.
final class Rocket {
    // В этой истории для ракеты достаточно двух положений.
    enum Orientation { UPRIGHT, ON_SIDE }

    // record собирает все последствия одного взрыва. Java создаёт поля и методы чтения вроде driveBroken().
    record Damage(Orientation orientation, boolean tailLost, boolean mainEngineDamaged,
                  boolean portholeBroken, boolean driveBroken) {
        // Это компактный конструктор record. Проверяем аргумент orientation перед записью в поле.
        Damage {
            Objects.requireNonNull(orientation);
        }

        // Собираем описание из сохранённых данных. Оно уйдёт в консоль через Scenario.
        String describe() {
            // Стрелочный switch выбирает слово для положения и отдаёт его в переменную position.
            String position = switch (orientation) {
                case UPRIGHT -> "устояла";
                case ON_SIDE -> "лежит на боку";
            };
            // Каждый флаг выбирает одно из двух сообщений. formatted подставляет их в строку на места %s.
            return "Ракета %s. %s %s %s".formatted(position,
                    tailLost ? "Хвост оторван." : "Хвост цел.",
                    mainEngineDamaged ? "Основной двигатель повреждён." : "Основной двигатель цел.",
                    portholeBroken ? "Иллюминаторы разбиты." : "Иллюминаторы целы.");
        }
    }

    // Имя задаёт идентичность ракеты. Шлюз и список груза принадлежат конкретному экземпляру Rocket.
    private final String name;
    private final Airlock airlock;
    private final ArrayList<Spacesuit> stowedSuits;
    // До аварии ракета стоит вертикально, а все флаги повреждений имеют значение false.
    private Damage damage = new Damage(Orientation.UPRIGHT, false, false, false, false);

    Rocket(String name, List<Spacesuit> spacesuits) {
        this.name = Objects.requireNonNull(name);
        airlock = new Airlock(name);
        // Получаем собственный изменяемый список, чтобы потом выгрузить груз через clear().
        // List.copyOf требует заполненных элементов. Новый список содержит ссылки на эти скафандры.
        stowedSuits = new ArrayList<>(List.copyOf(spacesuits));
    }

    // Принимаем данные об аварии и передаём шлюзу информацию о его приводе.
    void sustain(Damage damage) {
        this.damage = Objects.requireNonNull(damage);
        if (damage.driveBroken()) airlock.damageDrive();
    }

    // Возвращаем именно шлюз этой ракеты. На него ссылаются оба пилота и инженер.
    Airlock airlock() {
        return airlock;
    }

    // Сценарий по этим данным описывает ракету, а инженер выбирает путь к приводу.
    Damage damage() {
        return damage;
    }

    // Выгрузка возможна при открытой двери. Исключение прерывает операцию до изменения списка.
    List<Spacesuit> unloadSpacesuits() throws AirlockException {
        if (airlock.isClosed()) throw new AirlockException("Скафандры остаются в отсеке, пока дверь закрыта.");
        var unloaded = List.copyOf(stowedSuits); // Сохраняем список того, что вынесли.
        stowedSuits.clear(); // Освобождаем отсек. Повторная выгрузка вернёт пустой список.
        return unloaded; // Сценарий получит эти скафандры и проверит каждый.
    }

    // В рамках лабораторной модель отличает ракеты друг от друга по имени.
    @Override
    public boolean equals(Object other) {
        return other instanceof Rocket rocket && name.equals(rocket.name);
    }

    // Тот же ключ, что в equals. Равные ракеты получают одинаковый хеш.
    @Override
    public int hashCode() {
        return name.hashCode();
    }

    // Текстовое представление показывает текущее положение и размер груза.
    @Override
    public String toString() {
        return "«%s», %s, скафандров в отсеке %d".formatted(name, damage.orientation(), stowedSuits.size());
    }
}
