import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

//Servidor UDP de métricas de sistema y tiempo. Escucha en el puerto 7070 y responde a los comandos TIME, RAM y PING
// Cualquier otro comando da error
public class ServidorMetricasUDP {

    private static final int PUERTO = 7070;
    private static final int TAM_BUFFER = 1024;
    private static final long MB = 1024L * 1024L;

    public static void main(String[] args) {
        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("Servidor UDP de métricas escuchando en el puerto " + PUERTO);

            // El servidor permanece a la escucha de forma indefinida
            while (true) {
                try {
                    byte[] buffer = new byte[TAM_BUFFER];
                    DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
                    socket.receive(peticion);

                    String comando = new String(peticion.getData(), 0, peticion.getLength(),
                            StandardCharsets.UTF_8).trim().toUpperCase();

                    System.out.println("Petición de " + peticion.getAddress() + ":"
                            + peticion.getPort() + " -> " + comando);

                    String respuesta = procesarComando(comando);
                    byte[] datos = respuesta.getBytes(StandardCharsets.UTF_8);

                    // Respuesta a la IP y puerto de origen del remitente
                    DatagramPacket respuestaPaquete = new DatagramPacket(datos, datos.length,
                            peticion.getAddress(), peticion.getPort());
                    socket.send(respuestaPaquete);

                } catch (IOException e) {
                    // Un error puntual no debe detener el servidor
                    System.err.println("Error atendiendo una petición: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.err.println("No se pudo iniciar el servidor: " + e.getMessage());
        }
    }

    // Devuelve la respuesta correspondiente a un comando
    private static String procesarComando(String comando) {
        switch (comando) {
            case "TIME":
                return OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            case "RAM":
                return formatoRam();
            case "PING":
                return "PONG";
            default:
                return "ERROR: COMANDO_DESCONOCIDO";
        }
    }

    private static String formatoRam() {
        Runtime rt = Runtime.getRuntime();
        long libre = rt.freeMemory();
        long instalada = rt.totalMemory();
        return "RAM libre=" + (libre / MB) + " MB (" + libre + " bytes); "
                + "instalada=" + (instalada / MB) + " MB (" + instalada + " bytes)";
    }
}