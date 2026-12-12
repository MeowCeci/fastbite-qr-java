/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodcourt;

import java.util.Scanner;
/**
 *
 * @author laure
 * En esta clase ira el proceso en el que el empleado actualizara el estado de los pedidos
 * Podra notificar al cliente como va su pedido.
 * Tambien el proceso que creara y guardara el historial de entregas y reporte de ventas diarias.
 */
public class Despachador {
    
    static final int MAX = 50;//Maximo de pedidos activos
    static final int SEGUNDOS_LIMITE_RETIRO = 120;   // 2 minutos
    
    // Cola de pedidos activos, aca se lleva un control de cantidad de pedidos
    static Pedido[] cola = new Pedido[MAX];
    static int cantidadCola = 0;
    
    //Historial de pedidos entregados
    static Pedido[] historial = new Pedido[MAX];// misma cantidad maxima
    static int cantidadHistorial = 0;// control de cuantos pedidos hay entregados
    
     // Arreglos  para saber qué productos se vendieron más
    static String[] nombresProductos = new String[100];
    static int[] unidadesVendidas = new int[100];
    static int cantidadProductosVendidos = 0;
    
    static Scanner sc = new Scanner(System.in);
    
    //Esta funcion se llama cuano se crea un pedido nuevo
    public static void recibirPedido(Pedido p) {
        if (cantidadCola < MAX) {
            cola[cantidadCola] = p;
            cantidadCola++;
            System.out.println("Pedido #" + p.getNumeroOrden() + " recibido en cola.");// se utilizan los getters de la clase Pedido
        } else {
            System.out.println("La cola está llena.");
        }
    }//Fin de función recibirPedido
    
    // Esta funcion busca un pedido por su número; devuelve la posición o -1
    public static int buscarPedido(int numero) {
        for (int i = 0; i < cantidadCola; i++) {
            if (cola[i].getNumeroOrden() == numero) {
                return i;
            }
        }
        return -1;
    }//Fin funcion buscarPedido
    
    // Esta funcion cuenta cuantos pedidos hay en un estado
    //Por ejemplo cuantos estan pendientes, cuantos entregados, etc
    public static int contarPorEstado(int estado) {
        int contador = 0;
        for (int i = 0; i < cantidadCola; i++) {
            if (cola[i].getEstado() == estado) {
                contador++;
            }
        }
        return contador;
    }//Fin Funcion contarPorEstado
    
    //Muestra los Pedidos Activos
    public static void mostrarCola() {
        System.out.println("\n===== COLA DE PEDIDOS ACTIVOS =====");
        if (cantidadCola == 0) {
            System.out.println("No hay pedidos activos.");
            return;
        }
        for (int i = 0; i < cantidadCola; i++) {
            Pedido p = cola[i];
            System.out.println("Orden #" + p.getNumeroOrden()
                    + " | " + p.getNombreCliente() // uso de getters de clase Pedido
                    + " | " + p.getNombreEstado()
                    + " | Espera: " + p.getSegundosEspera() + " seg");
        }
        System.out.println("En cola: " + contarPorEstado(1)
                + " | En preparación: " + contarPorEstado(2)
                + " | Listos: " + contarPorEstado(3));
    }//Fin Funcion Monstrar Cola
    
    //Esta funcion cambia al estado siguiente cada pedido y notifica al cliente de su estado
    public static void avanzarEstado(int numero) {
        int pos = buscarPedido(numero);
        if (pos == -1) {
            System.out.println("No existe un pedido activo con el número " + numero);
            return;
        }

        Pedido p = cola[pos];
        int nuevoEstado = p.getEstado() + 1;
        p.setEstado(nuevoEstado);

        if (nuevoEstado == 2) {
            System.out.println("Orden #" + numero + " ahora está EN PREPARACIÓN.");
        } else if (nuevoEstado == 3) {
            enviarNotificacion(p);// alerta automática al cliente
        } else if (nuevoEstado == 4) {
            pasarAlHistorial(p);
            retirarDeCola(pos);
            System.out.println("Orden #" + numero + " entregada. Guardada en el historial.");
        }
    }//fin de avanzarEstado
    
    //Simulador de alerta que le llegaria al cliente en su telefono
    //Usando los atributos de la clase Pedido que tienene los datos de la orden
    public static void enviarNotificacion(Pedido p) {
        System.out.print("\007");   // sonido de campana
        System.out.println();
        System.out.println("**************************************************");
        System.out.println("*   NOTIFICACIÓN AL CELULAR DEL CLIENTE          *");
        System.out.println("**************************************************");
        System.out.println("  Cliente: " + p.getNombreCliente());
        System.out.println("  Orden  : #" + p.getNumeroOrden());
        System.out.println("  >>> ¡TU PEDIDO ESTÁ LISTO! Pasa al mostrador <<<");
        System.out.println("  (Tardó " + p.getSegundosEspera() + " segundos en prepararse)");
        System.out.println("**************************************************");
    }// Fin de enviarNotificacion
    
    //Quita el pedido ya entregado de la cola usando su posicion
    public static void retirarDeCola(int posicion) {
        for (int i = posicion; i < cantidadCola - 1; i++) {
            cola[i] = cola[i + 1];
        }
        cola[cantidadCola - 1] = null;
        cantidadCola--;
    }//Fin de retirarCola
    
    //Guarda el pedido en el historial
     public static void pasarAlHistorial(Pedido p) {
        if (cantidadHistorial < MAX) {
            historial[cantidadHistorial] = p;
            cantidadHistorial++;
            registrarProductos(p);
        }
    }//fin de pasarAlHistorial
     
