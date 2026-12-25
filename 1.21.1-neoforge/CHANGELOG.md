# TwentySix Backport — NeoForge 1.21.1

## 1.4.0

### Ajouts
- Chaque recette se débloque dans le livre de recettes avec ses ingrédients.

## 1.3.2

### Corrections
- Le bibliothécaire de niveau maître ne vend plus d'étiquette : il vend des bougies, comme en 26.1.
- Un coussin frappé par la foudre laisse son objet au sol au lieu de le perdre.
- Le cube de soufre avale le béton, le béton en poudre, la terre cuite émaillée et la mousse.

## 1.3.1

### Corrections
- La recette des planches de peuplier fonctionne.
- La couche extérieure du bébé noyé est correctement animée.

## 1.3.0

### Ajouts : Tiny Takeover (26.1)
- Pissenlit doré (pousse, pot, teinture jaune, ragoût suspect) : utilisé sur un bébé, il bloque sa croissance ;
  un second usage la relance.
- Nouveaux modèles et textures des bébés de 36 mobs (cochon, vache, mouton, loup, chat, cheval, villageois,
  zombie, piglin, Frostbite…), avec colliers, laine, marques et tenues par biome.
- Sons des bébés (porcelet, veau, poussin, chaton, poulain, chiot) et variantes de sons (cochon mini et gros,
  vache maussade, poule difficile, chat royal).
- Trompette : un bloc de note posé sur du cuivre (selon son oxydation) joue de la trompette.
- Recette de l'étiquette, étiquettes retirées des butins du manoir et de la cité antique, bibliothécaire maître
  (bougies), marchand ambulant (pissenlit doré, étiquette), 21 recettes de tailleur de pierre pour la deepslate et
  la pierre, chevaux squelettes et zombies qui ne fuient plus, bébé ours polaire qui n'attaque plus les renards.

### Différences avec 26.1
- Pas de pépite de cuivre en 1.21.1 : la recette de l'étiquette accepte les pépites de fer et d'or.
- Les bébés ne montrent pas leur armure ; le bébé renard ne montre pas l'objet qu'il tient.
- Certains bébés (axolotl, lapin, cheval, loup…) ont une animation simplifiée.
- Pas de nouveau modèle pour le bébé renifleur ; calmars et dauphins n'ont pas de bébés en 1.21.1.
- Les boîtes de collision des bébés ne changent pas.
- Détails techniques : `PORTAGE_NOTES.md`.

## 1.2.0

### Ajouts : Wilderness Bound (26.3)
- Bois de peuplier (famille complète, panneaux, bateaux), feuilles rouges, orange et jaunes avec feuilles qui tombent,
  pousse de peuplier.
- Buisson rouge, polypore (champignon de tronc, rebondissant), lit de paille (ne fixe pas le point de réapparition,
  se défait au réveil), 16 coussins posables où l'on peut s'asseoir.
- Biome Forêt ambrée : peupliers des trois couleurs, arbres tombés, terre grossière en taches.
- Campements abandonnés dans 17 biomes (tentes, tonneaux, coffres, coffre secret) et cartes de campement.
- Marchand ambulant (bûches, pousses, polypores), ragoûts avec deux champignons quelconques, statistique
  « Nuits passées dans un lit de paille ».

### Différences avec 26.3
- Pas de campement du jardin pâle ni de feuilles mortes (absents de la 1.21.1).
- Les cartes utilisent la croix blanche au lieu des nouvelles icônes de 26.3.
- Le sac (bundle) des butins est remplacé par du cuir ; les objets en cuivre et les lances par leurs équivalents
  en pierre, en maille ou en fer.
- Détails techniques : `PORTAGE_NOTES.md`.

## 1.1.0

### Ajouts : Chaos Cubed (26.2)
- Blocs de soufre et de cinabre (26 blocs), pointe de soufre, soufre concentré (gaz nocif, geysers).
- Cube de soufre : avale un bloc, 13 archétypes (rebond, glisse, flottaison, explosion, chaleur, froid), seau,
  tonte, distributeur, bébés.
- Biome Sulfur Caves : bandes de soufre et de cinabre, mares, pointes, sources en surface, musique.
- Disque Bounce (mineshafts des Sulfur Caves), pointes chez le marchand ambulant, lits qui rebondissent à 0,75,
  progrès « Ça va péter ! ».

### Différences avec 26.2
- Les nouveaux attributs de physique de 26.2 ne s'appliquent qu'au cube de soufre.
- Le progrès « Aventurier dans l'âme » n'inclut pas les Sulfur Caves (progrès vanilla non modifié).
- Détails techniques : `PORTAGE_NOTES.md`.

## 1.0.0

### Ajouts : Deep Freeze (26.4)
- Blocs de glace, glaçons, cristal de glace, soulshale ciselé ; gel, boule de glace, Frostbite.
- Biome Ice Caves ; disque Flurry ; playlist du jukebox ; petits changements vanilla.

### Différences avec 26.4
- Quelques sons absents de la version 1.21.1 utilisent un son vanilla proche.
- Détails techniques : `PORTAGE_NOTES.md`.
