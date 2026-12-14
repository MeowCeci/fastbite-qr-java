/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodcourt;

import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

/**
 * Modulo del cliente y caja para FastBiteQR
 * Aqui se maneja el menu en matriz, la toma de pedidos, calculo de factura,
 * codigos QR, consulta del turno y los archivos HTML que se abren en el navegador.
 * @author karla
 */
public class ModuloCliente {

    // constantes para cobros y limite de ordenes
    static final double ISV = 0.15;
    static final double MINIMO_DESC = 400.00;
    static final double PORC_DESC = 0.10;
    static final int MAX_QR = 50;

    // matriz bidimensional con el menu del kiosko
    // [fila][0]=codigo, [1]=nombre del combo, [2]=categoria, [3]=precio, [4]=tiempo en min
    static String[][] menuKiosco = {
        {"C01", "Combo Hamburguesa Clasica + Papas + Refresco", "Hamburguesas", "145.00", "8"},
        {"C02", "Combo Pollo Crispy (3 piezas) + Ensalada + Soda", "Pollo", "165.00", "10"},
        {"C03", "Combo Tacos Birria (3 unidades) + Consome", "Mexicana", "155.00", "9"},
        {"C04", "Combo Hot Dog Especial + Papas Fritas + Te Frio", "Rapida", "120.00", "6"},
        {"C05", "Combo Alitas BBQ (8 piezas) + Aderezo + Refresco", "Pollo", "185.00", "12"},
        {"C06", "Combo Wrap de Pollo a la Plancha + Jugo Natural", "Saludable", "135.00", "7"},
        {"C07", "Combo Pizza Personal Pepperoni + Pan de Ajo + Soda", "Italiana", "175.00", "11"},
        {"C08", "Combo Nachos Supremos + Bebida Grande", "Snacks", "130.00", "5"}
    };

    // arreglos paralelos para guardar el codigo QR y los datos de factura de cada orden
    static int[] ordenesQR = new int[MAX_QR];
    static String[] tokensQR = new String[MAX_QR];
    static double[] subtotalesQR = new double[MAX_QR];
    static double[] descuentosQR = new double[MAX_QR];
    static double[] impuestosQR = new double[MAX_QR];
    static int[] tiemposQR = new int[MAX_QR];
    static int totalRegistrosQR = 0;

    static int numeroActual = 100; // empieza desde la orden 101
    static Scanner scan = new Scanner(System.in);
    static Random rd = new Random();

    // lee un entero usando try catch para que no se cierre el programa si meten letras
    public static int pedirEntero(String textoMensaje) {
        int valor = 0;
        boolean correcto = false;

        while (!correcto) {
            System.out.print(textoMensaje);
            String entrada = scan.nextLine().trim();
            try {
                valor = Integer.parseInt(entrada);
                correcto = true;
            } catch (NumberFormatException e) {
                System.out.println("Error: solo se permiten numeros enteros, intente de nuevo.");
            }
        }
        return valor;
    } // fin pedirEntero

    // carga 2 ordenes de prueba al iniciar para poder probar consulta y despacho de una vez
    public static void cargarDatosPrueba() {
        double sub1 = 145.00 * 2;
        double isv1 = sub1 * ISV;
        double total1 = Math.round((sub1 + isv1) * 100.0) / 100.0;
        numeroActual++;
        Pedido p1 = new Pedido(numeroActual, "Carlos Mendoza", total1);
        p1.agregarProducto(menuKiosco[0][1], 2);
        Despachador.recibirPedido(p1);
        guardarInfoQR(numeroActual, "FB-" + numeroActual + "-4821", sub1, 0.0, isv1, 10);

        double sub2 = 155.00 + 120.00;
        double isv2 = sub2 * ISV;
        double total2 = Math.round((sub2 + isv2) * 100.0) / 100.0;
        numeroActual++;
        Pedido p2 = new Pedido(numeroActual, "Andrea Lopez", total2);
        p2.agregarProducto(menuKiosco[2][1], 1);
        p2.agregarProducto(menuKiosco[3][1], 1);
        Despachador.recibirPedido(p2);
        guardarInfoQR(numeroActual, "FB-" + numeroActual + "-7390", sub2, 0.0, isv2, 12);
    } // fin cargarDatosPrueba

