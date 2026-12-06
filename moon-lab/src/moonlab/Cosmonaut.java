package moonlab;

// Незнайка как участник сценария. Хранит своё самочувствие и умеет прийти в себя.
final class Cosmonaut extends CrewMember {
    // WELL — в порядке, SAD — загрустил, FAINTED — обморок, RECOVERED — пришёл в себя.
    enum Health { WELL, SAD, FAINTED, RECOVERED }

    // Условие обморока задаётся при создании. Самочувствие меняется уже во время истории.
    private final boolean willFaint;
    private Health health = Health.WELL;

    Cosmonaut(String name, boolean willFaint) {
        super(name);
        this.willFaint = willFaint;
    }

    // Реакция на прощание. Выбранная ветка меняет поле health и подбирает сообщение для консоли.
    @Override
    String act() {
        if (willFaint) {
            health = Health.FAINTED;
            return "%s вспомнил о солнышке и потерял сознание.".formatted(name());
        }
        health = Health.SAD;
        return "%s загрустил, вспомнив о солнышке, но остался на ногах.".formatted(name());
    }

    // Успешная помощь возможна у потерявшего сознание пациента.
    boolean recover() {
        if (health != Health.FAINTED) return false; // false сообщает врачу, что восстановление не потребовалось.
        health = Health.RECOVERED;
        return true;
    }

    // Через этот метод тесты смотрят, какое состояние получилось после действий.
    Health health() {
        return health;
    }
}
