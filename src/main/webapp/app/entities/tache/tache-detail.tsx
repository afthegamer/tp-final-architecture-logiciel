import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat } from 'react-jhipster';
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
        <h2 data-cy="tacheDetailsHeading">Tache</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{tacheEntity.id}</dd>
          <dt>
            <span id="intitule">Intitule</span>
          </dt>
          <dd>{tacheEntity.intitule}</dd>
          <dt>
            <span id="dateCreation">Date Creation</span>
          </dt>
          <dd>
            {tacheEntity.dateCreation ? <TextFormat value={tacheEntity.dateCreation} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}
          </dd>
          <dt>
            <span id="nbHeuresEstimees">Nb Heures Estimees</span>
          </dt>
          <dd>{tacheEntity.nbHeuresEstimees}</dd>
          <dt>
            <span id="nbHeuresReelles">Nb Heures Reelles</span>
          </dt>
          <dd>{tacheEntity.nbHeuresReelles}</dd>
          <dt>
            <span id="developpeurId">Developpeur Id</span>
          </dt>
          <dd>{tacheEntity.developpeurId}</dd>
          <dt>
            <span id="projetId">Projet Id</span>
          </dt>
          <dd>{tacheEntity.projetId}</dd>
          <dt>Type Tache</dt>
          <dd>{tacheEntity.typeTache ? tacheEntity.typeTache.id : ''}</dd>
          <dt>Colonne</dt>
          <dd>{tacheEntity.colonne ? tacheEntity.colonne.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/tache" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/tache/${tacheEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
        </Button>
      </Col>
    </Row>
  );
};

export default TacheDetail;
