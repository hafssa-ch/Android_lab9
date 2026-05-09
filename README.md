# 🎓 Lab 9 - Consommer un Web Service PHP 8 depuis une application Android avec Volley

## 📱 Contexte du projet

Ce laboratoire a pour objectif de développer une application mobile Android permettant de gérer une liste d’étudiants en consommant un **Web Service REST** développé en **PHP 8**.

L’application communique avec le serveur via la bibliothèque **Volley** et parse les réponses JSON avec **Gson**.

---

# ✨ Fonctionnalités

- ➕ Ajouter un étudiant
- 📋 Afficher la liste des étudiants
- ✏️ Modifier un étudiant
- 🗑️ Supprimer un étudiant
- 🔄 Actualisation automatique après chaque opération
- 📱 Interface moderne avec `RecyclerView`
- 🌐 Communication HTTP avec Web Service PHP
- 📦 Conversion JSON avec Gson

---

# 🛠️ Technologies utilisées

| Backend | Frontend Android |
|----------|------------------|
| PHP 8 | Java |
| MySQL | Volley |
| Apache / XAMPP | Gson |
| JSON | RecyclerView |
| PDO | Android Studio |

---

# 📂 Structure du projet

## 📁 Backend PHP

```text
Android9/
│
├── classes/
│   └── Etudiant.php
│
├── connexion/
│   └── Connexion.php
│
├── dao/
│   └── IDao.php
│
├── service/
│   └── EtudiantService.php
│
└── ws/
    ├── createEtudiant.php
    ├── loadEtudiant.php
    ├── updateEtudiant.php
    └── deleteEtudiant.php
```

---

## 📁 Frontend Android

```text
app/
└── src/
    └── main/
        ├── java/com/example/lab_9/
        │
        ├── MainActivity.java
        ├── AddEtudiantActivity.java
        ├── ListEtudiantActivity.java
        ├── EditEtudiantActivity.java
        │
        ├── beans/
        │   └── Etudiant.java
        │
        ├── adapters/
        │   └── EtudiantAdapter.java
        │
        └── utils/
            └── NetworkUtils.java
```

---

# 🚀 Installation et exécution

# 1️⃣ Prérequis

Avant de commencer, installer :

- Android Studio
- XAMPP
- Java JDK 11+
- Postman (optionnel)
- Un téléphone Android ou un émulateur

---

# 2️⃣ Configuration du serveur XAMPP

## ▶️ Étape 1 : Démarrer Apache et MySQL

Ouvrir XAMPP puis démarrer :

- Apache
- MySQL

---

## ▶️ Étape 2 : Créer la base de données

Ouvrir :

```text
http://localhost/phpmyadmin
```

Puis exécuter :

```sql
CREATE DATABASE school1;

USE school1;

CREATE TABLE Etudiant(
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(50),
    prenom VARCHAR(50),
    ville VARCHAR(50),
    sexe VARCHAR(10)
);
```

---

## ▶️ Étape 3 : Ajouter le projet PHP

Copier le dossier :

```text
Android9
```

dans :

```text
C:\xampp\htdocs\
```

---

## ▶️ Étape 4 : Tester le Web Service

Ouvrir :

```text
http://localhost/Android9/ws/loadEtudiant.php
```

Résultat attendu :

```json
[]
```

ou une liste JSON des étudiants.

---

# 📱 Configuration Android

# 1️⃣ Ajouter la permission Internet

Dans :

```text
AndroidManifest.xml
```

Ajouter :

```xml
<uses-permission android:name="android.permission.INTERNET"/>
```

---

# 2️⃣ Autoriser HTTP

Dans la balise `<application>` :

```xml
<application
    android:usesCleartextTraffic="true"
    ... >
</application>
```

---

# 3️⃣ Ajouter les dépendances

Dans :

```text
build.gradle (Module: app)
```

Ajouter :

```gradle
dependencies {

    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'

    implementation 'com.android.volley:volley:1.2.1'
    implementation 'com.google.code.gson:gson:2.10.1'

    implementation 'androidx.recyclerview:recyclerview:1.3.2'

    testImplementation 'junit:junit:4.13.2'
}
```

Puis cliquer sur :

```text
Sync Now
```

---

# 4️⃣ Configurer l’adresse IP

Dans :

```java
private static final String BASE_URL =
"http://192.168.1.5/Android9/ws/";
```

⚠️ Remplacer l’adresse IP par l’adresse IP de votre PC.

Pour obtenir votre IP :

```text
ipconfig
```

---

# ▶️ Exécution du projet

## 📌 Étapes

- Connecter un téléphone Android
  ou
- Lancer un émulateur Android

Puis :

```text
Run ▶️
```

L’application sera installée automatiquement.

---
# 📱 Fonctionnement de l’application

## ➕ Ajout

L’utilisateur saisit :

- Nom
- Prénom
- Ville
- Sexe

Puis clique sur :

```text
Ajouter
```

Les données sont envoyées via Volley au Web Service PHP.

---

## 📋 Affichage

Les étudiants sont chargés depuis MySQL puis affichés dans un `RecyclerView`.

---

## ✏️ Modification

Un clic sur un étudiant ouvre une fenêtre de modification.

---

## 🗑️ Suppression

Une boîte de confirmation apparaît avant suppression.

---

# 👨‍💻 Auteurs

| Informations | Détails |
|--------------|----------|
| Étudiant | Hafssa CHKOUKED |
| Encadrant | Pr.Lachgar |
| Module | dev web et mobile 2 |
| Année | 2025 - 2026 |

---



# ✅ Résultat final



https://github.com/user-attachments/assets/5f3e492d-5d04-4140-bcde-cc6cfe6306af



---

