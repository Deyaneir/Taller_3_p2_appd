package entidades;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class Servidor {
    private Modelo modelo = new Modelo();

    public void operar(int puerto) throws Exception {

        DatagramSocket socket = new DatagramSocket(puerto);
        System.out.println("Servidor corriendo en el puerto: " + puerto);

        while (true) {

            byte[] bufferE = new byte[124];
            DatagramPacket entrada = new DatagramPacket(bufferE, bufferE.length);
            socket.receive(entrada);

            String recibido = new String(entrada.getData(), 0, entrada.getLength());
            System.out.println("Recibido: " + recibido);

            String[] partes = recibido.trim().split(",");

            String mensaje = "";
            double respuesta = 0.0;

            // ✅ validar tamaño
            if (partes.length < 3) {
                mensaje = "Error: datos incompletos";
            } else {

                String operacion = partes[0];
                double n1 = 0;
                double n2 = 0;

                // ✅ validar números
                try {
                    n1 = Double.parseDouble(partes[1]);
                    n2 = Double.parseDouble(partes[2]);
                } catch (Exception e) {
                    mensaje = "Error: digite números válidos";
                }

                // solo si no hubo error
                if (mensaje.equals("")) {

                    if (operacion.equals("+")) {
                        respuesta = modelo.sumar(n1, n2);
                        mensaje = "Resultado: " + respuesta;

                    } else if (operacion.equals("-")) {
                        respuesta = modelo.restar(n1, n2);
                        mensaje = "Resultado: " + respuesta;

                    } else if (operacion.equals("*")) {
                        respuesta = modelo.mult(n1, n2);
                        mensaje = "Resultado: " + respuesta;

                    } else if (operacion.equals("/")) {

                        if (n2 == 0) {
                            mensaje = "Error: no dividir para 0";
                        } else {
                            respuesta = modelo.div(n1, n2);
                            mensaje = "Resultado: " + respuesta;
                        }

                    } else {
                        mensaje = "Error: signo inválido (+, -, *, /)";
                    }
                }
            }

            // enviar respuesta
            byte[] bufferS = mensaje.getBytes();
            DatagramPacket salida = new DatagramPacket(
                    bufferS,
                    bufferS.length,
                    entrada.getAddress(),
                    entrada.getPort()
            );

            socket.send(salida);
        }
    }
}