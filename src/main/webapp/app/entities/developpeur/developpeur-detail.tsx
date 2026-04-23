import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Link, useParams } from 'react-router';
import {} from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './developpeur.reducer';

export const DeveloppeurDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const developpeurEntity = useAppSelector(state => state.myapp.developpeur.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="developpeurDetailsHeading">Developpeur</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{developpeurEntity.id}</dd>
          <dt>
            <span id="prenom">Prenom</span>
          </dt>
          <dd>{developpeurEntity.prenom}</dd>
          <dt>
            <span id="nom">Nom</span>
          </dt>
          <dd>{developpeurEntity.nom}</dd>
          <dt>
            <span id="email">Email</span>
          </dt>
          <dd>{developpeurEntity.email}</dd>
        </dl>
        <Button as={Link as any} to="/developpeur" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/developpeur/${developpeurEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
        </Button>
      </Col>
    </Row>
  );
};

export default DeveloppeurDetail;
