# TP-27 : Tests de Charge et Observabilité - Architecture Microservices Résiliente

> **Auteur** : Zineb  
> **Date** : Décembre 2024  
> **Technologies** : Spring Boot 3.x, Resilience4j, Docker, MySQL, Actuator

## 📖 Présentation du Projet

Ce projet met en œuvre une architecture microservices complète démontrant les concepts avancés de :
- **Tests de charge** avec requêtes parallèles
- **Verrouillage pessimiste** au niveau base de données
- **Tolérance aux pannes** avec Resilience4j (Retry, CircuitBreaker, Fallback)
- **Observabilité** via Spring Boot Actuator

## 🏛️ Architecture Technique

```
                    ┌─────────────────────────────┐
                    │      MySQL Database         │
                    │   (bibliotheque_zineb)      │
                    │        Port: 3306           │
                    └──────────────┬──────────────┘
                                   │
          ┌────────────────────────┼────────────────────────┐
          │                        │                        │
    ┌─────▼─────┐           ┌──────▼──────┐          ┌──────▼──────┐
    │  Book     │           │   Book      │          │   Book      │
    │ Service 1 │◄─────────►│  Service 2  │◄────────►│  Service 3  │
    │ Port:8081 │           │  Port:8083  │          │  Port:8084  │
    └─────┬─────┘           └──────┬──────┘          └──────┬──────┘
          │                        │                        │
          └────────────────────────┼────────────────────────┘
                                   │
                         ┌─────────▼─────────┐
                         │ Pricing Service   │
                         │   (Tarification)  │
                         │    Port: 8082     │
                         │  [Instable 25%]   │
                         └───────────────────┘
```

## 📋 Composants

### Service de Gestion des Livres (book-service)
- **Instances** : 3 répliques pour haute disponibilité
- **Ports** : 8081, 8083, 8084
- **Base de données** : MySQL avec verrouillage pessimiste
- **Fonctionnalités** :
  - CRUD complet sur les ouvrages
  - Gestion des emprunts avec décrémentation atomique du stock
  - Communication résiliente avec le service de tarification

### Service de Tarification (pricing-service)
- **Port** : 8082
- **Comportement** : Simule une instabilité (25% d'échecs aléatoires)
- **Objectif** : Tester les mécanismes de résilience

### Base de Données MySQL
- **Port** : 3306
- **Base** : `bibliotheque_zineb`
- **Utilisateur** : `zineb_user`
- **Mot de passe** : `zineb_mdp_2024`

## 🖼️ Captures d'écran - Démonstration

### Démarrage des Services
![alt text](image-5.png)
![alt text](image-6.png)

### Test de Charge : 50 Emprunts Parallèles
![alt text](image-7.png)
![alt text](image-8.png)

### Vérification de l'Intégrité du Stock (Preuve du Verrouillage)
![alt text](image-9.png)

### Résilience sous Charge : Fallback Actif
![alt text](image-10.png)
![alt text](image-11.png)
![alt text](image-12.png)
![alt text](image-13.png)

## 🚀 Guide de Démarrage

### Prérequis
- Docker Desktop (installé et démarré)
- Java 21 (pour développement local)
- Maven 3.9+ (wrapper inclus)

### Lancement Rapide

```powershell
# Démarrer tous les services
docker-compose up -d --build

# Vérifier l'état des conteneurs
docker-compose ps

# Suivre les logs en temps réel
docker-compose logs -f
```

### Initialisation des Données

```powershell
# Initialiser la base avec des livres de test
curl -X POST http://localhost:8081/api/books/initialiser
```

### Arrêt des Services

```powershell
# Arrêter les services
docker-compose down

# Arrêter et supprimer les volumes (reset complet)
docker-compose down -v
```

## 🧪 Tests de Charge

### Scripts Disponibles

#### PowerShell (Windows)
```powershell
.\loadtest.ps1 -BookId 1 -Requests 50
```

#### Bash (Linux/Mac/WSL)
```bash
chmod +x loadtest.sh
./loadtest.sh 1 50
```

### Interprétation des Résultats

Avec un stock initial de 10 exemplaires et 50 requêtes :

| Code HTTP | Signification | Nombre Attendu |
|-----------|---------------|----------------|
| **200** | Emprunt réussi | ~10 |
| **409** | Stock épuisé (normal) | ~40 |
| **Autre** | Erreur technique | 0 |

> Le verrouillage pessimiste garantit que le stock ne devient **jamais négatif**, même sous forte charge concurrente.

## 🔧 Configuration Resilience4j

```yaml
resilience4j:
  retry:
    instances:
      tarification:
        maxAttempts: 4
        waitDuration: 350ms
  circuitbreaker:
    instances:
      tarification:
        slidingWindowSize: 12
        failureRateThreshold: 45
        waitDurationInOpenState: 12s
```

### Comportement

1. **Retry** : 4 tentatives avec 350ms entre chaque
2. **Circuit Breaker** : S'ouvre après 45% d'échecs sur 12 appels
3. **Fallback** : Retourne un tarif par défaut (29.99€) si le service est indisponible

## 📡 Endpoints API

### Book Service

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | `/api/books` | Liste tous les ouvrages |
| GET | `/api/books/{id}` | Détail d'un ouvrage |
| POST | `/api/books` | Créer un ouvrage |
| PUT | `/api/books/{id}` | Modifier un ouvrage |
| DELETE | `/api/books/{id}` | Supprimer un ouvrage |
| POST | `/api/books/initialiser` | Initialiser les données |
| POST | `/api/books/{id}/emprunter` | Emprunter un livre |

### Pricing Service

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | `/api/prices/{bookId}` | Obtenir le tarif |
| GET | `/api/prices/status` | Vérifier le status |

### Actuator (Observabilité)

- **Health** : `http://localhost:8081/actuator/health`
- **Metrics** : `http://localhost:8081/actuator/metrics`
- **Info** : `http://localhost:8081/actuator/info`

## 🐛 Dépannage

### Services ne démarrent pas
```powershell
docker-compose logs
docker-compose down -v
docker-compose up -d --build
```

### Erreur de connexion MySQL
```powershell
# Vérifier que MySQL est healthy
docker-compose ps

# Accéder au shell MySQL
docker exec -it tp27-zineb-mysql mysql -u zineb_user -pzineb_mdp_2024 bibliotheque_zineb
```

### JAR corrompu
```powershell
cd book-service
.\mvnw.cmd clean package -DskipTests
cd ..
docker-compose build --no-cache book-service-1
docker-compose up -d
```

## 📚 Stack Technologique

| Composant | Version |
|-----------|---------|
| Spring Boot | 3.2.x |
| Java | 21 |
| Resilience4j | 2.2.0 |
| MySQL | 8.0 |
| Docker | Latest |
| Maven | 3.9.x |

## 📝 Concepts Clés Démontrés

1. **Verrouillage Pessimiste** : `@Lock(PESSIMISTIC_WRITE)` empêche les conditions de course
2. **Retry Pattern** : Tentatives automatiques en cas d'échec temporaire
3. **Circuit Breaker** : Protection contre les cascades de pannes
4. **Fallback** : Dégradation gracieuse du service
5. **Health Checks** : Vérification automatique de l'état des services
6. **Multi-Instance** : Scalabilité horizontale avec 3 répliques

---

**TP-27** - Tests de Charge et Observabilité  
*Projet réalisé par Zineb - Décembre 2024*
