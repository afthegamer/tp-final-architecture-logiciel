import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './projet.reducer';

export const ProjetDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const projetEntity = useAppSelector(state => state.myapp.projet.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="projetDetailsHeading">Projet</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{projetEntity.id}</dd>
          <dt>
            <span id="nom">Nom</span>
          </dt>
          <dd>{projetEntity.nom}</dd>
          <dt>
            <span id="code">Code</span>
          </dt>
          <dd>{projetEntity.code}</dd>
          <dt>
            <span id="dateHeureCreation">Date Heure Creation</span>
          </dt>
          <dd>
            {projetEntity.dateHeureCreation ? (
              <TextFormat value={projetEntity.dateHeureCreation} type="date" format={APP_LOCAL_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <span id="dateHeureLivraison">Date Heure Livraison</span>
          </dt>
          <dd>
            {projetEntity.dateHeureLivraison ? (
              <TextFormat value={projetEntity.dateHeureLivraison} type="date" format={APP_LOCAL_DATE_FORMAT} />
            ) : null}
          </dd>
        </dl>
        <Button as={Link as any} to="/projet" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/projet/${projetEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
        </Button>
      </Col>
    </Row>
  );
};

export default ProjetDetail;
