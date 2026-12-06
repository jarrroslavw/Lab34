// Пакет объединяет классы лабораторной. Остальные файлы программы тоже находятся в moonlab.
package moonlab;

// Random даёт ключ для случайного запуска. Consumer позволяет передать способ вывода строк.
import java.util.Random;
import java.util.function.Consumer;

// Точка входа. Читает команду пользователя и выбирает, какой сценарий запустить.
final class Main {
    // У Main есть только статические методы. Закрытый конструктор защищает от случайного new Main().
    private Main() {}

    // Java вызывает main первой. У метода сохраняем public static, чтобы работал запуск на Java 17.
    // В args лежат аргументы после имени JAR, например --story или 6.
    static void main(String[] args) {
        // Двойное двоеточие передаёт метод, который будет вызван позже.
        // System.out печатает обычные сообщения, System.err предназначен для ошибок.
        int status = run(args, System.out::println, System.err::println);
        // Ноль означает успешный запуск. При ошибке передаём операционной системе её код.
        if (status != 0) System.exit(status);
    }

    // run возвращает результат числом. В тестах можно вызвать его и проверить код возврата.
    static int run(String[] args, Consumer<String> tell, Consumer<String> warn) {
        // Сценарию достаточно одного аргумента. Пустой список тоже допустим.
        if (args.length > 1) {
            warn.accept("Укажи один аргумент или запусти без аргументов.");
            return 2;
        }
        if (args.length == 1 && args[0].equals("--help")) {
            // Тройные кавычки открывают текстовый блок. Переносы строк попадут в справку.
            tell.accept("""
                    java -jar moon-lab.jar --story   Сценарий по отрывку
                    java -jar moon-lab.jar 10114     Случайный сценарий с фиксированным ключом
                    java -jar moon-lab.jar           Новый случайный сценарий"""
            );
            return 0; // Показ справки завершает обработку команды.
        }

        Conditions conditions;
        // --story берёт заранее заданные повреждения и события из отрывка.
        if (args.length == 1 && args[0].equals("--story")) {
            tell.accept("Сценарий по отрывку · вариант 101,14");
            conditions = Conditions.fromStory();
        } else {
            long seed;
            try {
                // Запись условие ? значение1 : значение2 выбирает одно из двух значений.
                // Без аргумента берём случайный ключ. При наличии аргумента читаем его как целое число.
                seed = args.length == 0 ? new Random().nextLong() : Long.parseLong(args[0]);
            } catch (NumberFormatException error) {
                // Сюда попадём, если аргумент вроде «бурмалда» нельзя прочитать как long.
                warn.accept("Ключ должен быть целым числом типа long. Доступные варианты покажет --help.");
                return 2;
            }
            // %d в строке заменится числом seed. Напечатанный ключ можно ввести при следующем запуске.
            tell.accept("Ключ сценария %d".formatted(seed));
            conditions = Conditions.fromSeed(seed);
        }

        // Теперь исходные условия готовы. Обе ветки запускают историю одним вызовом play().
        try {
            Scenario.play(conditions, tell);
            return 0;
        } catch (AirlockException error) {
            // Запасной обработчик. Сработает, если со шлюзом не удалось продолжить сам сценарий.
            warn.accept(error.getMessage());
            return 1;
        }
    }
}
