## ¿Para qué sirve?
 
Es un programa básico de cliente-servidor con UDP para pedir métricas del sistema: la hora y la memoria RAM de la máquina donde corre el servidor. El servidor se queda abierto esperando peticiones y desde el cliente le vas mandando comandos.
 
## ¿Cómo está hecho?
 
* **Servidor** (`ServidorMetricasUDP.java`): escucha en el puerto `7070` sin parar. Cuando llega un paquete, mira qué comando es (`TIME`, `RAM` o `PING`) y le responde al cliente usando su IP y puerto de origen.
* **Cliente** (`ClienteMetricasUDP.java`): te deja escribir comandos por consola, los envía en un datagrama al servidor y espera la respuesta.
* **Detalles técnicos**:
  * El cliente tiene un timeout de 3 segundos (`setSoTimeout(3000)`). Si el servidor no responde o el paquete se pierde, muestra `Error: Paquete UDP perdido o servidor inalcanzable`.
  * El cliente valida los comandos antes de enviarlos, así que solo admite `TIME`, `RAM`, `PING` y `SALIR`.
  * Ambos programas cierran los sockets al terminar.
