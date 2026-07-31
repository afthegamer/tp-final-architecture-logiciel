import developpeur from 'app/entities/developpeurservice/developpeur/developpeur.reducer';
import projet from 'app/entities/projetservice/projet/projet.reducer';
import colonne from 'app/entities/tacheservice/colonne/colonne.reducer';
import tache from 'app/entities/tacheservice/tache/tache.reducer';
import typeTache from 'app/entities/tacheservice/type-tache/type-tache.reducer';
/* jhipster-needle-add-reducer-import - JHipster will add reducer here */

const entitiesReducers = {
  developpeur,
  projet,
  tache,
  typeTache,
  colonne,
  /* jhipster-needle-add-reducer-combine - JHipster will add reducer here */
};

export default entitiesReducers;
