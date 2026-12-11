# todo — découverte de la stack Vidocq

Projet de découverte de la stack [Vidocq](https://doc.vidocq.dev/vidocq/) 0.5.0 : une petite API REST (`/hello`, `/products`) servie par le runtime Vidocq, avec une sécurité par rôles.

- Groupe / artefact : `com.acme:todo`
- Java 25, module `com.acme.todo`
- Runtime Vidocq `0.5.0`

## La stack

| Composant | Rôle |
|---|---|
| **Chappe** | Serveur HTTP en pur Java 25 (`vidocq.http.port=8080`) |
| **Foy Servlet** | Conteneur de servlets : contexte `/`, filtres, application de `web.xml` |
| **Kerckhoffs Security** | Authentification (Basic, realm `todo`) et décision d'autorisation |
| **Cassini REST** | JAX-RS, servi comme une servlet de Foy (`cassini-servlet`, `vidocq.rest.mode=auto`) |
| **Champollion JSON-B** | (Dé)sérialisation JSON, fournisseur d'entités par défaut |
| **Vauban CDI** | Injection de dépendances, beans `@ApplicationScoped` |
| **vidocq-runtime-junit** | Tests avec `@VidocqTest` |

## Reprendre le projet en local

### Prérequis

- **Java 25 minimum** (Temurin recommandé) : la CLI refuse de lancer un projet sur une JVM plus ancienne, et `vidocq doctor` le signale.
- **Maven** : pas besoin de l'installer, le wrapper `./mvnw` du projet fournit la bonne version.

### Étapes

1. **Installer la commande `vidocq`** (voir la [documentation officielle](https://doc.vidocq.dev/vidocq/dev/getting-started)) :

   ```bash
   # macOS / Linux : dernière version publiée
   curl -fsSL https://vidocq.dev/install.sh | sh

   # Windows (PowerShell)
   irm https://vidocq.dev/install.ps1 | iex
   ```

   Le script installe la CLI dans `~/.vidocq/cli/<version>` et ajoute un lanceur `vidocq` au `PATH`. Pour une version précise : `VIDOCQ_VERSION=<version>`. Ce projet utilise le runtime `0.5.0`.
   Vérification : `vidocq version`.

2. **Cloner le dépôt** :

   ```bash
   git clone <url-du-depot>
   ```

3. **Aller dans le dossier** et **générer la configuration de l'IDE cible**. Le dossier `.vscode/` et `target-ide/` ne sont pas versionnés (voir `.gitignore`), il faut donc les régénérer :

   ```bash
   cd todo

   vidocq vscode      # VS Code : tâches dev / run / test et configuration de debug
   vidocq idea        # IntelliJ IDEA : configurations todo (dev), (run), (debug)
   vidocq eclipse     # Eclipse : configurations de lancement
   ```

   Chaque commande a son équivalent Maven (`./mvnw vidocq:vscode`, `vidocq:idea`, `vidocq:eclipse`). Lancez l'application avec ces configurations ou avec `vidocq dev`, pas avec le bouton **Run** de l'IDE : une partie du code est générée par le build Maven.

4. **Installer les dépendances avec Maven** :

   ```bash
   ./mvnw dependency:resolve
   ```

5. **Vérifier l'état du projet** (JVM, machine, projet) :

   ```bash
   vidocq doctor
   ```

6. **Lancer le serveur de dev** (redémarrage à chaque modification, console de dev) :

   ```bash
   vidocq dev
   ```

   L'application écoute sur http://localhost:8080 (voir les exemples `curl` ci-dessous). Pour déboguer sans configuration d'IDE, attachez un débogueur distant au port `5005`.

## Démarrage rapide

### Avec la CLI Vidocq

| Commande | Effet |
|---|---|
| `vidocq dev` | Lance l'application et la relance à chaque modification, avec la console de dev |
| `vidocq test` | Lance les tests à chaque modification |
| `vidocq build` | Construit la distribution sous `target/` |
| `vidocq build jlink` | Construit une image runtime autonome |
| `vidocq extension add <id>` | Ajoute une extension (`vidocq extension list --available`) |
| `vidocq doctor` | Vérifie la machine et le projet |

### Avec Maven seul

| Commande | Effet |
|---|---|
| `./mvnw vidocq:dev` | Lance l'application et la relance à chaque modification |
| `./mvnw test` | Lance les tests |
| `./mvnw package` | Construit la distribution : `target/todo-<version>/bin/todo.sh` la démarre |

### Essayer l'API

```
curl http://localhost:8080/hello                      # public
curl -u admin:admin http://localhost:8080/products    # rôle admin requis
curl -u user:user http://localhost:8080/products      # 403
curl http://localhost:8080/products                   # 401

# Création puis suppression (admin)
curl -u admin:admin -X POST -H 'Content-Type: application/json' \
     -d '{"name":"Widget","price":9.9}' http://localhost:8080/products   # 201
curl -u admin:admin -X DELETE http://localhost:8080/products/1           # 204
```

Configuration : `src/main/resources/vidocq.properties`.

## Schémas d'architecture

Les schémas ci-dessous sont générés par les skills **Archify**. Leurs sources et sorties se trouvent dans `.archify/`. Il faut les régénérer avec ces skills quand l'architecture change.

### Cas 1 : sans servlet

Les ressources REST sont servies par Cassini et la sécurité est portée par l'annotation `@RolesAllowed` sur les ressources. Cette piste n'est pas mise en œuvre dans ce projet (le schéma ci-dessous est une vue de principe : il affiche encore l'authentification Basic au lieu de JWT).

Pour que `@RolesAllowed` ait un effet, il faut l'extension **`jwt-cervantes`** (MicroProfile JWT Auth) :

```bash
vidocq extension add jwt-cervantes
# ou : ./mvnw vidocq:add-extension -Dextensions=jwt-cervantes
```

- dépendance Maven : `io.vidocq.runtime.extensions.microprofile:vidocq-runtime-cervantes-jwt-extension` ;
- `module-info.java` : `requires io.vidocq.runtime.extensions.microprofile.cervantes;` ;
- la commande ajoute aussi l'extension Config (`vidocq-runtime-ravel-config-extension`) et Cassini REST si elle manque ;
- sans clé déclarée dans `vidocq.properties`, aucun jeton n'est lu.

Voir la [documentation Cervantes](https://doc.vidocq.dev/cervantes/dev/integration).

![Architecture sans servlet](docs/architecture-de-l-application-todo-vidocq-0-5-0-light.svg)

### Cas 2 : avec servlets et `web.xml` (état actuel du projet)

La sécurité est activée par `src/main/resources/WEB-INF/web.xml`, appliqué par Foy et décidé par Kerckhoffs.

![Architecture avec servlets et web.xml](docs/architecture-de-l-application-todo-vidocq-0-5-0-light-v3.svg)

Ce que contient `web.xml` :

- un `security-constraint` sur `/products` et `/products/*`, réservé au rôle `admin` (avec le `security-role` correspondant) ;
- une `error-page` par code HTTP (400, 401, 403, 404, 405, 406, 409, 415, 422, 500, 503), servie par `ErrorStatusServlet` sur `/errors/<code>` : statut seul, sans corps HTML.

Points à retenir :

- Kerckhoffs décide à partir des contraintes de `web.xml`. Dans ce mode, `@RolesAllowed` sur les ressources REST **n'est pas lu**.
- L'authentification est Basic (realm `todo`), avec les utilisateurs `admin/admin` et `user/user` en mémoire (`SecurityConfig`).
- `/hello` reste public.

#### Pourquoi la classe `TodoApplication`

```java
@ApplicationPath("/")
public class TodoApplication extends Application {
}
```

Passer par les servlets et `web.xml` a nécessité d'ajouter cette classe. Cassini est servi comme une servlet de Foy sur le chemin donné par `@ApplicationPath` : il faut ce point d'entrée JAX-RS pour que les contraintes de `web.xml` et les filtres de Foy s'appliquent aux routes REST.

Ce cas a aussi ajouté ces dépendances dans le `pom.xml` :

- `vidocq-runtime-foy-servlet-extension`
- `vidocq-runtime-kerckhoffs-security-extension`
- `cassini-servlet`

## Structure du projet

```
.
├── pom.xml
├── docs/                                  schémas d'architecture (générés par Archify)
├── src/main/java/
│   ├── module-info.java
│   └── com/acme/todo/
│       ├── TodoApplication.java           point d'entrée JAX-RS (@ApplicationPath("/"))
│       ├── HelloResource.java             GET /hello
│       ├── product/
│       │   ├── Product.java               produit (record)
│       │   ├── CreateProductRequest.java  corps du POST /products (record)
│       │   └── ProductResource.java       GET, GET /{id}, POST, DELETE /{id} sur /products
│       └── security/
│           ├── SecurityConfig.java        authentification Basic, utilisateurs en mémoire
│           └── ErrorStatusServlet.java    pages d'erreur sans corps (/errors/<code>)
├── src/main/resources/
│   ├── vidocq.properties                  configuration (port, rest.mode)
│   └── WEB-INF/web.xml                    contraintes de sécurité et pages d'erreur
└── src/test/java/com/acme/todo/
    ├── HelloResourceTest.java
    └── ProductResourceTest.java
```

## Tests

```
./mvnw test
```

`@VidocqTest` démarre l'application pour la classe de test et l'arrête après le dernier test. `ProductResourceTest` couvre notamment : 401 sans authentification (avec l'en-tête `WWW-Authenticate`), 403 pour un non-admin, réponses d'erreur sans corps HTML, 404, 415, la création, la lecture et la suppression d'un produit par un admin sur `/products`, et `/hello` qui reste public.

## Documentation

https://doc.vidocq.dev/vidocq/
