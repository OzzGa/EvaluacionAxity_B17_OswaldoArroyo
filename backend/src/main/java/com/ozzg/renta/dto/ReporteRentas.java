package com.ozzg.renta.dto;

import java.math.BigDecimal;
import java.util.List;

public record ReporteRentas(int cantidad, BigDecimal ingresos, List<RespuestaRenta> rentas) {
}
