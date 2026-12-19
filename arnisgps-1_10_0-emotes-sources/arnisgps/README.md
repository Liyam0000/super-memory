# Arnis GPS — Forge 1.20.1 (client-side)

Mini-carte GPS + grande carte (satellite ou plan) avec votre position en temps réel, calée sur une map générée par Arnis.

## Compiler (une seule commande, tout est téléchargé automatiquement)
Prérequis : **JDK 17** (Forge 1.20.1 / Gradle 8.1.1 ne tournent pas sous Java 21).

    Windows :  gradlew.bat build
    Linux/Mac: ./gradlew build

Le jar est dans `build/libs/arnisgps-forge-1.20.1-1.10.0.jar` → à copier dans `.minecraft/mods/` (Forge 1.20.1, 47.x).

Sans rien installer : poussez ce dossier sur un dépôt GitHub, l'onglet *Actions* → "Build mod" produit le jar en artefact.

## Touches par défaut (v1.8)
Aucune touche par défaut n'utilise Z Q S D ni I K J L U P B N Y H (pour ne pas gêner la marche et les véhicules MTS), et aucune ne demande de pavé numérique. Tout reste modifiable dans Options → Contrôles → Arnis GPS.

| Touche | Action |
|---|---|
| `M` | Grande carte |
| `O` | Mini-carte : afficher/masquer |
| `R` | Fond de carte (satellite / plan / sombre) |
| `X` | Ajouter une balise ici |
| `C` | Pilote automatique (voiture Automobility) : activer/désactiver |
| `=` | Roue d'emotes (clic ou touches 1 à 8) |
| `,` / `.` / `;` | Radio : allumer-éteindre / station suivante / station précédente |
| (non assignée) | Compteur journalier : remise à zéro (Options → Contrôles → Arnis GPS) |
| `G` / `V` | Mode d'itinéraire / mini-carte qui tourne |
| Page précédente / suivante | Zoom de la mini-carte |
| `F9` / `F10` / `F8` / `F7` | Panneau FPS / fuseau horaire / profil d'optimisation / distance de rendu auto |
| `F6` / `Fin` | Manette : réglages / activer-désactiver |

(Sur un portable, les touches F et Page demandent parfois la touche Fn.) 

Si vous aviez déjà lancé le jeu avec une ancienne version, Minecraft garde vos anciennes touches : Options → Contrôles → touche « Réinitialiser » (ou « Tout réinitialiser »).

## Pilote automatique (voitures Automobility)
1. Choisissez une destination sur la grande carte (`M`), l'itinéraire se calcule.
2. Montez dans une voiture Automobility (vous devez être au volant).
3. Appuyez sur `C` : la voiture suit l'itinéraire toute seule, ralentit dans les virages et s'arrête à l'arrivée.
4. `C` de nouveau, ou descendre de la voiture (Maj), coupe le pilote. Vous pouvez ouvrir la carte pendant que la voiture roule.
5. Pendant le pilote, un panneau en haut au centre de l'écran montre la flèche de la prochaine manoeuvre, la distance avant de tourner, la rue, puis la distance restante, la durée et la vitesse.

Réglage : `autopilotMaxKmh` dans `config/arnisgps-client.toml` (50 km/h par défaut). Tout est côté client : rien à installer sur le serveur, et Automobility n'est pas modifié (ArnisGPS reconnaît la voiture par son identifiant `automobility:automobile`).

## Manette (Switch Pro, Joy-Con, Xbox, PlayStation...)
Branchez la manette (USB ou Bluetooth) : elle est détectée toute seule (message « Manette connectée »). **`F6`** ouvre l'écran de réglage : chaque ligne est un bouton de la manette, elle s'allume en vert quand vous appuyez dessus, un clic permet de choisir son action.

Deux profils de boutons, choisis automatiquement : **À pied** et **En véhicule** (dès que vous êtes assis dans un véhicule, MTS compris).

| Manette | À pied | En véhicule |
|---|---|---|
| Stick gauche | marcher (poussé à fond = **courir**) | volant (gauche/droite) |
| Stick droit | caméra | caméra |
| ZR / ZL | attaquer / utiliser | accélérer / frein-marche arrière |
| Bouton bas (Switch B) | sauter | sauter (frein à main selon le mod) |
| Bouton droite (Switch A) | lâcher | se baisser / descendre |
| L / R | objet précédent / suivant | rien |
| L3 / R3 | courir / se baisser | rien / changer de caméra |
| Croix | caméra, carte GPS, mini-carte, chat | caméra, carte GPS, mini-carte |
| + | menu pause | menu pause |

