import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './tache.reducer';

export const TacheDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const tacheEntity = useAppSelector(state => state.myapp.tache.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="tacheDetailsHeading">
          <Translate contentKey="myApp.tacheserviceTache.detail.title">Tache</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{tacheEntity.id}</dd>
          <dt>
            <span id="intitule">
              <Translate contentKey="myApp.tacheserviceTache.intitule">Intitule</Translate>
            </span>
          </dt>
          <dd>{tacheEntity.intitule}</dd>
          <dt>
            <span id="dateCreation">
              <Translate contentKey="myApp.tacheserviceTache.dateCreation">Date Creation</Translate>
            </span>
          </dt>
          <dd>
            {tacheEntity.dateCreation ? <TextFormat value={tacheEntity.dateCreation} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}
          </dd>
          <dt>
            <span id="nbHeuresEstimees">
              <Translate contentKey="myApp.tacheserviceTache.nbHeuresEstimees">Nb Heures Estimees</Translate>
            </span>
          </dt>
          <dd>{tacheEntity.nbHeuresEstimees}</dd>
          <dt>
            <span id="nbHeuresReelles">
              <Translate contentKey="myApp.tacheserviceTache.nbHeuresReelles">Nb Heures Reelles</Translate>
            </span>
          </dt>
          <dd>{tacheEntity.nbHeuresReelles}</dd>
          <dt>
            <span id="developpeurId">
              <Translate contentKey="myApp.tacheserviceTache.developpeurId">Developpeur Id</Translate>
            </span>
          </dt>
          <dd>{tacheEntity.developpeurId}</dd>
          <dt>
            <span id="projetId">
              <Translate contentKey="myApp.tacheserviceTache.projetId">Projet Id</Translate>
            </span>
          </dt>
          <dd>{tacheEntity.projetId}</dd>
          <dt>
            <Translate contentKey="myApp.tacheserviceTache.typeTache">Type Tache</Translate>
          </dt>
          <dd>{tacheEntity.typeTache ? tacheEntity.typeTache.nom : ''}</dd>
          <dt>
            <Translate contentKey="myApp.tacheserviceTache.colonne">Colonne</Translate>
          </dt>
          <dd>{tacheEntity.colonne ? tacheEntity.colonne.nom : ''}</dd>
        </dl>
        <Button as={Link as any} to="/tache" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/tache/${tacheEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default TacheDetail;
