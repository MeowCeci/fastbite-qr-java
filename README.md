# FastBite QR - Sistema de Pedidos y Notificación de Turnos

## Descripción del Proyecto
Sistema desarrollado en **Java** para puestos de comida rápida (Food Courts) que gestiona la toma de pedidos, genera un número de orden único vinculado a un código/identificador QR para el teléfono del cliente, controla los estados de preparación en cocina y emite una notificación inmediata cuando el pedido está listo para ser retirado en el mostrador.

## 🎯 Objetivo General
Automatizar el flujo de toma de pedidos, facturación, seguimiento de turnos mediante código QR y despacho de órdenes en kioscos de comida rápida, evitando aglomeraciones frente al mostrador.

## Integrantes y División del Trabajo

* **Karla Cecilia Alejandro Pérez**
  * Catálogo digital del menú, selección de combos y cálculo de facturación (subtotal, ISV y total).
  * Generación del número de orden correlativo e identificador/código QR.
  * Vista de consulta y seguimiento del turno para el cliente.

* **Laurel Xiomara Cerrato Ramírez**
  * Panel del despachador (cola de pedidos activos y cambio de estados: *Recibido*, *En Preparación*, *Listo para Retirar*).
  * Sistema de alerta/notificación automática cuando el pedido cambia a estado *Listo*.
  * Historial de pedidos entregados y reporte de ventas diarias.

## Tecnologías Utilizadas
* **Lenguaje:** Java
* **IDE:** Apache NetBeans
* **Control de Versiones:** Git & GitHub

## Como ejecutar
1. Abrir la carpeta `FastBiteQR` en Apache NetBeans.
2. Ejecutar la clase principal `foodcourt.FastBiteQR`.