import dayjs from 'dayjs';

export interface IProjet {
  id?: number;
  nom?: string;
  code?: string;
  dateHeureCreation?: dayjs.Dayjs;
  dateHeureLivraison?: dayjs.Dayjs;
}

export const defaultValue: Readonly<IProjet> = {};