     //Suma cada unidad vendidad de un producto creando un total de vendidos por producto
      public static void registrarProductos(Pedido p) {
        for (int i = 0; i < p.getCantidadProductos(); i++) {
            int pos = buscarProducto(p.getProducto(i));
            if (pos == -1) {
                if (cantidadProductosVendidos < 100) {
                    nombresProductos[cantidadProductosVendidos] = p.getProducto(i);
                    unidadesVendidas[cantidadProductosVendidos] = p.getCantidad(i);
                    cantidadProductosVendidos++;
                }
            } else {
                unidadesVendidas[pos] += p.getCantidad(i);
            }
        }
      }//fin de registrarProductos
        
        //Busca un producto en la lista de vendidos
         public static int buscarProducto(String nombre) {
        for (int i = 0; i < cantidadProductosVendidos; i++) {
            if (nombresProductos[i].equalsIgnoreCase(nombre)) {
                return i;
            }
        }
        return -1;
    }//Fin de buscarProducto
         
         //Avisa de pedidos listos sin retirar
        public static void revisarPedidosSinRetirar() {
        boolean hayRetrasos = false;
        for (int i = 0; i < cantidadCola; i++) {
            Pedido p = cola[i];
            if (p.getEstado() == 3 && p.getSegundosListo() >= SEGUNDOS_LIMITE_RETIRO) {
                System.out.print("\007");
                System.out.println("(!) Recordatorio a " + p.getNombreCliente()
                        + ": tu orden #" + p.getNumeroOrden()
                        + " lleva " + p.getSegundosListo() + " seg lista. ¡Se enfría!");
                hayRetrasos = true;
            }
        }
        if (!hayRetrasos) {
            System.out.println("No hay pedidos listos esperando por mucho tiempo.");
        }
    }//fin de revisarPedidosSinRetirar
        
        //Hace la suma total de dinero de todos los pedidos entregados
        public static double calcularVentasTotales() {
        double suma = 0;
        for (int i = 0; i < cantidadHistorial; i++) {
            suma += historial[i].getTotal();
        }
        return suma;
    }//fin de calcularVentasTotales
        
        
        // Muestra el hsitorial de pedidos
        
        public static void mostrarHistorial() {
        System.out.println("\n===== HISTORIAL DE PEDIDOS ENTREGADOS =====");
        if (cantidadHistorial == 0) {
            System.out.println("Aún no se ha entregado ningún pedido.");
            return;
        }
        for (int i = 0; i < cantidadHistorial; i++) {
            Pedido p = historial[i];
            System.out.println("Orden #" + p.getNumeroOrden()
                    + " | " + p.getNombreCliente()
                    + " | Total: L " + p.getTotal());
        }
    }//fin de mostrarHistorial
        
        //Sirve para el reporte de ventas por dia
    public static void reporteVentasDiarias() {
        System.out.println("\n========== REPORTE DE VENTAS DIARIAS ==========");
        if (cantidadHistorial == 0) {
            System.out.println("No hay ventas registradas hoy.");
            return;
        }

        double total = calcularVentasTotales();
        double promedio = total / cantidadHistorial;

        System.out.println("Órdenes entregadas : " + cantidadHistorial);
        System.out.println("Ingreso total      : L " + Math.round(total * 100) / 100.0);
        System.out.println("Ticket promedio    : L " + Math.round(promedio * 100) / 100.0);

        System.out.println("\n--- Productos vendidos ---");
        int posMayor = 0;
        for (int i = 0; i < cantidadProductosVendidos; i++) {
            System.out.println(nombresProductos[i] + ": " + unidadesVendidas[i] + " unidades");
            if (unidadesVendidas[i] > unidadesVendidas[posMayor]) {
                posMayor = i;
            }
        }
        if (cantidadProductosVendidos > 0) {
            System.out.println("Producto más vendido: " + nombresProductos[posMayor]);
        }
        System.out.println("===============================================");
    }//fin de reporte de ventas del dia
    
    //Esta sirve para evitar errores por no ser un numero
    public static int leerEntero(String mensaje) {
        int numero = 0;
        boolean valido = false;
        while (!valido) {
            System.out.print(mensaje);
            String texto = sc.nextLine();
            try {
                numero = Integer.parseInt(texto);
                valido = true;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Escribe solo números.");
            }
        }
        return numero;
    }//fin de leerEntero
    
    //Este es el menu principal que usaria el empleado o despachador para crear, actualizar y reportar
    public static void iniciarPanel() {
        int opcion;
        do {
            System.out.println("\n===== PANEL DEL DESPACHADOR =====");
            System.out.println("1. Ver cola de pedidos activos");
            System.out.println("2. Avanzar estado de un pedido");
            System.out.println("3. Revisar pedidos sin retirar");
            System.out.println("4. Ver historial de entregados");
            System.out.println("5. Reporte de ventas diarias");
            System.out.println("0. Salir");
            opcion = leerEntero("Elige una opción: ");

            switch (opcion) {
                case 1:
                    mostrarCola();
                    break;
                case 2:
                    mostrarCola();
                    int numero = leerEntero("Número de orden a avanzar: ");
                    avanzarEstado(numero);
                    break;
                case 3:
                    revisarPedidosSinRetirar();
                    break;
                case 4:
                    mostrarHistorial();
                    break;
                case 5:
                    reporteVentasDiarias();
                    break;
                case 0:
                    System.out.println("Cerrando panel del despachador...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }// fin iniciarPanel
    
    
       
}//Fin de Clase
