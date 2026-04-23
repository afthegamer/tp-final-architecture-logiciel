import colonne from 'app/entities/colonne/colonne.reducer';
import developpeur from 'app/entities/developpeur/developpeur.reducer';
import projet from 'app/entities/projet/projet.reducer';
import tache from 'app/entities/tache/tache.reducer';
import typeTache from 'app/entities/type-tache/type-tache.reducer';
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
