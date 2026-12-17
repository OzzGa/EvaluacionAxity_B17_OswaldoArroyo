export interface Renta {
  id: number;
  cliente: string;
  placa: string;
  vehiculo: string;
  empleado: string;
  fechaInicio: string;
  fechaDevolucionPrevista: string;
  fechaDevolucionReal: string | null;
  tarifaDiaria: number;
  total: number | null;
  estado: 'ACTIVA' | 'FINALIZADA';
  observacionesDevolucion: string | null;
}
