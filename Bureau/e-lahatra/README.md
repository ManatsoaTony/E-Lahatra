# E-Lahatra
Spring Boot 3.3 · Java 17 · Thymeleaf · JPA · MySQL (XAMPP)

## Lancer
1. Démarrer MySQL dans XAMPP (la base `elahatra` est créée automatiquement).
2. Adapter `src/main/resources/application.properties` si le mot de passe root MySQL n'est pas vide.
3. `mvn spring-boot:run` (ou lancer `ElahatraApplication` depuis l'IDE).
4. Ouvrir http://localhost:8080

Si la base contient l'ancienne démo (lignes 101 à 104), elle est remplacée automatiquement
par les lignes 127, 128 et 184 au premier démarrage.

## Accès
- Passagers : http://localhost:8080/lignes
- Agents : http://localhost:8080/agent/login (adresse non liée depuis les pages publiques)

Le compte agent est créé au premier démarrage à partir de `elahatra.agent.identifiant` et
`elahatra.agent.mot-de-passe` (`application.properties`). Le mot de passe est enregistré haché (BCrypt).
Pour le changer : définir les variables d'environnement `ELAHATRA_AGENT_ID` et `ELAHATRA_AGENT_PASSWORD`,
puis supprimer la ligne de la table `agent` avant de relancer.
