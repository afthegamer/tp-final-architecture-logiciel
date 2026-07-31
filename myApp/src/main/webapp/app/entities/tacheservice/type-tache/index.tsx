import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import TypeTache from './type-tache';
import TypeTacheDeleteDialog from './type-tache-delete-dialog';
import TypeTacheDetail from './type-tache-detail';
import TypeTacheUpdate from './type-tache-update';

const TypeTacheRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<TypeTache />} />
    <Route path="new" element={<TypeTacheUpdate />} />
    <Route path=":id">
      <Route index element={<TypeTacheDetail />} />
      <Route path="edit" element={<TypeTacheUpdate />} />
      <Route path="delete" element={<TypeTacheDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default TypeTacheRoutes;
