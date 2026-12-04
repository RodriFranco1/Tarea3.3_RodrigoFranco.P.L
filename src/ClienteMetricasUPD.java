import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

// Cliente UDP de métricas. Envía comandos (TIME, RAM, PING) al servidory muestra la respuesta.
// Si no llega respuesta en 3 segundos, avisa del error

public class ClienteMetricasUPD {

    private static final String HOST = "127.0.0.1";
    private static final int PUERTO = 7070;
    private static final int TIMEOUT_MS = 3000;
    private static final int TAM_BUFFER = 1024;
    private static final List<String> COMANDOS = Arrays.asList("TIME", "RAM", "PING");

    public static void main(String[] args) throws IOException {
        InetAddress servidor = InetAddress.getByName(HOST);

        try (Scanner teclado = new Scanner(System.in);
             DatagramSocket socket = new DatagramSocket()) {

            socket.setSoTimeout(TIMEOUT_MS);

            System.out.println("Cliente UDP de métricas. Servidor: " + HOST + ":" + PUERTO);
            System.out.println("Comandos: TIME, RAM, PING, SALIR");

            while (teclado.hasNextLine()) {
                System.out.print("Comando> ");
                String entrada = teclado.nextLine().trim().toUpperCase();

                if (entrada.equals("SALIR")) {
                    break;
                }
                if (!COMANDOS.contains(entrada)) {
                    System.out.println("Comando no válido. Admitidos: TIME, RAM, PING, SALIR");
                    continue;
                }
                enviarYRecibir(socket, servidor, entrada);
            }
        }
        System.out.println("Cliente cerrado.");
    }

    // Envía el comando y espera la respuesta (máximo 3 segundos)
    private static void enviarYRecibir(DatagramSocket socket, InetAddress servidor, String comando) {
        try {
            byte[] datos = comando.getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(datos, datos.length, servidor, PUERTO));
            System.out.println("Petición enviada: " + comando);

            byte[] buffer = new byte[TAM_BUFFER];
            DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
            socket.receive(respuesta);

            String texto = new String(respuesta.getData(), 0, respuesta.getLength(),
                    StandardCharsets.UTF_8);
            System.out.println("Respuesta recibida: " + texto);

        } catch (SocketTimeoutException e) {
            System.out.println("Error: Paquete UDP perdido o servidor inalcanzable");
        } catch (IOException e) {
            System.out.println("Error de E/S: " + e.getMessage());
        }
    }
}

