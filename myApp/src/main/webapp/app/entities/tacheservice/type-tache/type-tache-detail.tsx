import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './type-tache.reducer';

export const TypeTacheDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const typeTacheEntity = useAppSelector(state => state.myapp.typeTache.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="typeTacheDetailsHeading">
          <Translate contentKey="myApp.tacheserviceTypeTache.detail.title">TypeTache</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{typeTacheEntity.id}</dd>
          <dt>
            <span id="nom">
              <Translate contentKey="myApp.tacheserviceTypeTache.nom">Nom</Translate>
            </span>
          </dt>
          <dd>{typeTacheEntity.nom}</dd>
          <dt>
            <span id="couleur">
              <Translate contentKey="myApp.tacheserviceTypeTache.couleur">Couleur</Translate>
            </span>
          </dt>
          <dd>{typeTacheEntity.couleur}</dd>
        </dl>
        <Button as={Link as any} to="/type-tache" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/type-tache/${typeTacheEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default TypeTacheDetail;
