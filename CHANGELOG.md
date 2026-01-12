# Description des modifications principales du projet.

## Première release

### Dans le repertoire model
Création des classes:
-Position
-Worm
-Team
-Projectile
-Tour
-Test
-Game

 -maps/Ground
 -maps/MainMap
 -maps/Map
 -maps/Obstacles<br>
 
 Base du projet avec Maven, structure MVC, creation du modèle, .gitignore et un README pour tout expliquer.<br>
 Ajout d'une Classe GameTerminal qui simule une partie:
Champs: une map, un verre et un boolean inwater(permet de voir si le verre tombe dans l'eau)
tant que inwater est faux on deplace le verre qui est par la suite réajouter dans la map puis réafficher dans le terminal<br>

### Dans le repertoire view:
Création des classes:
GameWindow
MainMenuPanel
SplashScreenPanel
Création de la fenêtre principale GameWindow

Ajout de l’écran d’introduction SplashScreen avec barre de chargement
Transition automatique Splash → Menu principal
Ajout du MainMenuPanel (Nouvelle partie, Charger, Options, Quitter)
Ajout de la classe Main.java (point d’entrée du programme)
Organisation du package worms.view.gui

Mise en place d’une structure claire pour étendre la GUI<br>

## Deuxième release
### Pour le jeu version console

ajout de GameLoop.java qui simule une partie avec plusiers verres où on peut <br>
-se deplacer <br>
-tirer <br>
-passer son tour <br>
-Sauvegarder <br>


## Troisième release
-Ajout d'un système de point par tour


## Quatrième release

-activation des settings
-ajout des équipes dans l'écran de jeu
-mis en place du tir de Projectile
-Mise en place d'un système de score

## Cinquième release

- Mise en place du système de sauvegarde/charge de jeu
- Mise en place de l'inventaire
- Mise en place système tour par tour
- Mise en place de l'inventaire
- Affichage des pvs
- Affichage du verre actif
- Affichage Score