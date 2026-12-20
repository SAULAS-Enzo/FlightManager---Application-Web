# Workflows
## Back-End (depuis backend/)
mvn checkstyle:check
mvn clean verify

## Front-End (depuis frontend/)
npm run lint
npm audit --audit-level=high
npm run build

--- 

# TODO Liste
2. Encyclopédie (Base de Connaissances)
```
Encyclopédie
├── Météorologie Aéronautique
│   ├── Nébulosité & Nuages
│   ├── Messages d'observation et prévision (METAR, SPECI, TAF)
│   ├── Altimétrie (QNH, QFE, QNE / Niveau de transition)
│   ├── Phénomènes dangereux (Givrage, cisaillement, orages)
│   └── Cartes TEMSI & WINTEM
├── Infrastructures & Aérodromes
│   ├── Composition d'un aérodrome (Pistes, taxiways, aires de trafic)
│   ├── Balisage lumineux et panneaux de signalisation
│   ├── Diffusion d'information (ATIS, VOLMET)
│   └── Services d'aérodrome (AFIS, Vigie, Approche)
├── Réglementation & Espaces Aériens
│   ├── Règles de l'air (Priorités, altitudes minimales)
│   ├── Classes d'espaces aériens (A à G) et zones particulières (CTR, TMA, P, R, D)
│   ├── Phraséologie standard (Français / Anglais)
│   └── Plans de vol OACI (Rédaction et règles de dépôt)
├── Vol à Vue (VFR)
│   ├── Conditions météorologiques de vol à vue (VMC)
│   ├── Lecture de cartes aéronautiques (OACI 1:500 000, cartes VAC)
│   ├── Intégration et tour de piste standard
│   ├── Navigation à l'estime et cheminement
│   └── VFR Spécial et VFR de nuit
├── Vol aux Instruments (IFR)
│   ├── Conditions météorologiques de vol aux instruments (IMC)
│   ├── Radionavigation (VOR, NDB, DME, ILS, RNAV/GNSS)
│   ├── Procédures de départ (SID) et d'arrivée (STAR)
│   ├── Procédures d'approche (ILS, RNP, VOR) et remise de gaz
│   └── Circuits d'attente (Holdings)
├── Mémos
│   ├── Mémos rapides (Codes transpondeur, alphabet OACI, conversions)
│   └── Fiches synthétiques par grade IVAO (FS1 à CP)
├── Favoris
│   ├── Mes fiches enregistrées
│   └── Accès récents
└── Gérer mes fiches
    ├── Importer une fiche (PDF / Markdown)
    ├── Exporter des fiches
    ├── Mes fiches créées
    ├── Mes fiches masquées
    └── Mes signalements (fiches obsolètes ou erronées)
