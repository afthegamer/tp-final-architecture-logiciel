export interface IDeveloppeur {
  id?: number;
  prenom?: string;
  nom?: string;
  email?: string;
}

export const defaultValue: Readonly<IDeveloppeur> = {};
