import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import Projet from './projet';
import ProjetDeleteDialog from './projet-delete-dialog';
import ProjetDetail from './projet-detail';
import ProjetUpdate from './projet-update';

const ProjetRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<Projet />} />
    <Route path="new" element={<ProjetUpdate />} />
    <Route path=":id">
      <Route index element={<ProjetDetail />} />
      <Route path="edit" element={<ProjetUpdate />} />
      <Route path="delete" element={<ProjetDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ProjetRoutes;
