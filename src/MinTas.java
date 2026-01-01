/**
 * MinTas : Une file de priorité (Tas Min) implémentée à la main.
 * Contient la classe interne Candidat pour gérer la compression Phi.
 */
public class MinTas {
    
    /**
     * Classe interne pour stocker un noeud et sa dégradation.
     */
    public static class Candidat implements Comparable<Candidat> {
        public RQuadtree node;
        public double degradation;

        public Candidat(RQuadtree node, double degradation) {
            this.node = node;
            this.degradation = degradation;
        }

        @Override
        public int compareTo(Candidat other) {
            // Tri croissant : la plus petite dégradation est prioritaire
            return Double.compare(this.degradation, other.degradation);
        }
    }

    private Candidat[] heap;
    private int size;

    /**
     * Constructeur.
     * @param capacity Capacité initiale du tas.
     */
    public MinTas(int capacity) {
        this.heap = new Candidat[capacity];
        this.size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Ajoute un candidat dans le tas.
     * Complexité : O(log N)
     */
    public void add(Candidat item) {
        if (size >= heap.length) {
            resize();
        }
        heap[size] = item;
        upHeap(size);
        size++;
    }

    /**
     * Récupère et supprime le candidat avec la plus faible dégradation (racine).
     * Complexité : O(log N)
     */
    public Candidat poll() {
        if (isEmpty()) return null;
        Candidat root = heap[0];
        
        heap[0] = heap[size - 1];
        heap[size - 1] = null; 
        size--;
        
        downHeap(0);
        return root;
    }

    // --- Méthodes internes de gestion du Tas ---

    private void upHeap(int index) {
        while (index > 0) {
            int parentIdx = (index - 1) / 2;
            if (heap[index].compareTo(heap[parentIdx]) < 0) {
                swap(index, parentIdx);
                index = parentIdx;
            } else {
                break;
            }
        }
    }

    private void downHeap(int index) {
        while (true) {
            int leftChild = 2 * index + 1;
            int rightChild = 2 * index + 2;
            int smallest = index;

            if (leftChild < size && heap[leftChild].compareTo(heap[smallest]) < 0) {
                smallest = leftChild;
            }
            if (rightChild < size && heap[rightChild].compareTo(heap[smallest]) < 0) {
                smallest = rightChild;
            }

            if (smallest != index) {
                swap(index, smallest);
                index = smallest;
            } else {
                break;
            }
        }
    }

    private void swap(int i, int j) {
        Candidat temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    private void resize() {
        Candidat[] newHeap = new Candidat[heap.length * 2];
        System.arraycopy(heap, 0, newHeap, 0, heap.length);
        heap = newHeap;
    }
}