Pour chaque bouton, l'action peut être : une action prévue (avancer, sauter, inventaire...), **n'importe quelle touche des Contrôles du jeu** (y compris celles d'un autre mod comme MTS) ou **une touche du clavier simulée** (cliquer « Simuler une touche du clavier » puis appuyer sur la touche voulue). Pour piloter une voiture MTS, réglez donc d'abord les touches dans MTS, puis associez chaque bouton de la manette à la touche correspondante dans l'onglet « En véhicule ».

Fichier de config : `config/arnisgps-gamepad.toml` (sensibilité, zone morte, seuil de course, inversion Y, tous les boutons des deux profils). Si la manette est détectée mais « non reconnue », collez sa ligne de mapping SDL dans `sdlMappings`, ou passez par Steam Input.

Limites : la manette ne pilote que le jeu en vue normale (pas les menus ni l'inventaire : utilisez la souris pour les menus), et les véhicules dont le mod lit directement le clavier sans passer par les touches de Minecraft/Forge peuvent ignorer les touches simulées : utilisez alors le réglage manette intégré de ce mod.

## Utilisation
- `M` : grande carte (glisser = déplacer, molette = zoom, clic droit = copier lat/lon, **Maj + clic droit = définir une destination**, `C`/Espace = recentrer)
- `O` : afficher/masquer la mini-carte (bas à droite)
- `R` : fond de carte **Satellite → Plan → Plan sombre** (sur la grande carte : bouton Satellite | Plan en bas à droite)
- `V` : mini-carte qui tourne avec vous (comme un GPS) ou nord toujours en haut
- `Page précédente` / `Page suivante` : zoom de la mini-carte
- metadata.json : lu dans le dossier du monde solo, sinon `config/arnisgps/metadata.json`, sinon la version embarquée (celle fournie).
- Config : `config/arnisgps-client.toml` (style, taille, zoom, rotation, retina, URL de tuiles perso, décalage X/Z, cache).

## Mini-carte GPS
- Cadre arrondi sombre avec ombre, point bleu + cône de direction, halo pulsant, "N" posé sur le cadre.
- Pastille de coordonnées ; avec une destination : pointillés + épingle (ou flèche sur le bord si hors champ) et distance. La destination s'efface toute seule à moins de 6 m.
- Chargement léger : aucune tuile préchargée, 1 thread, file prioritaire (centre d'abord), décodage hors du thread de rendu, cache disque 14 jours, tuile parente agrandie en attendant la vraie, puis fondu.
- Pastilles : fond de carte (SATELLITE/PLAN), coordonnées, vitesse (km/h), distance + heure d'arrivée estimée à *votre* vitesse.

## Itinéraire sur les rues
Maj + clic droit sur la grande carte : l'itinéraire est calculé (service OSRM public de FOSSGIS, basé sur OpenStreetMap, **connexion internet requise**) et tracé en bleu sur la mini-carte et la grande carte. La pastille affiche la distance restante le long de la route ; si vous vous écartez de plus de 45 m, il est recalculé. En cas d'échec du service : repli sur la ligne droite. Mode (`FOOT`/`BIKE`/`CAR`) ou URL OSRM perso dans la config (`routeMode`, `customRouteUrl`). Le serveur public est gratuit mais sans garantie : usage raisonnable.

## GPS complet
- **Recherche** : champ en haut de la grande carte (`M`) : tapez un lieu/une adresse + Entrée (Nominatim/OSM, limité à la zone de la carte) → destination + itinéraire.
- **Guidage** : carte « prochaine manoeuvre » (flèche, distance, consigne, nom de rue) au-dessus de la mini-carte, distance restante + durée estimée, tracé qui se « consomme » au fil du trajet.
- `G` : mode d'itinéraire à pied / vélo / voiture (recalcul immédiat).

## Version 1.7 — choix du trajet
- Sur la grande carte (`M`), dès qu'une destination est définie, le panneau **Trajets** propose plusieurs itinéraires (durée, distance, autoroute, péage, route principale). Cliquez sur une carte du panneau ou sur un tracé gris pour le suivre.
- Interrupteurs **Éviter les autoroutes**, **Éviter les péages**, **Passer par les villes** (mémorisés). Ce sont des préférences : le moteur peut quand même emprunter une autoroute s'il ne trouve pas d'autre passage ; le trajet est alors signalé en orange. Les interrupteurs ne concernent que la voiture.
- Moteur : Valhalla (serveur public FOSSGIS, 1 requête par seconde au maximum). S'il est indisponible, repli sur OSRM avec un seul trajet, options ignorées (signalé dans le panneau). Une `customRouteUrl` renseignée désactive Valhalla.
- Durée et distance affichées : estimations du moteur pour le monde réel, sans trafic.
- Transitions sur les panneaux, le zoom, le recentrage et le tracé (`animations = false` pour les couper).

## Version 1.6 — carte « façon JourneyMap »
- **Rue et ville** sous le joueur, au-dessus de la mini-carte (géocodage inverse Nominatim/OSM, mis en cache : 1 requête max toutes les 7 s, désactivable avec `showLocation = false`).
- **Vitesse (km/h) refaite** : mesurée sur l'horloge réelle (fenêtre glissante de 1,2 s), indépendante des ticks irréguliers et des paquets serveur, à 0 à l'arrêt, corrigée par l'échelle de la map (mètres réels par bloc).
- **Panneau FPS / conseils / heure en haut à GAUCHE** (la mini-carte de JourneyMap occupe le haut à droite) ; `perfHudLeft = false` pour le remettre à droite.
- **Clic droit sur la grande carte** = menu : copier les coordonnées Minecraft (X Y Z), copier lat/lon, **se téléporter ici** (`/tp`, droits opérateur requis), définir comme destination, **ajouter une balise**. Sur une balise : aller à / supprimer ; sur un joueur : aller vers / se téléporter vers.
- **Balises** (`X` pour en poser une à vos pieds) : nom + 8 couleurs, affichées sur la mini-carte et la grande carte, sauvegardées par monde/serveur dans `config/arnisgps/waypoints.json`.
- **Autres joueurs** : points colorés avec pseudo sur les deux cartes. Le client ne connaît que les joueurs chargés autour de vous (votre distance de rendu) : pour voir *tous* vos amis quel que soit l'éloignement, il faudrait un mod côté serveur.
- **Recommandations d'adresses** : la recherche renvoie jusqu'à 5 suggestions à choisir ; champ vide et sélectionné = adresses récentes + vos balises.
- **Sens uniques, sens interdits, interdictions de tourner** : gérés par le moteur d'itinéraire (OSRM/OpenStreetMap) pour les modes **voiture** et **vélo** (désormais voiture par défaut, `G` pour changer). A pied, les sens uniques ne s'appliquent pas, c'est normal. Non gérés : trafic en direct, travaux/fermetures temporaires, limites de hauteur/poids.
- **Étoiles filantes** la nuit (`[sky]` dans la config) ; le pack de textures `ArnisGPS-Sky-Water-Pack.zip` (soleil, lune, nuages, ombres douces, eau animée) se met dans `resourcepacks/`.

## Performances et FPS (v1.4)
Panneau en haut à droite (`F9`) : FPS, FPS « bas », distance de rendu/simulation, **heure** (Paris par défaut, `F10` pour changer de fuseau) et **recommandations** qui s'adaptent à vos mesures. `F7` : distance de rendu automatique (vise `targetFps`, 30 par défaut, entre `minRenderDistance` et `maxRenderDistance`). `F8` : profil d'optimisation en une touche. Détails, réglages Embeddium / Distant Horizons / Java et conseils pour votre pack : voir **OPTIMISATION.md**.

## Performances (PC modeste)
Le préchargement a été **supprimé** : seules les tuiles visibles sont chargées, une par une. Réglages dans `config/arnisgps-client.toml` :

- `tileThreads` (1 par défaut) : threads de chargement ; montez à 2-3 si votre processeur a de la marge ;
- `uploadsPerFrame` (2) : tuiles envoyées au GPU par image ;
- `maxTiles` (64) : tuiles gardées en mémoire graphique ;
- `retinaTiles` (false) : à laisser désactivé sur un PC sans carte graphique dédiée.

## Fonds de carte
Par défaut **Satellite** : photos aériennes de l'IGN (Géoplateforme, France, gratuit, sans clé), avec repli automatique sur Esri World Imagery. `Plan` = CARTO Voyager, `Plan sombre` = CARTO Dark Matter (données © OpenStreetMap contributors, style © CARTO) ; `LIGHT` et `OSM` restent disponibles via `basemap` dans la config. Les attributions sont affichées : à conserver. Pour une diffusion large, prenez un fournisseur dédié et renseignez `customTileUrl`.

## Conversion
`projection = web_mercator` (maps actuelles) : les bornes GPS sont les bords extérieurs des blocs.

    Y(lat) = ln(tan(45° + lat/2))
    lon = minGeoLon + (x - minMcX) / (maxMcX + 1 - minMcX) * (maxGeoLon - minGeoLon)
    Y   = Y(maxGeoLat) - (z - minMcZ) / (maxMcZ + 1 - minMcZ) * (Y(maxGeoLat) - Y(minGeoLat))

`projection = local` (anciennes maps) : interpolation linéaire sur `[minMc, maxMc]`. Dans les deux cas z croît vers le sud.

Après une nouvelle génération, inutile de recompiler : copiez le nouveau `metadata.json` dans `config/arnisgps/`.

Test autonome (sans Minecraft) :

    javac -d out src/main/java/fr/arnisgps/geo/*.java tools/GeoSelfTest.java && java -cp out GeoSelfTest

## Tableau de bord de voiture (v1.9)
Dès que vous êtes assis dans un véhicule (Automobility, MTS / Immersive Vehicles, n'importe quelle monture), un tableau de bord apparaît en bas au centre :
- **vitesse en km/h** au centre d'une jauge (bleue, puis orange/rouge), calculée sur le déplacement réel et l'échelle de la map Arnis ;
- **panneau de limite de vitesse** (rond rouge) si `speedLimitKmh` > 0 dans la config : le chiffre et la jauge passent au rouge quand vous dépassez ;
- **cap** (N, NE, E...) en degrés, **altitude**, **heure** (fuseau du panneau FPS) et **compteur journalier** en km (remis à zéro à chaque connexion, ou via la touche dédiée) ;
- **autoradio** : station et titre en cours ;
- **prochaine manoeuvre du GPS** (flèche + distance, puis distance restante et durée) dès qu'une destination est choisie.

La mini-carte recule d'un cran au-delà de 80 km/h (`autoZoom`).

## Troll FM : tes propres musiques (v1.9.1)
La radio joue maintenant **Troll FM**, avec TES fichiers (le mod ne contient aucune musique). Format obligatoire : **.ogg (Vorbis)**. Les fichiers vont dans un pack de ressources (modèle fourni : dossier `Radio Troll`) :
`resourcepacks/Radio Troll/assets/arnisgps/sounds/radio/`

Noms attendus (en minuscules) :
- `sommet_du_chaos.ogg` : joué EN PREMIER à chaque allumage de Troll FM ;
- `hey_its_me_verity.ogg`, `get_a_job.ogg`, `sybau.ogg` ;
- `perso_01.ogg` ... `perso_20.ogg` : n'importe quelle autre musique (affichée « Troll perso N »).

Puis : Options → Packs de ressources → activer « Radio Troll » (ou F3+T pour recharger). Conversion mp3 → ogg : Audacity (Exporter en Ogg Vorbis) ou `ffmpeg -i morceau.mp3 -c:a libvorbis -q:a 4 morceau.ogg` (le .bat du dossier le fait pour tous les mp3 d'un dossier). Seuls les fichiers présents sont joués. `radioVanillaStations = true` ajoute aussi les stations Minecraft.

## Autoradio
`,` allume/éteint, `.` station suivante, `;` station précédente. Stations : Overworld FM, Disques FM (les 16 disques avec leur titre), Nether FM, End FM, Menu FM. Tout passe par le son de Minecraft : volume = curseur **Musique** des options, aucune connexion, rien à ouvrir. La radio se coupe quand vous descendez du véhicule et reprend quand vous remontez (`radioOnlyInVehicle`).

Réglages dans la section `[car]` de `config/arnisgps-client.toml` : `dashboard`, `dashboardOnFoot`, `speedLimitKmh`, `autoZoom`, `radio`, `radioOnlyInVehicle`.

## Emotes (v1.10)
`=` ouvre la roue : Salut, Danse, Sauts, Non, Oui, Toupie, Applaudir, Révérence. Clic sur une emote ou touche 1 à 8 ; le centre arrête l'emote ; clic droit / Échap ferme.
Contrairement aux emotes d'Essential (animations à part synchronisées par leurs serveurs), celles-ci sont faites de VRAIS gestes du joueur : coup de bras, accroupi, saut, mouvement de la tête. Le serveur les renvoie à tout le monde : **tous les joueurs les voient, sans mod ni port à ouvrir**. Contrepartie : ce sont des gestes simples, et votre caméra bouge pendant « Non », « Oui », « Toupie » et « Danse ». L'emote s'arrête dès que vous bougez, ouvrez un menu ou montez dans un véhicule. Désactivable : `emotes = false` (section `[car]` de la config).