    // guarda los datos de la orden en los arreglos del QR
    public static void guardarInfoQR(int numOrden, String codigo, double sub, double desc, double isv, int tiempo) {
        if (totalRegistrosQR < MAX_QR) {
            ordenesQR[totalRegistrosQR] = numOrden;
            tokensQR[totalRegistrosQR] = codigo;
            subtotalesQR[totalRegistrosQR] = sub;
            descuentosQR[totalRegistrosQR] = desc;
            impuestosQR[totalRegistrosQR] = isv;
            tiemposQR[totalRegistrosQR] = tiempo;
            totalRegistrosQR++;
        }
    } // fin guardarInfoQR

    // recorre la matriz menuKiosco y muestra todos los combos
    public static void mostrarMenu() {
        System.out.println("\n---------------------------------------------------------------------------------------------------");
        System.out.println("                              MENU DIGITAL - FASTBITE FOOD COURT                                   ");
        System.out.println("---------------------------------------------------------------------------------------------------");
        System.out.printf("%-4s | %-6s | %-48s | %-12s | %-9s | %-7s\n",
                "#", "COD", "DESCRIPCION DEL COMBO", "CATEGORIA", "PRECIO", "TIEMPO");
        System.out.println("---------------------------------------------------------------------------------------------------");

        for (int i = 0; i < menuKiosco.length; i++) {
            System.out.printf("%-4d | %-6s | %-48s | %-12s | L.%-7s | %s min\n",
                    (i + 1),
                    menuKiosco[i][0],
                    menuKiosco[i][1],
                    menuKiosco[i][2],
                    menuKiosco[i][3],
                    menuKiosco[i][4]);
        } // fin for menu
        System.out.println("---------------------------------------------------------------------------------------------------");
        System.out.println("Nota: compras mayores o iguales a L. 400.00 tienen 10% de descuento.");
    } // fin mostrarMenu

    // ordena el menu de menor a mayor precio usando ordenamiento burbuja
    public static void mostrarMenuOrdenadoPrecio() {
        int dimension = menuKiosco.length;
        int[] posiciones = new int[dimension];
        double[] precios = new double[dimension];

        for (int i = 0; i < dimension; i++) {
            posiciones[i] = i;
            precios[i] = Double.parseDouble(menuKiosco[i][3]);
        }

        // ordenamiento burbuja visto en clase
        for (int i = 0; i < dimension - 1; i++) {
            for (int j = 0; j < dimension - 1 - i; j++) {
                if (precios[j] > precios[j + 1]) {
                    double tempPrecio = precios[j];
                    precios[j] = precios[j + 1];
                    precios[j + 1] = tempPrecio;

                    int tempPos = posiciones[j];
                    posiciones[j] = posiciones[j + 1];
                    posiciones[j + 1] = tempPos;
                }
            }
        } // fin burbuja

        System.out.println("\n-----------------------------------------------------------------------------------");
        System.out.println("                 MENU ORDENADO DE MENOR A MAYOR PRECIO                             ");
        System.out.println("-----------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-48s | %-10s | %-7s\n", "COD", "COMBO", "PRECIO", "TIEMPO");
        System.out.println("-----------------------------------------------------------------------------------");

        for (int i = 0; i < dimension; i++) {
            int pos = posiciones[i];
            System.out.printf("%-6s | %-48s | L.%-8s | %s min\n",
                    menuKiosco[pos][0],
                    menuKiosco[pos][1],
                    menuKiosco[pos][3],
                    menuKiosco[pos][4]);
        }
        System.out.println("-----------------------------------------------------------------------------------");
    } // fin mostrarMenuOrdenadoPrecio

