import React from 'react';
import { Route } from 'react-router';

import { ReducersMapObject, combineReducers } from '@reduxjs/toolkit';

import getStore from 'app/config/store';
import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';
import PageNotFound from 'app/shared/error/page-not-found';

import Colonne from './colonne';
import Developpeur from './developpeur';
import Projet from './projet';
import entitiesReducers from './reducers';
import Tache from './tache';
import TypeTache from './type-tache';
/* jhipster-needle-add-route-import - JHipster will add routes here */

export default () => {
  const store = getStore();
  store.injectReducer('myapp', combineReducers(entitiesReducers as ReducersMapObject));
  return (
    <div>
      <ErrorBoundaryRoutes>
        {/* prettier-ignore */}
        <Route path="/developpeur/*" element={<Developpeur />} />
        <Route path="/projet/*" element={<Projet />} />
        <Route path="/tache/*" element={<Tache />} />
        <Route path="/type-tache/*" element={<TypeTache />} />
        <Route path="/colonne/*" element={<Colonne />} />
        {/* jhipster-needle-add-route-path - JHipster will add routes here */}
        <Route path="*" element={<PageNotFound />} />
      </ErrorBoundaryRoutes>
    </div>
  );
};
