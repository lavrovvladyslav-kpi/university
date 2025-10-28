import java.util.Locale;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong; // Імпортуємо AtomicLong

public class HW4 {
	// Метод для підрахунку кількості кроків за гіпотезою Коллатца
    public static int collatzSteps(long n) {
        int steps = 0;
        while (n != 1) {
            if (n % 2 == 0) {
                n /= 2; // Для парних n = n / 2
            } else {
                n = 3 * n + 1; // Для непарних n = 3n + 1
            }
            steps++;
        }
        return steps;
    }

    public static void main(String[] args) {
        int maxNumber = 10_000_000; // Верхня межа 
        int k = 16; // Кількість потоків вручну
        
        try {
            computeWithAtomics(k, maxNumber);
        } catch (InterruptedException | ExecutionException e) { 
            Thread.currentThread().interrupt(); // Відновлюємо статус переривання
            e.printStackTrace();
        }
    }

    public static void computeWithAtomics(int k, int maxNumber) throws InterruptedException, ExecutionException {
        ExecutorService pool = Executors.newFixedThreadPool(k); // Створюємо пул потоків
        
        // Атомарний лічильник для отримання наступного числа для обробки
        AtomicLong currentNumber = new AtomicLong(1); 
        // Атомарний лічильник для загальної суми кроків
        AtomicLong totalStepsAtomic = new AtomicLong(0); 

        long start = System.nanoTime(); // Початок заміру

        // Створюємо список Future для відстеження завершення завдань
        Future<?>[] futures = new Future<?>[k];

        for (int i = 0; i < k; i++) {
            futures[i] = pool.submit(() -> { // Додаємо завдання в пул
                long number;
                // Цикл продовжується, доки є числа для обробки
                while ((number = currentNumber.getAndIncrement()) <= maxNumber) {
                    int steps = collatzSteps(number);
                    if (steps >= 0) { // Додаємо кроки, тільки якщо обчислення коректне
                       totalStepsAtomic.addAndGet(steps); // Атомарно додаємо кроки до загальної суми
                    } else {
                        System.err.println("Помилка обчислення для числа: " + number);
                    }
                }
            });
        }

        pool.shutdown(); // Забороняємо додавати нові завдання
        
        // Чекаємо завершення всіх завдань
        for (Future<?> future : futures) {
            future.get(); // get() блокує до завершення завдання і може кинути ExecutionException
        }
        
        long end = System.nanoTime(); // Кінець заміру

        long totalSteps = totalStepsAtomic.get(); // Фінальна сума кроків
    	double averageSteps = (double) totalSteps / maxNumber; // Середня кількість кроків
		double millis = (end - start) / 1_000_000.0;

        System.out.printf(Locale.US,
                "Потоків: %d; Середня кількість кроків: %.5f; Час = %.3f мс%n",
                k, averageSteps, millis);
    }
}