    // toma el pedido del cliente, calcula la factura y lo manda a Despachador
    public static void tomarPedido() {
        if (Despachador.cantidadCola >= Despachador.MAX) {
            System.out.println("La cola de pedidos esta llena en este momento, intente mas tarde.");
            return;
        }

        System.out.println("\n-----------------------------------------");
        System.out.println("         NUEVO PEDIDO EN CAJA            ");
        System.out.println("-----------------------------------------");
        System.out.print("Ingrese el nombre del cliente: ");
        String cliente = scan.nextLine().trim();

        if (cliente.isEmpty()) {
            cliente = "Cliente General";
        }

        // arreglos temporales para guardar los combos que pide el cliente (max 10 como pide Pedido.java)
        String[] combosPedidos = new String[10];
        int[] cantidadesPedidas = new int[10];
        int cantItems = 0;

        double subtotal = 0.0;
        int tiempoAprox = 0;
        int respuesta = 1;

        do {
            mostrarMenu();
            int opcionCombo = pedirEntero("Elija el numero de combo (1 al " + menuKiosco.length + "): ");

            if (opcionCombo >= 1 && opcionCombo <= menuKiosco.length) {
                int fila = opcionCombo - 1;
                int cantidad = pedirEntero("Cuantas unidades desea de este combo?: ");

                if (cantidad > 0 && cantidad <= 20) {
                    double precio = Double.parseDouble(menuKiosco[fila][3]);
                    int minutos = Integer.parseInt(menuKiosco[fila][4]);
                    double monto = precio * cantidad;

                    combosPedidos[cantItems] = menuKiosco[fila][1];
                    cantidadesPedidas[cantItems] = cantidad;
                    cantItems++;

                    subtotal += monto;
                    if (minutos > tiempoAprox) {
                        tiempoAprox = minutos;
                    }
                    if (cantidad > 1) {
                        tiempoAprox += 2;
                    }

                    System.out.printf(Locale.US, "Agregado: %dx %s (L. %.2f) \n",
                            cantidad, menuKiosco[fila][1], monto);
                } else {
                    System.out.println("La cantidad debe ser entre 1 y 20 unidades.");
                }
            } else {
                System.out.println("Ese numero de combo no existe.");
            }

            if (cantItems >= 10) {
                System.out.println("Se llego al maximo de 10 productos por orden.");
                respuesta = 0;
            } else {
                respuesta = pedirEntero("Desea agregar otro combo? (1 = si, 0 = no): ");
            }

        } while (respuesta == 1);

        if (cantItems == 0) {
            System.out.println("No se agrego ningun combo, pedido cancelado.");
            return;
        }

        // calculos de descuento, ISV y total
        double descuento = 0.0;
        if (subtotal >= MINIMO_DESC) {
            descuento = subtotal * PORC_DESC;
            System.out.println("Se aplico un 10% de descuento por compra mayor o igual a L. 400.00");
        }

        double subtotalNeto = subtotal - descuento;
        double impuesto = subtotalNeto * ISV;
        double totalConISV = Math.round((subtotalNeto + impuesto) * 100.0) / 100.0;

        // numero correlativo y codigo QR con 4 digitos aleatorios
        numeroActual++;
        int pin = 1000 + rd.nextInt(9000);
        String codigoQR = "FB-" + numeroActual + "-" + pin;

        // conexion con las clases Pedido y Despachador de Laurel
        Pedido p = new Pedido(numeroActual, cliente, totalConISV);
        for (int i = 0; i < cantItems; i++) {
            p.agregarProducto(combosPedidos[i], cantidadesPedidas[i]);
        }
        Despachador.recibirPedido(p);

        guardarInfoQR(numeroActual, codigoQR, subtotal, descuento, impuesto, tiempoAprox);

        // imprimir resumen de la factura en consola
        System.out.println("\n---------------------------------------------------------");
        System.out.println("                  FACTURA Y TICKET QR                    ");
        System.out.println("---------------------------------------------------------");
        System.out.printf("Orden #: %d   |   Codigo QR: %s \n", numeroActual, codigoQR);
        System.out.printf("Cliente: %s \n", cliente);
        System.out.println("---------------------------------------------------------");
        for (int i = 0; i < p.getCantidadProductos(); i++) {
            System.out.printf(" - %dx %s \n", p.getCantidad(i), p.getProducto(i));
        }
        System.out.println("---------------------------------------------------------");
        System.out.printf(Locale.US, "Subtotal:        L. %8.2f \n", subtotal);
        System.out.printf(Locale.US, "Descuento (10%%): L. %8.2f \n", descuento);
        System.out.printf(Locale.US, "ISV (15%%):       L. %8.2f \n", impuesto);
        System.out.printf(Locale.US, "TOTAL A PAGAR:   L. %8.2f \n", totalConISV);
        System.out.printf("Tiempo aprox:    %d minutos \n", tiempoAprox);
        System.out.println("---------------------------------------------------------");
        System.out.println("Puede pasar a sentarse al Food Court mientras se prepara su orden.");

        // crea el ticket HTML con el QR y lo abre en el navegador
        crearTicketHTML(p, codigoQR, subtotal, descuento, impuesto, tiempoAprox);
    } // fin tomarPedido

