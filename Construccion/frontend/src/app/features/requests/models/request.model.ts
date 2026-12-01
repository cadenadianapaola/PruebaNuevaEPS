export interface MedicationRequest {
  id: number;
  medicamentoId: number;
  medicamento: string;
  esNoPos: boolean;
  numeroOrden: string | null;
  direccion: string | null;
  telefono: string | null;
  correoElectronico: string | null;
  estado: string;
  creadoEn: string;
}

/** Extra fields are sent only for NO POS medications. */
export interface CreateRequestPayload {
  medicamentoId: number;
  numeroOrden?: string;
  direccion?: string;
  telefono?: string;
  correoElectronico?: string;
}
