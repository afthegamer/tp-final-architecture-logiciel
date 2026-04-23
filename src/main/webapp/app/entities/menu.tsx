import React from 'react';

import MenuItem from 'app/shared/layout/menus/menu-item';

const EntitiesMenu = () => {
  return (
    <>
      {/* prettier-ignore */}
      <MenuItem icon="asterisk" to="/developpeur">
        Developpeur
      </MenuItem>
      <MenuItem icon="asterisk" to="/projet">
        Projet
      </MenuItem>
      <MenuItem icon="asterisk" to="/tache">
        Tache
      </MenuItem>
      <MenuItem icon="asterisk" to="/type-tache">
        Type Tache
      </MenuItem>
      <MenuItem icon="asterisk" to="/colonne">
        Colonne
      </MenuItem>
      {/* jhipster-needle-add-entity-to-menu - JHipster will add entities to the menu here */}
    </>
  );
};

export default EntitiesMenu;