    // busca un pedido primero en la cola activa y si no esta, en el historial
    public static Pedido buscarPedidoTotal(int numOrden) {
        int pos = Despachador.buscarPedido(numOrden);
        if (pos != -1) {
            return Despachador.cola[pos];
        }

        for (int i = 0; i < Despachador.cantidadHistorial; i++) {
            if (Despachador.historial[i].getNumeroOrden() == numOrden) {
                return Despachador.historial[i];
            }
        }
        return null;
    } // fin buscarPedidoTotal

    // permite al cliente revisar el estado de su orden usando su codigo QR o numero de orden
    public static void consultarTurnoQR() {
        System.out.println("\n-----------------------------------------");
        System.out.println("      CONSULTA DE TURNO POR QR           ");
        System.out.println("-----------------------------------------");

        if (totalRegistrosQR == 0) {
            System.out.println("Todavia no hay ordenes registradas.");
            return;
        }

        System.out.println("Ordenes registradas hoy:");
        for (int i = 0; i < totalRegistrosQR; i++) {
            System.out.printf(" * Orden #%d -> QR: %s \n", ordenesQR[i], tokensQR[i]);
        }

        System.out.print("\nIngrese su codigo QR (ej. FB-101-4821) o numero de orden: ");
        String datoBuscado = scan.nextLine().trim();

        int indice = -1;
        for (int i = 0; i < totalRegistrosQR; i++) {
            if (tokensQR[i].equalsIgnoreCase(datoBuscado) || String.valueOf(ordenesQR[i]).equals(datoBuscado)) {
                indice = i;
                break;
            }
        }

        if (indice == -1) {
            System.out.println("No se encontro ninguna orden con ese codigo.");
            return;
        }

        Pedido p = buscarPedidoTotal(ordenesQR[indice]);
        if (p == null) {
            System.out.println("No se encontro la orden en el sistema de despacho.");
            return;
        }

        System.out.println("\n---------------------------------------------------------");
        System.out.println("            ESTADO ACTUAL DE SU PEDIDO                   ");
        System.out.println("---------------------------------------------------------");
        System.out.println("Orden #  : " + p.getNumeroOrden());
        System.out.println("Codigo QR: " + tokensQR[indice]);
        System.out.println("Cliente  : " + p.getNombreCliente());
        System.out.println("Estado   : " + textoEstadoSinAcentos(p.getEstado()));
        System.out.println("Espera   : " + p.getSegundosEspera() + " segundos");

        switch (p.getEstado()) {
            case 1:
                System.out.println("Su orden esta en cola, puede seguir esperando en su mesa.");
                break;
            case 2:
                System.out.println("Cocina esta preparando su pedido en este momento.");
                break;
            case 3:
                System.out.print("\007");
                System.out.println("AVISO: SU PEDIDO YA ESTA LISTO! Pase a recogerlo al mostrador.");
                System.out.println("Tiempo listo sin retirar: " + p.getSegundosListo() + " segundos.");
                break;
            default:
                System.out.println("Esta orden ya fue entregada. Gracias por su compra.");
                break;
        }
        System.out.println("---------------------------------------------------------");

        // vuelve a generar el archivo HTML para mostrar el estado actualizado
        crearTicketHTML(p, tokensQR[indice], subtotalesQR[indice],
                descuentosQR[indice], impuestosQR[indice], tiemposQR[indice]);
    } // fin consultarTurnoQR

