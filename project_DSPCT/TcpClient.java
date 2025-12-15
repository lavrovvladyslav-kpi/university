import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

class TcpClient {
	private static final String HOST = "127.0.0.1";
	private static final int PORT = 9000;
	
	public static void main(String[] args) throws Exception {
		// отримуємо налаштування зі змінних оточення 
        String envHost = System.getenv("SERVER_HOST");
        String envPort = System.getenv("SERVER_PORT");
        String envCount = System.getenv("COLLATZ_COUNT");
        
		// якщо змінних немає (запуск без Docker), використовуємо дефолтні значення
        String host = (envHost != null) ? envHost : HOST;
        int port = (envPort != null) ? Integer.parseInt(envPort) : PORT;
        String countN = (envCount != null) ? envCount : "100000"; 

        System.out.println("Connecting to " + host + ":" + port);
		
        try {
            Thread.sleep(3000); // чекаємо 3 секунди
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
		Socket socket = new Socket(host, port);
		
		BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
		PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
		
		System.out.println("Sending N = " + countN);
        out.println(countN);
            
        String response = in.readLine();
        System.out.println("Server response (Average Steps): " + response);
		
		socket.close();
		System.out.println("Disconnected");
		
		
	}
}
