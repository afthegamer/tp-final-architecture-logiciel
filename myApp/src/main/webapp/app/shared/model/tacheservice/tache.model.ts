import dayjs from 'dayjs';

import { IColonne } from 'app/shared/model/tacheservice/colonne.model';
import { ITypeTache } from 'app/shared/model/tacheservice/type-tache.model';

export interface ITache {
  id?: number;
  intitule?: string;
  dateCreation?: dayjs.Dayjs;
  nbHeuresEstimees?: number;
  nbHeuresReelles?: number | null;
  developpeurId?: number | null;
  projetId?: number | null;
  typeTache?: ITypeTache | null;
  colonne?: IColonne | null;
}

export const defaultValue: Readonly<ITache> = {};