    // devuelve el texto del estado sin tildes para que se vea bien en consola Windows
    public static String textoEstadoSinAcentos(int estado) {
        if (estado == 1) {
            return "En Cola / Recibido";
        } else if (estado == 2) {
            return "En Preparacion";
        } else if (estado == 3) {
            return "Listo para Retirar!";
        } else {
            return "Entregado";
        }
    } // fin textoEstadoSinAcentos

    // genera un archivo HTML que simula la pantalla del celular con el QR de la orden
    public static void crearTicketHTML(Pedido p, String codigoQR, double sub, double desc, double isv, int tiempo) {
        String archivo = "Ticket_Orden_QR.html";
        String colorEstado;
        String mensajeEstado;

        if (p.getEstado() == 1) {
            colorEstado = "#d97706";
            mensajeEstado = "Pedido recibido. Puede esperar en cualquier mesa del Food Court.";
        } else if (p.getEstado() == 2) {
            colorEstado = "#ea580c";
            mensajeEstado = "Su comida se esta preparando en cocina.";
        } else if (p.getEstado() == 3) {
            colorEstado = "#16a34a";
            mensajeEstado = "SU PEDIDO ESTA LISTO! Pase al mostrador con su numero de orden.";
        } else {
            colorEstado = "#2563eb";
            mensajeEstado = "Pedido entregado. Gracias por comprar en FastBite.";
        }

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String fecha = LocalDateTime.now().format(formato);

        // se usa try catch porque FileWriter lanza IOException si falla al guardar
        try (PrintWriter out = new PrintWriter(new FileWriter(archivo))) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang='es'><head><meta charset='UTF-8'>");
            out.println("<title>FastBite QR - Orden #" + p.getNumeroOrden() + "</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; background: #eef2f7; display: flex; justify-content: center; padding: 25px; }");
            out.println(".tarjeta { background: #ffffff; width: 380px; border-radius: 18px; box-shadow: 0 8px 20px rgba(0,0,0,0.12); overflow: hidden; border: 3px solid #222; }");
            out.println(".encabezado { background: #a60f1b; color: white; text-align: center; padding: 16px; }");
            out.println(".estado { background: " + colorEstado + "; color: white; text-align: center; padding: 12px; font-weight: bold; }");
            out.println(".zona-qr { text-align: center; padding: 18px; background: #fafafa; border-bottom: 2px dashed #ccc; }");
            out.println(".detalle { padding: 18px; font-size: 14px; color: #333; }");
            out.println(".totales { border-top: 1px solid #ddd; padding-top: 10px; margin-top: 10px; }");
            out.println(".pie { text-align: center; font-size: 11px; color: #666; padding: 10px; background: #f5f5f5; }");
            out.println("</style></head><body>");
            out.println("<div class='tarjeta'>");
            out.println("  <div class='encabezado'><h2 style='margin:0;'>FASTBITE QR</h2><p style='margin:4px 0 0;'>Seguimiento de Orden - Food Court</p></div>");
            out.println("  <div class='estado'>" + textoEstadoSinAcentos(p.getEstado()).toUpperCase() + "<br><span style='font-size:12px; font-weight:normal;'>" + mensajeEstado + "</span></div>");
            out.println("  <div class='zona-qr'>");
            out.println("    <h1 style='margin:0;'>ORDEN #" + p.getNumeroOrden() + "</h1>");
            out.println("    <p>Codigo QR: <strong>" + codigoQR + "</strong></p>");
            out.println("    <img src='https://api.qrserver.com/v1/create-qr-code/?size=160x160&data=" + codigoQR + "' alt='QR Orden'>");
            out.println("  </div>");
            out.println("  <div class='detalle'>");
            out.println("    <p><strong>Cliente:</strong> " + p.getNombreCliente() + "</p>");
            out.println("    <p><strong>Detalle del pedido:</strong></p><ul>");
            for (int i = 0; i < p.getCantidadProductos(); i++) {
                out.println("      <li>" + p.getCantidad(i) + "x " + p.getProducto(i) + "</li>");
            }
            out.println("    </ul>");
            out.println("    <div class='totales'>");
            out.println("      <p>Subtotal: L. " + String.format(Locale.US, "%.2f", sub) + "</p>");
            out.println("      <p>Descuento: L. " + String.format(Locale.US, "%.2f", desc) + "</p>");
            out.println("      <p>ISV (15%): L. " + String.format(Locale.US, "%.2f", isv) + "</p>");
            out.println("      <p><strong>Total Pagado: L. " + String.format(Locale.US, "%.2f", p.getTotal()) + "</strong></p>");
            out.println("    </div>");
            out.println("  </div>");
            out.println("  <div class='pie'>Hora: " + fecha + " | Tiempo estimado: " + tiempo + " min</div>");
            out.println("</div></body></html>");

            System.out.println("Ticket guardado en: " + archivo);
            abrirEnNavegador(archivo);
        } catch (IOException e) {
            System.out.println("Error al guardar el ticket HTML: " + e.getMessage());
        }
    } // fin crearTicketHTML

    // exporta un reporte HTML con las ordenes activas y el ranking de productos vendidos
    public static void crearReporteVentasHTML() {
        String archivo = "Reporte_Ventas_FastBite.html";
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String fecha = LocalDateTime.now().format(formato);

        // copiamos los productos vendidos de Despachador para ordenarlos con burbuja
        int totalProd = Despachador.cantidadProductosVendidos;
        String[] nombres = new String[totalProd];
        int[] unidades = new int[totalProd];

        for (int i = 0; i < totalProd; i++) {
            nombres[i] = Despachador.nombresProductos[i];
            unidades[i] = Despachador.unidadesVendidas[i];
        }

        // ordenamiento burbuja de mayor a menor cantidad vendida
        for (int i = 0; i < totalProd - 1; i++) {
            for (int j = 0; j < totalProd - 1 - i; j++) {
                if (unidades[j] < unidades[j + 1]) {
                    int tempU = unidades[j];
                    unidades[j] = unidades[j + 1];
                    unidades[j + 1] = tempU;

                    String tempN = nombres[j];
                    nombres[j] = nombres[j + 1];
                    nombres[j + 1] = tempN;
                }
            }
        }

        double totalEntregado = Despachador.calcularVentasTotales();
        double totalCola = 0.0;
        for (int i = 0; i < Despachador.cantidadCola; i++) {
            totalCola += Despachador.cola[i].getTotal();
        }

        try (PrintWriter out = new PrintWriter(new FileWriter(archivo))) {
            out.println("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'>");
            out.println("<title>Reporte de Ventas - FastBite QR</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 35px auto; max-width: 900px; background: #f8fafc; color: #222; }");
            out.println("h1 { color: #a60f1b; border-bottom: 3px solid #a60f1b; padding-bottom: 8px; }");
            out.println(".resumen { display: flex; gap: 15px; margin: 20px 0; }");
            out.println(".caja { flex: 1; background: white; padding: 15px; border-radius: 8px; border-left: 5px solid #a60f1b; box-shadow: 0 2px 5px rgba(0,0,0,0.08); }");
            out.println("table { width: 100%; border-collapse: collapse; background: white; margin-top: 12px; }");
            out.println("th { background: #a60f1b; color: white; padding: 10px; text-align: left; }");
            out.println("td { padding: 10px; border-bottom: 1px solid #ddd; }");
            out.println("</style></head><body>");
            out.println("<h1>Reporte de Operaciones y Ventas - FastBite QR</h1>");
            out.println("<p><strong>Fecha:</strong> " + fecha + " | <strong>Grupo 2:</strong> Karla Alejandro y Laurel Cerrato</p>");
            out.println("<div class='resumen'>");
            out.println("  <div class='caja'>Ordenes en Cola<br><strong>" + Despachador.cantidadCola + "</strong></div>");
            out.println("  <div class='caja'>Ordenes Entregadas<br><strong>" + Despachador.cantidadHistorial + "</strong></div>");
            out.println("  <div class='caja'>Ventas Entregadas<br><strong>L. " + String.format(Locale.US, "%.2f", totalEntregado) + "</strong></div>");
            out.println("  <div class='caja'>Ventas en Cola<br><strong>L. " + String.format(Locale.US, "%.2f", totalCola) + "</strong></div>");
            out.println("</div>");

            out.println("<h2>1. Pedidos Activos en Cocina</h2>");
            if (Despachador.cantidadCola == 0) {
                out.println("<p>No hay pedidos activos en este momento.</p>");
            } else {
                out.println("<table><tr><th>Orden #</th><th>Cliente</th><th>Estado</th><th>Espera</th><th>Total</th></tr>");
                for (int i = 0; i < Despachador.cantidadCola; i++) {
                    Pedido p = Despachador.cola[i];
                    out.println("<tr><td>#" + p.getNumeroOrden() + "</td><td>" + p.getNombreCliente() + "</td><td>"
                            + textoEstadoSinAcentos(p.getEstado()) + "</td><td>" + p.getSegundosEspera()
                            + " seg</td><td>L. " + String.format(Locale.US, "%.2f", p.getTotal()) + "</td></tr>");
                }
                out.println("</table>");
            }

            out.println("<h2>2. Combos Mas Vendidos (Ordenamiento Burbuja)</h2>");
            if (totalProd == 0) {
                out.println("<p>Todavia no hay ordenes entregadas en el Panel del Despachador.</p>");
            } else {
                out.println("<table><tr><th>Puesto</th><th>Combo</th><th>Unidades</th></tr>");
                for (int i = 0; i < totalProd; i++) {
                    out.println("<tr><td>#" + (i + 1) + "</td><td>" + nombres[i] + "</td><td>" + unidades[i] + "</td></tr>");
                }
                out.println("</table>");
            }

            out.println("</body></html>");
            System.out.println("Reporte guardado en: " + archivo);
            abrirEnNavegador(archivo);
        } catch (IOException e) {
            System.out.println("Error al crear el reporte HTML: " + e.getMessage());
        }
    } // fin crearReporteVentasHTML

    // abre cualquier archivo HTML en el navegador por defecto de la computadora
    public static void abrirEnNavegador(String ruta) {
        try {
            File archivo = new File(ruta);
            if (Desktop.isDesktopSupported() && archivo.exists()) {
                Desktop.getDesktop().browse(archivo.toURI());
            } else {
                System.out.println("Archivo guardado en: " + archivo.getAbsolutePath());
            }
        } catch (IOException e) {
            System.out.println("No se pudo abrir el navegador, puede abrir el archivo manualmente: " + ruta);
        }
    } // fin abrirEnNavegador

    // abre el documento tecnico HTML guardado en la carpeta del proyecto
    public static void abrirDocTecnico() {
        File doc = new File("Documentacion_Tecnica.html");
        if (doc.exists()) {
            System.out.println("Abriendo Documentacion_Tecnica.html...");
            abrirEnNavegador("Documentacion_Tecnica.html");
        } else {
            System.out.println("No se encontro el archivo Documentacion_Tecnica.html en la carpeta del proyecto.");
        }
    } // fin abrirDocTecnico

} // fin class ModuloCliente
