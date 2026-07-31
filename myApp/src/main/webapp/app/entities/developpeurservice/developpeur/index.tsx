import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import Developpeur from './developpeur';
import DeveloppeurDeleteDialog from './developpeur-delete-dialog';
import DeveloppeurDetail from './developpeur-detail';
import DeveloppeurUpdate from './developpeur-update';

const DeveloppeurRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<Developpeur />} />
    <Route path="new" element={<DeveloppeurUpdate />} />
    <Route path=":id">
      <Route index element={<DeveloppeurDetail />} />
      <Route path="edit" element={<DeveloppeurUpdate />} />
      <Route path="delete" element={<DeveloppeurDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default DeveloppeurRoutes;
