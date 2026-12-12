/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodcourt;

/**
 * Este es un programa para poner a prueba todo el proyecto, crea 3 pedidos y abre el panel del despachador
 * 
 * @author laure
 */
public class PruebaDespachador {
    public static void main(String[] args) {

        Pedido p1 = new Pedido(1, "Ana", 333.50);
        p1.agregarProducto("Combo Hamburguesa", 2);
        p1.agregarProducto("Refresco", 2);

        Pedido p2 = new Pedido(2, "Luis", 201.25);
        p2.agregarProducto("Combo Pollo", 1);
        p2.agregarProducto("Papas", 1);

        Pedido p3 = new Pedido(3, "María", 138.00);
        p3.agregarProducto("Combo Hamburguesa", 1);

        Despachador.recibirPedido(p1);
        Despachador.recibirPedido(p2);
        Despachador.recibirPedido(p3);

        Despachador.iniciarPanel();
    }//fin de main
    
}//fin de class
