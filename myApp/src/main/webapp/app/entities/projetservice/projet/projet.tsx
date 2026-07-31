import React, { useEffect, useState } from 'react';
import { Button, Table } from 'react-bootstrap';
import { TextFormat, Translate, getSortState } from 'react-jhipster';
import { Link, useLocation, useNavigate } from 'react-router';

import { faSort, faSortDown, faSortUp } from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';
import { overrideSortStateWithQueryParams } from 'app/shared/util/entity-utils';
import { ASC, DESC } from 'app/shared/util/pagination.constants';

import { getEntities } from './projet.reducer';

export const Projet = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const projetList = useAppSelector(state => state.myapp.projet.entities);
  const loading = useAppSelector(state => state.myapp.projet.loading);

  const getAllEntities = () => {
    dispatch(
      getEntities({
        sort: `${sortState.sort},${sortState.order}`,
      }),
    );
  };

  const sortEntities = () => {
    getAllEntities();
    const endURL = `?sort=${sortState.sort},${sortState.order}`;
    if (pageLocation.search !== endURL) {
      navigate(`${pageLocation.pathname}${endURL}`);
    }
  };

  useEffect(() => {
    sortEntities();
  }, [sortState.order, sortState.sort]);

  const sort = p => () => {
    setSortState({
      ...sortState,
      order: sortState.order === ASC ? DESC : ASC,
      sort: p,
    });
  };

  const handleSyncList = () => {
    sortEntities();
  };

  const getSortIconByFieldName = (fieldName: string) => {
    const sortFieldName = sortState.sort;
    const order = sortState.order;
    if (sortFieldName !== fieldName) {
      return faSort;
    }
    return order === ASC ? faSortUp : faSortDown;
  };

  return (
    <div>
      <h2 id="projet-heading" data-cy="ProjetHeading">
        <Translate contentKey="myApp.projetserviceProjet.home.title">Projets</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="myApp.projetserviceProjet.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/projet/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="myApp.projetserviceProjet.home.createLabel">Create new Projet</Translate>
          </Link>
        </div>
      </h2>
      <div className="table-responsive">
        {projetList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="myApp.projetserviceProjet.id">ID</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('nom')}>
                  <Translate contentKey="myApp.projetserviceProjet.nom">Nom</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('nom')} />
                </th>
                <th className="hand" onClick={sort('code')}>
                  <Translate contentKey="myApp.projetserviceProjet.code">Code</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('code')} />
                </th>
                <th className="hand" onClick={sort('dateHeureCreation')}>
                  <Translate contentKey="myApp.projetserviceProjet.dateHeureCreation">Date Heure Creation</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('dateHeureCreation')} />
                </th>
                <th className="hand" onClick={sort('dateHeureLivraison')}>
                  <Translate contentKey="myApp.projetserviceProjet.dateHeureLivraison">Date Heure Livraison</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('dateHeureLivraison')} />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {projetList.map(projet => (
                <tr key={`entity-${projet.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/projet/${projet.id}`} variant="link" size="sm">
                      {projet.id}
                    </Button>
                  </td>
                  <td>{projet.nom}</td>
                  <td>{projet.code}</td>
                  <td>
                    {projet.dateHeureCreation ? (
                      <TextFormat type="date" value={projet.dateHeureCreation} format={APP_LOCAL_DATE_FORMAT} />
                    ) : null}
                  </td>
                  <td>
                    {projet.dateHeureLivraison ? (
                      <TextFormat type="date" value={projet.dateHeureLivraison} format={APP_LOCAL_DATE_FORMAT} />
                    ) : null}
                  </td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button as={Link as any} to={`/projet/${projet.id}`} variant="info" size="sm" data-cy="entityDetailsButton">
                        <FontAwesomeIcon icon="eye" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.view">View</Translate>
                        </span>
                      </Button>
                      <Button as={Link as any} to={`/projet/${projet.id}/edit`} variant="primary" size="sm" data-cy="entityEditButton">
                        <FontAwesomeIcon icon="pencil-alt" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.edit">Edit</Translate>
                        </span>
                      </Button>
                      <Button
                        onClick={() => (window.location.href = `/projet/${projet.id}/delete`)}
                        variant="danger"
                        size="sm"
                        data-cy="entityDeleteButton"
                      >
                        <FontAwesomeIcon icon="trash" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.delete">Delete</Translate>
                        </span>
                      </Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        ) : (
          !loading && (
            <div className="alert alert-warning">
              <Translate contentKey="myApp.projetserviceProjet.home.notFound">No Projets found</Translate>
            </div>
          )
        )}
      </div>
    </div>
  );
};

export default Projet;
