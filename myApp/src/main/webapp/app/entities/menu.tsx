import React from 'react';
import { Translate } from 'react-jhipster';

import MenuItem from 'app/shared/layout/menus/menu-item';

const EntitiesMenu = () => {
  return (
    <>
      {/* prettier-ignore */}
      <MenuItem icon="asterisk" to="/developpeur">
        <Translate contentKey="global.menu.entities.developpeurserviceDeveloppeur" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/projet">
        <Translate contentKey="global.menu.entities.projetserviceProjet" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/tache">
        <Translate contentKey="global.menu.entities.tacheserviceTache" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/type-tache">
        <Translate contentKey="global.menu.entities.tacheserviceTypeTache" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/colonne">
        <Translate contentKey="global.menu.entities.tacheserviceColonne" />
      </MenuItem>
      {/* jhipster-needle-add-entity-to-menu - JHipster will add entities to the menu here */}
    </>
  );
};

export default EntitiesMenu;
