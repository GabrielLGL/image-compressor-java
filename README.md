# Java Image Compressor 🎨

Un compresseur d'images implémentant des algorithmes avancés de traitement de signal via des structures de données arborescentes (**R-Quadtree**) et d'indexation (**AVL**).

Ce projet explore la compression avec perte selon deux approches : la dégradation visuelle contrôlée (Lambda) et la réduction fixe de la structure (Phi).

## 🚀 Fonctionnalités

### 1. Compression R-Quadtree
L'image est modélisée sous forme d'un arbre quaternaire où chaque nœud représente une zone carrée.
* **Mode Lambda ($\lambda$)** : Élagage des branches basé sur l'écart type de la luminance (Seuil de tolérance).
* **Mode Phi ($\phi$)** : Réduction du nombre de feuilles à une cible fixe via une **File de Priorité (Min-Heap)** pour supprimer les détails les moins significatifs en premier.

### 2. Indexation de Palette (AVL)
Gestion dynamique des couleurs de l'image via un **Arbre Binaire de Recherche Équilibré (AVL)**.
* Permet la recherche, l'ajout et la suppression de couleurs en temps logarithmique.
* Tri lexicographique des composantes RGB.

## 🛠️ Analyse de Complexité

| Algorithme | Structure | Complexité | Justification |
| :--- | :--- | :--- | :--- |
| **Construction** | R-Quadtree | $O(N)$ | $N$ = nombre de pixels. Parcours unique. |
| **Compression $\lambda$** | R-Quadtree | $O(N)$ | Parcours post-fixe de l'arbre complet. |
| **Compression $\phi$** | R-Quadtree + Tas | $O(N \log N)$ | Utilisation d'un Tas Binaire (MinHeap) pour trier les candidats à la fusion. |
| **Recherche Couleur** | AVL | $O(\log K)$ | $K$ = couleurs uniques. Arbre auto-équilibré. |

## 📦 Installation & Compilation

Le projet ne nécessite aucune dépendance externe (Java standard 1.8+).

### Compilation
```bash
mkdir bin
javac -d bin src/*.java