package moonlab;

// Участник расчёта траектории. Знайка и профессор создаются из этого класса.
final class Navigator extends CrewMember {
    // У каждого навигатора собственная отметка о завершении расчёта.
    private boolean calculated;

    Navigator(String name) {
        super(name); // Имя хранится в общей части CrewMember.
    }

    // @Override сообщает, что это реализация метода из CrewMember.
    @Override
    String act() {
        // При повторном вызове герой сообщает о перепроверке уже готового расчёта.
        if (calculated) return "%s перепроверил траекторию.".formatted(name());
        calculated = true;
        return "%s закончил свою часть расчёта траектории.".formatted(name());
    }
}
