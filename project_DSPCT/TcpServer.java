import java.io.*;
import java.net.*;
import java.util.Locale;

class TcpServer {
	private static final int PORT = 9000;
	private static final int threadCount = Runtime.getRuntime().availableProcessors(); 
	
	public static void main(String[] args) throws Exception{
		System.out.println("Server started...");
		
		ServerSocket serverSocker = new ServerSocket(PORT);
		System.out.println("Starting TCP server on port " + PORT);
			
		Socket clientSocker = serverSocker.accept();
		BufferedReader in = 
				new BufferedReader(new InputStreamReader(clientSocker.getInputStream()));
		
		PrintWriter out = new PrintWriter(clientSocker.getOutputStream(), true);
		
		String line;
		// цикл читання повідомлень від клієнта
		while ((line = in.readLine()) != null) {
			System.out.println("Received from client: " + line);
			
			try {
                // парсимо число N, яке надіслав клієнт
                int maxNumber = Integer.parseInt(line);
                
                // викликаємо логіку обчислення
                double avgResult = compute(maxNumber);
                
                // відправляємо результат назад
                String response = String.format(Locale.US, "%.5f", avgResult);
                out.println(response);
                
            } catch (NumberFormatException e) {
                out.println("Error: Please send a valid integer.");
            }
		}
		
		System.out.println("Client Disconnected");	
		serverSocker.close();
	}
	
	// метод для підрахунку кількості кроків за гіпотезою Колатца
	public static int collatzSteps(long n) {
		int steps = 0;
		while (n != 1) {
			if (n % 2 == 0) {
				n /= 2; // для парних n = n / 2
			} else {
				n = 3 * n + 1; // для непарних n = 3n + 1
			}
			steps++;
		}
		return steps;
	}
	
	public static double compute(int maxNumber) throws InterruptedException {
		int k = threadCount;
		Thread[] threads = new Thread[k]; // масив потоків
		long[] results = new long[k];     // масив результатів
    	int stepsPerThread = maxNumber / k; // кількість чисел на один потік

    	for (int i = 0; i < k; i++) {
    		int index = i;
    		int from = i * stepsPerThread + 1;
    		int to = (i == k - 1) ? maxNumber : (i + 1) * stepsPerThread;

    		threads[i] = new Thread(() -> {
    			long localSum = 0;
    			for (int n = from; n <= to; n++) {
    				localSum += collatzSteps(n);
    			}
    			results[index] = localSum;
    		});
    		threads[i].start(); // запускаємо поточний потік на виконання
    	}

    	for (Thread t : threads) {
    		t.join(); // очікуємо завершення всіх потоків
    	}

    	long totalSteps = 0;
    	for (long r : results) {
    		totalSteps += r;
    	}

    	return (double) totalSteps / maxNumber; // середня кількість кроків
	}	
}