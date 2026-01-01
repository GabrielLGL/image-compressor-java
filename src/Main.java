import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.awt.Color;

public class Main {
    
    private static RQuadtree qt = null;
    private static ImagePNG imgOriginal = null;
    private static AVL avl = null;

    public static void main(String[] args) {
        // Mode automatique si arguments, sinon menu interactif
        if (args.length == 3) {
            modeAuto(args);
        } else {
            try {
                menu();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Gestion du mode ligne de commande (pour les tests auto)
    private static void modeAuto(String[] args) {
        try {
            String fic = args[0];
            String mode = args[1];
            int val = Integer.parseInt(args[2]);

            File f = new File(fic);
            if (!f.exists()) {
                System.out.println("Fichier introuvable : " + fic);
                return;
            }

            ImagePNG img = new ImagePNG(fic);
            RQuadtree q = new RQuadtree(0, 0, img.width(), img.height(), img);
            String nomBase = fic.toLowerCase().endsWith(".png") ? fic.substring(0, fic.length() - 4) : fic;
            String suffixe = "";

            if (mode.equalsIgnoreCase("Lambda")) {
                q.compressLambda(val);
                suffixe = "-lambda" + val;
            } else if (mode.equalsIgnoreCase("Phi")) {
                q.compressPhi(val);
                suffixe = "-phi" + val;
            } else {
                System.out.println("Mode inconnu (Lambda ou Phi attendu).");
                return;
            }

            // Sauvegardes
            String nomPng = nomBase + suffixe + ".png";
            q.toPNG(img).save(nomPng);

            String nomTxt = nomBase + suffixe + "R.txt";
            try (PrintWriter pw = new PrintWriter(nomTxt)) {
                pw.println(q.toString());
            }

            String nomAvl = nomBase + suffixe + "AVL.txt";
            AVL a = new AVL(q);
            try (PrintWriter pw = new PrintWriter(nomAvl)) {
                pw.println(a.toString());
            }

            double eqm = ImagePNG.computeEQM(img, new ImagePNG(nomPng));
            long tailleOrig = f.length();
            long tailleComp = new File(nomPng).length();
            
            System.out.println("--- Rapport ---");
            System.out.println("Fichier : " + fic);
            System.out.println("Mode : " + mode + " " + val);
            System.out.println("Sorties : " + nomPng + ", " + nomTxt + ", " + nomAvl);
            System.out.println("Taille : " + tailleOrig + " -> " + tailleComp + " octets");
            System.out.printf("EQM : %.2f%%%n", eqm);

        } catch (Exception e) {
            System.out.println("Erreur auto : " + e.getMessage());
        }
    }

    // Menu interactif avec BufferedReader
    private static void menu() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("=== Menu RQuadtree & AVL ===");

        while (true) {
            printMenu();
            System.out.print("\nChoix : ");
            
            String ligne = br.readLine();
            if (ligne == null) break;

            int choix;
            try {
                choix = Integer.parseInt(ligne.trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrez un nombre entier.");
                continue;
            }

            try {
                switch (choix) {
                    case 1: // Charger
                        System.out.print("Fichier PNG : ");
                        String nom = br.readLine();
                        File f = new File(nom);
                        if (f.exists()) {
                            imgOriginal = new ImagePNG(nom);
                            qt = new RQuadtree(0, 0, imgOriginal.width(), imgOriginal.height(), imgOriginal);
                            avl = null;
                            System.out.println("Quadtree créé. Feuilles : " + qt.countLeaves());
                        } else {
                            System.out.println("Fichier introuvable.");
                        }
                        break;

                    case 2: // Lambda
                        if (qt == null) { System.out.println("Chargez une image d'abord."); break; }
                        System.out.print("Lambda (0-255) : ");
                        qt.compressLambda(Integer.parseInt(br.readLine()));
                        System.out.println("Fait. Feuilles : " + qt.countLeaves());
                        break;

                    case 3: // Phi
                        if (qt == null) { System.out.println("Chargez une image d'abord."); break; }
                        System.out.print("Phi (nb feuilles) : ");
                        System.out.println("Compression...");
                        qt.compressPhi(Integer.parseInt(br.readLine()));
                        System.out.println("Fait. Feuilles : " + qt.countLeaves());
                        break;

                    case 4: // Save PNG
                        if (qt == null) { System.out.println("Pas d'image chargée."); break; }
                        System.out.print("Nom sortie (out.png) : ");
                        String outPng = br.readLine();
                        qt.toPNG(imgOriginal).save(outPng);
                        System.out.println("Sauvegardé.");
                        break;

                    case 5: // Save TXT
                        if (qt == null) { System.out.println("Pas de Quadtree."); break; }
                        System.out.print("Nom fichier (.txt) : ");
                        String outTxt = br.readLine();
                        try (PrintWriter pw = new PrintWriter(outTxt)) {
                            pw.println(qt.toString());
                        }
                        System.out.println("Sauvegardé.");
                        break;

                    case 6: // EQM
                        System.out.print("Original : ");
                        String f1 = br.readLine();
                        System.out.print("Compressé : ");
                        String f2 = br.readLine();
                        if (new File(f1).exists() && new File(f2).exists()) {
                            double res = ImagePNG.computeEQM(new ImagePNG(f1), new ImagePNG(f2));
                            System.out.printf("EQM : %.2f%%%n", res);
                        } else {
                            System.out.println("Fichiers introuvables.");
                        }
                        break;

                    case 7: // AVL depuis QT
                        if (qt == null) { System.out.println("Pas de Quadtree."); break; }
                        avl = new AVL(qt);
                        System.out.println("AVL construit. Taille : " + avl.size());
                        break;

                    case 8: // Afficher AVL
                        if (avl == null) System.out.println("AVL non construit.");
                        else System.out.println(avl.toString());
                        break;

                    case 9: // Recherche
                        if (avl == null) { System.out.println("AVL non construit."); break; }
                        System.out.print("Couleur Hex : ");
                        try {
                            Color c = ImagePNG.hexToColor(br.readLine());
                            System.out.println(avl.search(c) ? "Trouvé" : "Non trouvé");
                        } catch (Exception e) { System.out.println("Code invalide."); }
                        break;

                    case 10: // Suppression
                        if (avl == null) { System.out.println("AVL non construit."); break; }
                        System.out.print("Couleur Hex à supprimer : ");
                        try {
                            Color c = ImagePNG.hexToColor(br.readLine());
                            System.out.println(avl.remove(c) ? "Supprimé" : "Pas trouvé");
                        } catch (Exception e) { System.out.println("Code invalide."); }
                        break;

                    case 0:
                        System.out.println("Au revoir.");
                        return;

                    default:
                        System.out.println("Choix invalide.");
                }
            } catch (Exception e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- Actions ---");
        System.out.println("1. Charger Image");
        System.out.println("2. Comp. Lambda");
        System.out.println("3. Comp. Phi");
        System.out.println("4. Save PNG");
        System.out.println("5. Save TXT");
        System.out.println("6. Comparer (EQM)");
        System.out.println("7. Construire AVL");
        System.out.println("8. Afficher AVL");
        System.out.println("9. Chercher couleur");
        System.out.println("10. Supprimer couleur");
        System.out.println("0. Quitter");
    }
}