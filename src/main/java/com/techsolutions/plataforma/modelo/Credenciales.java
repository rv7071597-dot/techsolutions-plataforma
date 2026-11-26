package com.techsolutions.plataforma.modelo;

/** Usuario y clave que envía el cliente para acceder a recursos protegidos. */
public record Credenciales(String usuario, String clave) { }
