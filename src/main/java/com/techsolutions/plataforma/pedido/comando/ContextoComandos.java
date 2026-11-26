package com.techsolutions.plataforma.pedido.comando;

import com.techsolutions.plataforma.inventario.Inventario;
import com.techsolutions.plataforma.pedido.HistorialVersiones;
import com.techsolutions.plataforma.precio.CalculadoraPrecios;
import com.techsolutions.plataforma.repositorio.PedidoRepositorio;
import com.techsolutions.plataforma.repositorio.ProductoRepositorio;

/** Receptores que necesitan los comandos (se agrupan para no pasar cinco parámetros a cada comando). */
public record ContextoComandos(PedidoRepositorio pedidos, ProductoRepositorio productos, Inventario inventario,
                               HistorialVersiones versiones, CalculadoraPrecios precios) { }
