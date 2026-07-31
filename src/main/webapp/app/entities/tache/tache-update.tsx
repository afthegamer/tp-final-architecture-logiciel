import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { ValidatedField, ValidatedForm, isNumber } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getColonnes } from 'app/entities/colonne/colonne.reducer';
import { getEntities as getTypeTaches } from 'app/entities/type-tache/type-tache.reducer';

import { createEntity, getEntity, reset, updateEntity } from './tache.reducer';

export const TacheUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const typeTaches = useAppSelector(state => state.myapp.typeTache.entities);
  const colonnes = useAppSelector(state => state.myapp.colonne.entities);
  const tacheEntity = useAppSelector(state => state.myapp.tache.entity);
  const loading = useAppSelector(state => state.myapp.tache.loading);
  const updating = useAppSelector(state => state.myapp.tache.updating);
  const updateSuccess = useAppSelector(state => state.myapp.tache.updateSuccess);

  const handleClose = () => {
    navigate('/tache');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getTypeTaches({}));
    dispatch(getColonnes({}));
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }
    if (values.nbHeuresEstimees !== undefined && typeof values.nbHeuresEstimees !== 'number') {
      values.nbHeuresEstimees = Number(values.nbHeuresEstimees);
    }
    if (values.nbHeuresReelles !== undefined && typeof values.nbHeuresReelles !== 'number') {
      values.nbHeuresReelles = values.nbHeuresReelles === '' ? null : Number(values.nbHeuresReelles);
    }
    if (values.developpeurId !== undefined && typeof values.developpeurId !== 'number') {
      values.developpeurId = values.developpeurId === '' ? null : Number(values.developpeurId);
    }
    if (values.projetId !== undefined && typeof values.projetId !== 'number') {
      values.projetId = values.projetId === '' ? null : Number(values.projetId);
    }

    const entity = {
      ...tacheEntity,
      ...values,
      typeTache: typeTaches.find(it => it.id.toString() === values.typeTache?.toString()),
      colonne: colonnes.find(it => it.id.toString() === values.colonne?.toString()),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {}
      : {
          ...tacheEntity,
          typeTache: tacheEntity?.typeTache?.id,
          colonne: tacheEntity?.colonne?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="myApp.tache.home.createOrEditLabel" data-cy="TacheCreateUpdateHeading">
            Create or edit a Tache
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew && <ValidatedField name="id" required readOnly id="tache-id" label="ID" validate={{ required: true }} />}
              <ValidatedField
                label="Intitule"
                id="tache-intitule"
                name="intitule"
                data-cy="intitule"
                type="text"
                validate={{
                  required: { value: true, message: 'This field is required.' },
                }}
              />
              <ValidatedField
                label="Date Creation"
                id="tache-dateCreation"
                name="dateCreation"
                data-cy="dateCreation"
                type="date"
                validate={{
                  required: { value: true, message: 'This field is required.' },
                }}
              />
              <ValidatedField
                label="Nb Heures Estimees"
                id="tache-nbHeuresEstimees"
                name="nbHeuresEstimees"
                data-cy="nbHeuresEstimees"
                type="text"
                validate={{
                  required: { value: true, message: 'This field is required.' },
                  min: { value: 5, message: 'This field should be at least 5.' },
                  max: { value: 20, message: 'This field cannot be more than 20.' },
                  validate: v => isNumber(v) || 'This field should be a number.',
                }}
              />
              <ValidatedField
                label="Nb Heures Reelles"
                id="tache-nbHeuresReelles"
                name="nbHeuresReelles"
                data-cy="nbHeuresReelles"
                type="text"
              />
              <ValidatedField label="Developpeur Id" id="tache-developpeurId" name="developpeurId" data-cy="developpeurId" type="text" />
              <ValidatedField label="Projet Id" id="tache-projetId" name="projetId" data-cy="projetId" type="text" />
              <ValidatedField id="tache-typeTache" name="typeTache" data-cy="typeTache" label="Type Tache" type="select">
                <option value="" key="0" />
                {typeTaches
                  ? typeTaches.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <ValidatedField id="tache-colonne" name="colonne" data-cy="colonne" label="Colonne" type="select">
                <option value="" key="0" />
                {colonnes
                  ? colonnes.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/tache" replace variant="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">Back</span>
              </Button>
              &nbsp;
              <Button variant="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp; Save
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default TacheUpdate;
