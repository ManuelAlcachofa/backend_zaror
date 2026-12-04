package cl.duoc.zaror.finanzas.model;

/** Totales de la Junta: el saldo es ingresos menos gastos. */
public record Resumen(long ingresos, long gastos, long saldo) {
}
