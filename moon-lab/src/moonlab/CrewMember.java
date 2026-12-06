package moonlab;

import java.util.Objects;

// Общий класс персонажей. Хранит имя и оставляет действие act() конкретным ролям.
abstract class CrewMember {
    // У каждого персонажа своё имя. final защищает эту метку от переприсваивания.
    private final String name;

    // Конструктор части CrewMember вызывается через super(name) из конструктора каждой роли.
    CrewMember(String name) {
        this.name = Objects.requireNonNull(name);
    }

    // Метод даёт прочитать имя. final закрепляет одинаковый способ чтения для всех персонажей.
    final String name() {
        return name;
    }

    // abstract требует, чтобы конкретный наследник определил действие. Например, у инженера это ремонт.
    // Возвращаемая строка описывает результат, а throws позволяет пилоту сообщить об отказе шлюза.
    abstract String act() throws AirlockException;

    // Персонажа определяют его роль (класс) и имя. Поля конкретной роли описывают текущее состояние.
    @Override
    public final boolean equals(Object other) {
        // && проверяет условия по очереди. После instanceof доступна переменная member.
        return other instanceof CrewMember member
                && getClass() == member.getClass()
                && name.equals(member.name);
    }

    // Хеш опирается на те же признаки, что и equals. Так коллекции найдут равного персонажа.
    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), name);
    }

    // Формируем строку из имени и названия роли. %s обозначает место для строки.
    @Override
    public final String toString() {
        return "%s (%s)".formatted(name, getClass().getSimpleName());
    }
}
