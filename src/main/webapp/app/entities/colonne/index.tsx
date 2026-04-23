import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import Colonne from './colonne';
import ColonneDeleteDialog from './colonne-delete-dialog';
import ColonneDetail from './colonne-detail';
import ColonneUpdate from './colonne-update';

const ColonneRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<Colonne />} />
    <Route path="new" element={<ColonneUpdate />} />
    <Route path=":id">
      <Route index element={<ColonneDetail />} />
      <Route path="edit" element={<ColonneUpdate />} />
      <Route path="delete" element={<ColonneDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ColonneRoutes;
