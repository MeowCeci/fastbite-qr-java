/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package foodcourt;

/**
 * Clase principal del proyecto FastBiteQR
 * Conecta el modulo de pedidos y QR (Karla) con el panel del despachador (Laurel).
 * @author karla
 */
public class FastBiteQR {

    public static void main(String[] args) {
        int opcion = 0;

        // se cargan 2 pedidos iniciales para tener datos listos al empezar
        ModuloCliente.cargarDatosPrueba();

        System.out.println("\n---------------------------------------------------------");
        System.out.println("         BIENVENIDOS A FASTBITE QR - FOOD COURT          ");
        System.out.println("   Sistema de Pedidos, Turnos QR y Despacho en Cocina    ");
        System.out.println("---------------------------------------------------------");

        do {
            mostrarMenuPrincipal();
            opcion = ModuloCliente.pedirEntero("Seleccione una opcion: ");

            switch (opcion) {
                case 1:
                    verOpcionesMenu();
                    break;
                case 2:
                    ModuloCliente.tomarPedido();
                    break;
                case 3:
                    ModuloCliente.consultarTurnoQR();
                    break;
                case 4:
                    // abre el panel del despachador trabajado por Laurel
                    Despachador.iniciarPanel();
                    break;
                case 5:
                    ModuloCliente.crearReporteVentasHTML();
                    break;
                case 6:
                    ModuloCliente.abrirDocTecnico();
                    break;
                case 7:
                    System.out.println("\n-----------------------------------------");
                    System.out.println("Cerrando sistema FastBite QR... Gracias!");
                    System.out.println("-----------------------------------------");
                    break;
                default:
                    System.out.println("Opcion invalida, ingrese un numero del 1 al 7.");
                    break;
            }
        } while (opcion != 7);
    } // fin main

    // imprime el menu principal del sistema
    public static void mostrarMenuPrincipal() {
        System.out.println("\n-------------------- MENU PRINCIPAL --------------------");
        System.out.println("1) Ver Menu Digital (Normal o por Precio)");
        System.out.println("2) Tomar Nuevo Pedido y Generar Ticket QR");
        System.out.println("3) Consultar Estado de Orden por QR (Cliente)");
        System.out.println("4) Panel del Despachador / Cocina");
        System.out.println("5) Exportar Reporte de Ventas en HTML");
        System.out.println("6) Abrir Documento Tecnico (HTML)");
        System.out.println("7) Salir");
        System.out.println("--------------------------------------------------------");
    } // fin mostrarMenuPrincipal

    // deja escoger si ver el menu normal o ordenado por precio
    public static void verOpcionesMenu() {
        System.out.println("\n--- COMO DESEA VER EL MENU? ---");
        System.out.println("1) Ver menu en orden normal");
        System.out.println("2) Ver menu de menor a mayor precio");
        int vista = ModuloCliente.pedirEntero("Seleccione una opcion: ");

        if (vista == 1) {
            ModuloCliente.mostrarMenu();
        } else if (vista == 2) {
            ModuloCliente.mostrarMenuOrdenadoPrecio();
        } else {
            System.out.println("Opcion no valida, mostrando menu normal.");
            ModuloCliente.mostrarMenu();
        }
    } // fin verOpcionesMenu

} // fin class FastBiteQR
