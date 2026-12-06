package moonlab;

// Доктор Пилюлькин. Оказывает помощь своему пациенту, когда это требуется.
final class Doctor extends CrewMember {
    // Пациент — уже созданный объект Незнайки. Доктор работает с его текущим самочувствием.
    private final Cosmonaut patient;

    Doctor(String name, Cosmonaut patient) {
        super(name);
        this.patient = patient;
    }

    // recover() меняет состояние пациента при обмороке и сообщает врачу результат.
    @Override
    String act() {
        if (patient.recover()) {
            return "%s помог. %s пришёл в себя, хотя всё ещё был бледен.".formatted(name(), patient.name());
        }
        // В этой ветке у пациента состояние, при котором помощь не понадобилась.
        return "%s убедился, что его помощь не нужна.".formatted(name());
    }
}
