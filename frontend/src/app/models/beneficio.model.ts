export interface Beneficio {
  id: number;
  nome: string;
  descricao?: string;
  valor: number;
  ativo: boolean;
  version?: number;
}

export interface CreateBeneficioPayload {
  nome: string;
  descricao?: string;
  valor: number;
}

export interface TransferPayload {
  fromId: number;
  toId: number;
  amount: number;
}
