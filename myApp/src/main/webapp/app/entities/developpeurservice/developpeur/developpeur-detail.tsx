import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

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
        <h2 data-cy="developpeurDetailsHeading">
          <Translate contentKey="myApp.developpeurserviceDeveloppeur.detail.title">Developpeur</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{developpeurEntity.id}</dd>
          <dt>
            <span id="prenom">
              <Translate contentKey="myApp.developpeurserviceDeveloppeur.prenom">Prenom</Translate>
            </span>
          </dt>
          <dd>{developpeurEntity.prenom}</dd>
          <dt>
            <span id="nom">
              <Translate contentKey="myApp.developpeurserviceDeveloppeur.nom">Nom</Translate>
            </span>
          </dt>
          <dd>{developpeurEntity.nom}</dd>
          <dt>
            <span id="email">
              <Translate contentKey="myApp.developpeurserviceDeveloppeur.email">Email</Translate>
            </span>
          </dt>
          <dd>{developpeurEntity.email}</dd>
        </dl>
        <Button as={Link as any} to="/developpeur" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/developpeur/${developpeurEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default DeveloppeurDetail;
