# ============================================================================
#  Kanban ESGI — architecture microservices
#
#  Quatre applications JHipster + un registre Eureka :
#
#      myApp                passerelle (React + routage), port 8080
#      tacheservice         Tache, TypeTache, Colonne,    port 8081
#      developpeurservice   Developpeur,                  port 8082
#      projetservice        Projet,                       port 8083
#      jhipster-registry    Eureka + Spring Cloud Config, port 8761 (Docker)
#
#  Chaque application demarre son PostgreSQL par Docker Compose au boot
#  (spring-boot-docker-compose) : 5432 (myApp), 5433 (tache), 5434
#  (developpeur), 5435 (projet). Docker doit donc tourner AVANT make start.
#
#  La cible par defaut affiche l'aide :
#      make
# ============================================================================

# ----------------------------------------------------------------------------
#  Incompatibilite Node 24 / BrowserSync — indispensable au front en mode dev.
#
#  BrowserSync verifie la disponibilite du port 9000 via la librairie
#  portscanner, qui attend un ECONNREFUSED. Depuis Node 20, autoSelectFamily
#  (actif par defaut) tente ::1 ET 127.0.0.1 et emballe l'echec dans un AggregateError sans champ
#  .code : portscanner conclut a une erreur au lieu de "port libre".
#  Le drapeau ci-dessous retablit l'ancien comportement de resolution.
# ----------------------------------------------------------------------------
export NODE_OPTIONS := --no-network-family-autoselection

ifeq ($(OS),Windows_NT)
  SHELL       := cmd.exe
  .SHELLFLAGS := /c
  # Le prefixe .\ est indispensable : concurrently relance chaque commande dans
  # un sous-shell qui ne resout pas les executables depuis le repertoire courant.
  MVNW        := .\mvnw.cmd
  # Chemin relatif au repertoire myApp, d'ou concurrently est lance (cible start).
  CONCURRENTLY := node_modules\.bin\concurrently.cmd
else
  MVNW        := ./mvnw
  CONCURRENTLY := node_modules/.bin/concurrently
endif

# Options Maven communes : ne pas reinstaller node/npm a chaque lancement.
MVN_FAST := -Dskip.installnodenpm -Dskip.npm -ntp

.DEFAULT_GOAL := help
.PHONY: help install registry start stop test verify build clean \
        registry-down front

# ---------------------------------------------------------------- aide ------

## Affiche cette aide.
help:
	@echo.
	@echo   ============================================================
	@echo     Kanban ESGI — gateway + 3 microservices + Eureka
	@echo   ============================================================
	@echo.
	@echo     make install    dependances npm de la passerelle
	@echo     make registry   demarre le registre Eureka (Docker)
	@echo     make start      registre + les 4 applications
	@echo     make stop       arrete tout (JVM, registre, bases)
	@echo     make test       les 4 suites de tests (necessite Docker)
	@echo     make build      les 4 jars de production
	@echo     make front      front de la passerelle en mode watch (9000)
	@echo.
	@echo     Adresses une fois TOUT EST PRET affiche :
	@echo       http://localhost:8080   application complete (front + API)
	@echo       http://localhost:8761   console Eureka (admin/admin)
	@echo       http://localhost:8081   API tacheservice
	@echo       http://localhost:8082   API developpeurservice
	@echo       http://localhost:8083   API projetservice
	@echo.
	@echo     Comptes de demonstration : admin/admin et user/user
	@echo.

# -------------------------------------------------------- developpement -----

## Installe les dependances npm de la passerelle (le front).
install:
	@cd myApp && npm install --no-audit --no-fund

## Demarre le registre Eureka (et la base de la passerelle) et attend qu'ils repondent.
#
#  On passe par services.yml — le MEME fichier que spring-boot-docker-compose
#  pilote au demarrage de la passerelle — pour que tout vive sous un seul
#  projet compose (myapp). Deux fichiers compose portant le meme nom de
#  projet mais des services differents se marchent dessus : c'est verifie.
registry:
	@docker compose -f myApp/src/main/docker/services.yml up -d --wait
	@echo Registre Eureka pret sur http://localhost:8761 (admin/admin)

## Arrete le registre Eureka et la base de la passerelle.
registry-down:
	@docker compose -f myApp/src/main/docker/services.yml down

