/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodcourt;

/**
 *
 * En esta clase se trabaja los pedidos de cada orden del kiosko.
 * aca se trabaja y se brinda un mensaje segun el estado del pedido.
 * se utilizan variables y arreglos estaticos.
 */
public class Pedido {
    //Declaracion de variables y arreglos que abarca lo que contiene un pedido
    private int numeroOrden;
    private String nombreCliente;
    private double total;
    private int estado;
    private String[] productos = new String[10];   // arreglo de nombres
    private int[] cantidades = new int[10];        // arreglo de cantidades, controla que hayan 10 max
    private int cantidadProductos = 0;
    private long horaCreacion;                     // en milisegundos
    private long horaListo;                        // en milisegundos
    
    //Funciones
    //Pedido construye una orden 
    public Pedido(int numeroOrden, String nombreCliente, double total) {
        this.numeroOrden = numeroOrden; 
        this.nombreCliente = nombreCliente;
        this.total = total;
        this.estado = 1;
        this.horaCreacion = System.currentTimeMillis();
    }
     
     //Agrega producto a la orden(maximo 10 por orden)
    public void agregarProducto(String nombre, int cantidad) {
        if (cantidadProductos < 10) {
            productos[cantidadProductos] = nombre;// Se inserta en el index disponible el nombre del producto
            cantidades[cantidadProductos] = cantidad;//Se inserta en el mismo index la cantidad del producto
            cantidadProductos++;//Se incrementa la cantidad de productos
        }
    }
    //Cambia el estado del pedido cuando esta listo y guarda enq ue momento quedo listo
    public void setEstado(int estado) {
        this.estado = estado;
        if (estado == 3) {
            horaListo = System.currentTimeMillis();
        }
    }
    //Se declaran los posibles estados y estable el estado actual{
    public String getNombreEstado() {
        if (estado == 1) {
            return "En Cola / Recibido";
        } else if (estado == 2) {
            return "En Preparación";
        } else if (estado == 3) {
            return "¡Listo para Retirar!";
        } else {
            return "Entregado";
        }
    }
    
    //Tiempo en segundos de haberse hecho el pedido
    public long getSegundosEspera() {
        return (System.currentTimeMillis() - horaCreacion) / 1000;
    }
    
    // Segundos que lleva el pedido en estado "Listo" sin ser retirado
    public long getSegundosListo() {
        if (horaListo == 0) {
            return 0;
        }
        return (System.currentTimeMillis() - horaListo) / 1000;
    }
    // Devuelve los valores 
    public int getNumeroOrden() { return numeroOrden; }
    public String getNombreCliente() { return nombreCliente; }
    public double getTotal() { return total; }
    public int getEstado() { return estado; }
    public int getCantidadProductos() { return cantidadProductos; }
    public String getProducto(int i) { return productos[i]; }
    public int getCantidad(int i) { return cantidades[i]; }
}//Fin de Class

    
     


