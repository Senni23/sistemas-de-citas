export interface Afiliacion {
  id: number;
  pacienteId: number;
  desde: string;
  hasta: string;
  monto: number;
  metodoPago: string;
  fechaPago: string;
}

export interface MiSeguro {
  plan: string;
  precioMensual: number;
  activo: boolean;
  vigenteDesde: string | null;
  vigenteHasta: string | null;
  siguienteMesPagado: boolean;
  consultaDisponible: boolean;
  analisisDisponible: boolean;
  pagos: Afiliacion[];
}

export interface Afiliados {
  totalAfiliados: number;
  precioMensual: number;
  cobradoEsteMes: number;
  cobradoTotal: number;
  afiliados: { pacienteId: number; nombre: string; dni: string; desde: string; hasta: string }[];
}

export interface Cobertura {
  cubierta: boolean;
  beneficio: string | null;
}

export interface PeriodoGanancias {
  transacciones: number;
  cobradoCitas: number;
  comisionCitas: number;
  pagosSeguro: number;
  cobradoSeguros: number;
  comisionSeguros: number;
  totalComisiones: number;
}

export interface Ganancias {
  ventaUsd: number;
  mantenimientoMensualUsd: number;
  porcentajeTransaccion: number;
  porcentajeSeguro: number;
  esteMes: PeriodoGanancias;
  total: PeriodoGanancias;
}