## Lance le registre puis les 4 applications. Ctrl+C arrete les JVM
## (les conteneurs restent : make stop pour tout liberer).
#
#  L'ordre n'a pas d'importance stricte : chaque application retente son
#  enregistrement Eureka jusqu'a ce que le registre reponde. La tache "pret"
#  attend que les 4 ports HTTP repondent reellement puis l'annonce.
#  --kill-others-on-fail et non --kill-others : la tache d'attente se termine
#  normalement et ne doit pas tuer les autres.
start: registry
	@echo.
	@echo   Demarrage des 4 applications — compter 1 a 2 minutes.
	@echo   Le front est servi par la passerelle : http://localhost:8080
	@echo.
	@cd myApp && $(CONCURRENTLY) --kill-others-on-fail \
		--names "gateway,tache,dev,projet,pret" \
		--prefix-colors "blue.bold,green.bold,yellow.bold,magenta.bold,cyan.bold" \
		"$(MVNW) spring-boot:run $(MVN_FAST)" \
		"cd ..\tacheservice && $(MVNW) spring-boot:run $(MVN_FAST)" \
		"cd ..\developpeurservice && $(MVNW) spring-boot:run $(MVN_FAST)" \
		"cd ..\projetservice && $(MVNW) spring-boot:run $(MVN_FAST)" \
		"npx wait-on -t 600000 http-get://127.0.0.1:8081/management/health http-get://127.0.0.1:8082/management/health http-get://127.0.0.1:8083/management/health http-get://127.0.0.1:8080/management/health && echo TOUT EST PRET - ouvre http://localhost:8080"

## Front de la passerelle en mode watch (BrowserSync sur 9000), si le
## rechargement a chaud est souhaite ; sinon le front construit est deja
## servi par la passerelle sur 8080.
front:
	@cd myApp && npm run webapp:dev

## Libere tout : JVM sur 8080-8083, registre Eureka, bases PostgreSQL.
#
#  Ctrl+C ne tue pas toujours l'arbre de processus complet ; un demarrage
#  rate peut laisser une JVM zombie qui garde son port.
stop:
	@echo Liberation des ports applicatifs...
	@powershell -NoProfile -Command "$$ids = @(); foreach ($$p in 8080,8081,8082,8083) { $$c = Get-NetTCPConnection -LocalPort $$p -State Listen -EA SilentlyContinue | Select-Object -First 1; if ($$c) { $$ids += $$c.OwningProcess } }; $$ids = $$ids | Sort-Object -Unique; if (-not $$ids) { 'Aucune JVM a arreter.' } else { foreach ($$i in $$ids) { $$pr = Get-Process -Id $$i -EA SilentlyContinue; if ($$pr -and $$pr.ProcessName -in @('java','node')) { \"arret de $$($$pr.ProcessName) (PID $$i)\"; Stop-Process -Id $$i -Force -EA SilentlyContinue } } }"
	@echo Arret du registre et des bases...
	@docker compose -f myApp/src/main/docker/services.yml down 2>nul || echo.
	@docker compose -f tacheservice/src/main/docker/postgresql.yml down 2>nul || echo.
	@docker compose -f developpeurservice/src/main/docker/postgresql.yml down 2>nul || echo.
	@docker compose -f projetservice/src/main/docker/postgresql.yml down 2>nul || echo.

# --------------------------------------------------------------- qualite ----

## Les 4 suites de tests, l'une apres l'autre. Docker requis (Testcontainers).
test:
	@cd tacheservice && $(MVNW) verify $(MVN_FAST)
	@cd developpeurservice && $(MVNW) verify $(MVN_FAST)
	@cd projetservice && $(MVNW) verify $(MVN_FAST)
	@cd myApp && $(MVNW) verify $(MVN_FAST)

verify: test

# ---------------------------------------------------------- construction ----

## Les 4 jars de production (front de la passerelle inclus).
build:
	@cd myApp && $(MVNW) -Pprod clean verify -DskipTests -ntp
	@cd tacheservice && $(MVNW) -Pprod clean verify -DskipTests $(MVN_FAST)
	@cd developpeurservice && $(MVNW) -Pprod clean verify -DskipTests $(MVN_FAST)
	@cd projetservice && $(MVNW) -Pprod clean verify -DskipTests $(MVN_FAST)

## Supprime les artefacts de build des 4 applications.
clean:
	@cd myApp && $(MVNW) clean -q -ntp
	@cd tacheservice && $(MVNW) clean -q -ntp
	@cd developpeurservice && $(MVNW) clean -q -ntp
	@cd projetservice && $(MVNW) clean -q -ntp
