import java.awt.Color;

/**
 * AVL : Arbre binaire de recherche équilibré stockant des couleurs.
 * Trié lexicographiquement par composantes (Rouge, puis Vert, puis Bleu).
 */
public class AVL {
    private static class Node {
        Color color;
        Node left, right;
        int height;

        Node(Color c) {
            this.color = c;
            this.left = this.right = null;
            this.height = 1;
        }
    }

    private Node root;
    private int size;

    public AVL() {
        root = null;
        size = 0;
    }

    /**
     * Constructeur à partir d'une ImagePNG.
     * Complexité : O(P log K) où P est le nombre de pixels et K le nombre de couleurs uniques.
     * Dans le pire cas K = P.
     */
    public AVL(ImagePNG img) {
        this();
        for (int y = 0; y < img.height(); y++) {
            for (int x = 0; x < img.width(); x++) {
                Color c = img.getPixel(x, y);
                add(c);
            }
        }
    }

    /**
     * Constructeur à partir d'un RQuadtree.
     * Complexité : O(L log K) où L est le nombre de feuilles du quadtree.
     */
    public AVL(RQuadtree qt) {
        this();
        if (qt != null) insertFromQuadtree(qt);
    }

    private void insertFromQuadtree(RQuadtree node) {
        if (node == null) return;
        if (node.estFeuille()) {
            add(node.color);
        } else {
            if (node.NO != null) insertFromQuadtree(node.NO);
            if (node.NE != null) insertFromQuadtree(node.NE);
            if (node.SO != null) insertFromQuadtree(node.SO);
            if (node.SE != null) insertFromQuadtree(node.SE);
        }
    }

    /**
     * Recherche une couleur.
     * Complexité : O(log K) car l'arbre est équilibré.
     */
    public boolean search(Color c) {
        return searchNode(root, c) != null;
    }

    private Node searchNode(Node node, Color c) {
        if (node == null) return null;
        int cmp = compareColor(c, node.color);
        if (cmp == 0) return node;
        if (cmp < 0) return searchNode(node.left, c);
        else return searchNode(node.right, c);
    }

    /**
     * Ajoute une couleur.
     * Complexité : O(log K) (recherche + rotations).
     * @return true si l'ajout a eu lieu (couleur non présente).
     */
    public boolean add(Color c) {
        if (search(c)) return false;
        root = insert(root, c);
        size++;
        return true;
    }

    private Node insert(Node node, Color c) {
        if (node == null) return new Node(c);
        int cmp = compareColor(c, node.color);
        if (cmp < 0) {
            node.left = insert(node.left, c);
        } else if (cmp > 0) {
            node.right = insert(node.right, c);
        }
        updateHeight(node);
        return balance(node);
    }

    /**
     * Supprime une couleur.
     * Complexité : O(log K).
     */
    public boolean remove(Color c) {
        if (!search(c)) return false;
        root = delete(root, c);
        size--;
        return true;
    }

    private Node delete(Node node, Color c) {
        if (node == null) return null;
        int cmp = compareColor(c, node.color);
        if (cmp < 0) {
            node.left = delete(node.left, c);
        } else if (cmp > 0) {
            node.right = delete(node.right, c);
        } else {
            if (node.left == null || node.right == null) {
                Node temp = (node.left != null) ? node.left : node.right;
                if (temp == null) {
                    node = null;
                } else {
                    node = temp;
                }
            } else {
                Node succ = minValueNode(node.right);
                node.color = succ.color;
                node.right = delete(node.right, succ.color);
            }
        }
        if (node == null) return null;
        updateHeight(node);
        return balance(node);
    }

    private Node minValueNode(Node node) {
        Node current = node;
        while (current.left != null) current = current.left;
        return current;
    }

    // --- Helpers AVL (O(1)) ---

    private void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private int balanceFactor(Node n) {
        return (n == null) ? 0 : height(n.left) - height(n.right);
    }

    private Node balance(Node n) {
        int bf = balanceFactor(n);
        if (bf > 1) {
            if (balanceFactor(n.left) < 0) {
                n.left = rotateLeft(n.left);
            }
            return rotateRight(n);
        }
        if (bf < -1) {
            if (balanceFactor(n.right) > 0) {
                n.right = rotateRight(n.right);
            }
            return rotateLeft(n);
        }
        return n;
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private static int compareColor(Color a, Color b) {
        if (a == b) return 0;
        int ar = a.getRed(), br = b.getRed();
        if (ar != br) return ar < br ? -1 : 1;
        int ag = a.getGreen(), bg = b.getGreen();
        if (ag != bg) return ag < bg ? -1 : 1;
        int ab = a.getBlue(), bb = b.getBlue();
        if (ab != bb) return ab < bb ? -1 : 1;
        return 0;
    }

    /**
     * Représentation textuelle de l'AVL (parcours infixe).
     * Complexité : O(K) où K est le nombre de nœuds.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        buildString(root, sb);
        return sb.toString().trim();
    }

    private void buildString(Node node, StringBuilder sb) {
        if (node == null) return;
        if (node.left == null && node.right == null) {
            sb.append(ImagePNG.colorToHex(node.color)).append(" ");
        } else {
            sb.append("( ");
            buildString(node.left, sb);
            sb.append(ImagePNG.colorToHex(node.color)).append(" ");
            buildString(node.right, sb);
            sb.append(") ");
        }
    }

    public int size() {
        return size;
    }
}