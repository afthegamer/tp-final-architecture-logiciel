import React, { useEffect, useState } from 'react';
import { Button, Table } from 'react-bootstrap';
import { TextFormat, getSortState } from 'react-jhipster';
import { Link, useLocation, useNavigate } from 'react-router';

import { faSort, faSortDown, faSortUp } from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';
import { overrideSortStateWithQueryParams } from 'app/shared/util/entity-utils';
import { ASC, DESC } from 'app/shared/util/pagination.constants';

import { getEntities } from './tache.reducer';

export const Tache = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const tacheList = useAppSelector(state => state.myapp.tache.entities);
  const loading = useAppSelector(state => state.myapp.tache.loading);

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
      <h2 id="tache-heading" data-cy="TacheHeading">
        Taches
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} /> Refresh list
          </Button>
          <Link to="/tache/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp; Create a new Tache
          </Link>
        </div>
      </h2>
      <div className="table-responsive">
        {tacheList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  ID <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('intitule')}>
                  Intitule <FontAwesomeIcon icon={getSortIconByFieldName('intitule')} />
                </th>
                <th className="hand" onClick={sort('dateCreation')}>
                  Date Creation <FontAwesomeIcon icon={getSortIconByFieldName('dateCreation')} />
                </th>
                <th className="hand" onClick={sort('nbHeuresEstimees')}>
                  Nb Heures Estimees <FontAwesomeIcon icon={getSortIconByFieldName('nbHeuresEstimees')} />
                </th>
                <th className="hand" onClick={sort('nbHeuresReelles')}>
                  Nb Heures Reelles <FontAwesomeIcon icon={getSortIconByFieldName('nbHeuresReelles')} />
                </th>
                <th className="hand" onClick={sort('developpeurId')}>
                  Developpeur Id <FontAwesomeIcon icon={getSortIconByFieldName('developpeurId')} />
                </th>
                <th className="hand" onClick={sort('projetId')}>
                  Projet Id <FontAwesomeIcon icon={getSortIconByFieldName('projetId')} />
                </th>
                <th>
                  Type Tache <FontAwesomeIcon icon="sort" />
                </th>
                <th>
                  Colonne <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {tacheList.map(tache => (
                <tr key={`entity-${tache.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/tache/${tache.id}`} variant="link" size="sm">
                      {tache.id}
                    </Button>
                  </td>
                  <td>{tache.intitule}</td>
                  <td>
                    {tache.dateCreation ? <TextFormat type="date" value={tache.dateCreation} format={APP_LOCAL_DATE_FORMAT} /> : null}
                  </td>
                  <td>{tache.nbHeuresEstimees}</td>
                  <td>{tache.nbHeuresReelles}</td>
                  <td>{tache.developpeurId}</td>
                  <td>{tache.projetId}</td>
                  <td>{tache.typeTache ? <Link to={`/type-tache/${tache.typeTache.id}`}>{tache.typeTache.id}</Link> : ''}</td>
                  <td>{tache.colonne ? <Link to={`/colonne/${tache.colonne.id}`}>{tache.colonne.id}</Link> : ''}</td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button as={Link as any} to={`/tache/${tache.id}`} variant="info" size="sm" data-cy="entityDetailsButton">
                        <FontAwesomeIcon icon="eye" /> <span className="d-none d-md-inline">View</span>
                      </Button>
                      <Button as={Link as any} to={`/tache/${tache.id}/edit`} variant="primary" size="sm" data-cy="entityEditButton">
                        <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
                      </Button>
                      <Button
                        onClick={() => (window.location.href = `/tache/${tache.id}/delete`)}
                        variant="danger"
                        size="sm"
                        data-cy="entityDeleteButton"
                      >
                        <FontAwesomeIcon icon="trash" /> <span className="d-none d-md-inline">Delete</span>
                      </Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        ) : (
          !loading && <div className="alert alert-warning">No Taches found</div>
        )}
      </div>
    </div>
  );
};

export default Tache;
