Pour documenter les décisions de conception importantes.

##Fonctionement du système tour à tour:
- Soit deux équipe, nous avons décider que la première équipe à commencer est la première. 
Le premier verre à commencer un tour sera le premier verre de cette équipe.Quand ce verre fini son tour on passe au verre suivant de son équipe et ainsi de suite.
Quand tout les verres de la première équipe on jouer c'est au tour de la deuxième.

##système de sauvegarde:

- La page de sauvegarde/chargement contient 4 sauvegarde pouvant être vide ou non. On peut quitter le jeu ou revenir à l'écran d'acceuil depuis cette page.

##Manière dont les verres sont disposés dans la map:
- On selectionne une postion par équipe où l'on sait que le verre ne vont pas tomber dans l'eau puis on initilise la position de ces verres de manière aléatoire
mais proche de la position de départ.

##Données manipulable depuis les paramètres:
- Les données manipulable depuis les paramètres sont: la durée d'un tour(allant de 10 secondes à 45 seconds),le nombre de verres par équipe (allant de 1 à 8) et la taille de la map.

##Affichage des points de vie:
- Nous avons décider de réprésenter les points de vie d'un verre sous la forme de chiffres planant au dessus du verre.
Ce chiffre sera bleu pour les verres d'une équipe et rouge pour l'autre.Ainsi celà permettra aussi de distinguer les verres de chaque équipe.