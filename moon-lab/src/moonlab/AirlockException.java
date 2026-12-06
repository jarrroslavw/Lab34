package moonlab;

import java.io.Serial;

// Проверяемое исключение для действий, которые заблокированы состоянием шлюза.
final class AirlockException extends Exception {
    // Идентификатор версии, который Java использует при сериализации класса исключения.
    @Serial
    private static final long serialVersionUID = 1L;

    // super передаёт исходное сообщение конструктору стандартного класса Exception.
    AirlockException(String message) {
        super(message);
    }

    // getMessage вызывается при обработке ошибки. Добавляем контекст шлюза к уже сохранённой причине.
    @Override
    public String getMessage() {
        return "Шлюз. " + super.getMessage();
    }
}
