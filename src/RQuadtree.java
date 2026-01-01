import java.awt.Color;

/**
 * RQuadtree : Représentation de l'image sous forme d'arbre avec 4 branches.
 */
public class RQuadtree {
    RQuadtree NO, NE, SO, SE;
    int x, y;
    int width, height;
    Color color;
    RQuadtree parent; 

    /**
     * Constructeur récursif du RQuadtree.
     * Complexité : O(N) où N est le nombre de pixels de l'image.
     * Justification : On visite chaque pixel une fois pour créer les feuilles.
     *
     * @param x Coordonnée x du coin haut-gauche
     * @param y Coordonnée y du coin haut-gauche
     * @param width Largeur de la zone
     * @param height Hauteur de la zone
     * @param img Image source
     */
    public RQuadtree(int x, int y, int width, int height, ImagePNG img) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.parent = null;
        
        if (width == 1 && height == 1) {
            this.color = img.getPixel(x, y);
            NO = NE = SO = SE = null;
        } else {
            int midW = width / 2;
            int midH = height / 2;
            int remW = width - midW;
            int remH = height - midH;

            NO = new RQuadtree(x, y, midW, midH, img);
            NE = new RQuadtree(x + midW, y, remW, midH, img);
            SO = new RQuadtree(x, y + midH, midW, remH, img);
            SE = new RQuadtree(x + midW, y + midH, remW, remH, img);
            
            NO.parent = this;
            NE.parent = this;
            SO.parent = this;
            SE.parent = this;
        }
    }

    /**
     * Vérifie si le noeud est une feuille.
     * Complexité : O(1)
     */
    public boolean estFeuille() {
        return NO == null && NE == null && SO == null && SE == null;
    }

    /**
     * Représentation textuelle du RQuadtree.
     * Complexité : O(N) où N est le nombre de noeuds.
     */
    @Override
    public String toString() {
        if (estFeuille()) {
            return ImagePNG.colorToHex(color);
        } else {
            return "( " + NO.toString() + " " + NE.toString() + " " + SO.toString() + " " + SE.toString() + " )";
        }
    }

    /**
     * Reconstruction de l'image PNG à partir de l'arbre.
     * Complexité : O(N) où N est le nombre de pixels.
     *
     * @param original Image modèle pour les dimensions
     * @return Nouvelle image reconstruite
     */
    public ImagePNG toPNG(ImagePNG original) {
        ImagePNG res = original.clone();
        this.paintOn(res);
        return res;
    }

    /**
     * Fonction auxiliaire de peinture récursive.
     * Complexité : O(N)
     */
    private void paintOn(ImagePNG img) {
        if (estFeuille()) {
            int x0 = Math.max(0, x);
            int y0 = Math.max(0, y);
            int x1 = Math.min(img.width(), x + width);
            int y1 = Math.min(img.height(), y + height);
            
            for (int j = y0; j < y1; j++) {
                for (int i = x0; i < x1; i++) {
                    img.setPixel(i, j, color);
                }
            }
        } else {
            if (NO != null) NO.paintOn(img);
            if (NE != null) NE.paintOn(img);
            if (SO != null) SO.paintOn(img);
            if (SE != null) SE.paintOn(img);
        }
    }

    /**
     * Compression Lambda
     * Complexité : O(N) où N est le nombre de noeuds.
     * Justification : Parcours post-fixe de l'arbre une seule fois.
     *
     * @param lambda Seuil de tolérance de luminance (0-255)
     * @return true si le noeud est devenu une feuille
     */
    public boolean compressLambda(int lambda) {
        if (estFeuille()) return true;

        boolean noLeaf = NO.compressLambda(lambda);
        boolean neLeaf = NE.compressLambda(lambda);
        boolean soLeaf = SO.compressLambda(lambda);
        boolean seLeaf = SE.compressLambda(lambda);

        if (noLeaf && neLeaf && soLeaf && seLeaf) {
            Color avg = computeAverageColor();
            double Lm = getLuminance(avg);
            double LNO = getLuminance(NO.color);
            double LNE = getLuminance(NE.color);
            double LSO = getLuminance(SO.color);
            double LSE = getLuminance(SE.color);
            
            double d = Math.max(Math.max(Math.abs(Lm - LNO), Math.abs(Lm - LNE)),
                                Math.max(Math.abs(Lm - LSO), Math.abs(Lm - LSE)));
            
            if (d <= lambda) {
                mergeToLeaf(avg);
                return true;
            }
        }
        return false;
    }

    /**
     * Compression Phi (poids contrôlé).
     * Complexité : O(N log N).
     * Justification : 
     * - Construction du tas : O(N)
     * - Chaque fusion prend O(log N) grâce au tas binaire (MinTas).
     * - On fait au maximum N fusions.
     * - Total : O(N log N), bien meilleur.
     *
     * @param phi Nombre cible de feuilles
     */
    public void compressPhi(int phi) {
        if (phi <= 0) throw new IllegalArgumentException("Phi must be positive");

        int currentLeaves = countLeaves();

        MinTas pq = new MinTas(countNodes());
        fillHeapRecursively(this, pq);

        while (currentLeaves > phi && !pq.isEmpty()) {
            MinTas.Candidat bestCandidat = pq.poll();
            RQuadtree n = bestCandidat.node;

            if (!n.estFeuille() && n.isValidSurFeuille()) {
                Color avgColor = n.computeAverageColor();
                n.mergeToLeaf(avgColor);
                currentLeaves -= 3;

                if (n.parent != null && n.parent.isValidSurFeuille()) {
                    double deg = n.parent.computeDegradation();
                    pq.add(new MinTas.Candidat(n.parent, deg)); 
                }
            }
        }
    }

    /**
     * Remplissage initial du tas.
     * Complexité : O(N)
     */
    private void fillHeapRecursively(RQuadtree node, MinTas pq) {
        if (node == null || node.estFeuille()) return;

        if (node.isValidSurFeuille()) {
            double deg = node.computeDegradation();
            pq.add(new MinTas.Candidat(node, deg));
        } else {
            if (node.NO != null) fillHeapRecursively(node.NO, pq);
            if (node.NE != null) fillHeapRecursively(node.NE, pq);
            if (node.SO != null) fillHeapRecursively(node.SO, pq);
            if (node.SE != null) fillHeapRecursively(node.SE, pq);
        }
    }

    /** Complexité : O(N) */
    public int countLeaves() {
        if (estFeuille()) return 1;
        return NO.countLeaves() + NE.countLeaves() + SO.countLeaves() + SE.countLeaves();
    }

    /** Complexité : O(N) */
    private int countNodes() {
        int n = 1;
        if (NO != null) n += NO.countNodes();
        if (NE != null) n += NE.countNodes();
        if (SO != null) n += SO.countNodes();
        if (SE != null) n += SE.countNodes();
        return n;
    }

    /** Complexité : O(1) */
    public boolean isValidSurFeuille() {
        return NO != null && NE != null && SO != null && SE != null &&
               NO.estFeuille() && NE.estFeuille() && SO.estFeuille() && SE.estFeuille();
    }

    /** Complexité : O(1) */
    public double computeDegradation() {
        Color avg = computeAverageColor();
        double Lm = getLuminance(avg);
        double LNO = getLuminance(NO.color);
        double LNE = getLuminance(NE.color);
        double LSO = getLuminance(SO.color);
        double LSE = getLuminance(SE.color);

        return Math.max(Math.max(Math.abs(Lm - LNO), Math.abs(Lm - LNE)),
                        Math.max(Math.abs(Lm - LSO), Math.abs(Lm - LSE)));
    }

    /** Complexité : O(1) */
    public Color computeAverageColor() {
        int rm = (NO.color.getRed() + NE.color.getRed() + SO.color.getRed() + SE.color.getRed()) / 4;
        int gm = (NO.color.getGreen() + NE.color.getGreen() + SO.color.getGreen() + SE.color.getGreen()) / 4;
        int bm = (NO.color.getBlue() + NE.color.getBlue() + SO.color.getBlue() + SE.color.getBlue()) / 4;
        return new Color(rm, gm, bm);
    }

    /** Complexité : O(1) */
    private void mergeToLeaf(Color mergedColor) {
        this.color = mergedColor;
        NO = NE = SO = SE = null;
    }
    
    /** Complexité : O(1) */
    private double getLuminance(Color c) {
        return 0.2126 * c.getRed() + 0.7152 * c.getGreen() + 0.0722 * c.getBlue();
    }
}