package bowling;

/**
 * Classe pour gérer une partie de bowling avec plusieurs joueurs
 * Chaque joueur joue ses 10 tours à tour de rôle
 * @author rbastide
 */
public class PartieMultiJoueurs implements IPartieMultiJoueurs {
    
    // Tableau des noms de joueurs
    private String[] nomsJoueurs;
    
    // Tableau des parties individuelles (une PartieMonoJoueur par joueur)
    private PartieMonoJoueur[] partiesTojoueurs;
    
    // Index du joueur courant
    private int indexJoueurCourant;
    
    // Flag pour savoir si la partie a démarré
    private boolean partieEnCours;

    /**
     * Démarre une nouvelle partie pour un groupe de joueurs
     * @param nomsDesJoueurs un tableau des noms de joueurs
     * @return une chaîne indiquant le prochain joueur et sa boule
     * @throws IllegalArgumentException si le tableau est vide ou null
     */
    @Override
    public String demarreNouvellePartie(String[] nomsDesJoueurs) throws IllegalArgumentException {
        // Vérifications
        if (nomsDesJoueurs == null || nomsDesJoueurs.length == 0) {
            throw new IllegalArgumentException("Le tableau de joueurs ne peut pas être vide");
        }
        
        // Initialisation
        this.nomsJoueurs = nomsDesJoueurs;
        this.partiesTojoueurs = new PartieMonoJoueur[nomsDesJoueurs.length];
        
        // Créer une PartieMonoJoueur pour chaque joueur
        for (int i = 0; i < nomsDesJoueurs.length; i++) {
            partiesTojoueurs[i] = new PartieMonoJoueur();
        }
        
        // Commencer par le premier joueur
        this.indexJoueurCourant = 0;
        this.partieEnCours = true;
        
        // Retourner le message pour le premier joueur
        return construireMessageTir();
    }

    /**
     * Enregistre le nombre de quilles abattues pour le joueur courant
     * @param nombreDeQuillesAbattues nombre de quilles abattues
     * @return message du prochain tir ou "Partie terminée"
     * @throws IllegalStateException si la partie n'est pas démarrée
     */
    @Override
    public String enregistreLancer(int nombreDeQuillesAbattues) throws IllegalStateException {
        // Vérifier que la partie est en cours
        if (!partieEnCours) {
            throw new IllegalStateException("La partie n'a pas été démarrée");
        }
        
        // Enregistrer le lancer pour le joueur courant
        PartieMonoJoueur partieCourante = partiesTojoueurs[indexJoueurCourant];
        
        // enregistreLancer retourne true si le joueur doit continuer son tour
        boolean joueurContinue = partieCourante.enregistreLancer(nombreDeQuillesAbattues);
        
        // Si le joueur ne continue pas, il faut passer au joueur suivant
        if (!joueurContinue) {
            passerAuJoueurSuivant();
        }
        
        // Vérifier si la partie est terminée (tous les joueurs ont terminé)
        if (estTerminee()) {
            return "Partie terminée";
        }
        
        // Retourner le message pour le prochain tir
        return construireMessageTir();
    }

    /**
     * Donne le score pour un joueur
     * @param nomDuJoueur nom du joueur
     * @return le score du joueur
     * @throws IllegalArgumentException si le joueur n'existe pas
     */
    @Override
    public int scorePour(String nomDuJoueur) throws IllegalArgumentException {
        // Trouver l'index du joueur
        int indexJoueur = trouverIndexJoueur(nomDuJoueur);
        
        if (indexJoueur == -1) {
            throw new IllegalArgumentException("Joueur inconnu");
        }
        
        // Retourner le score
        return partiesTojoueurs[indexJoueur].score();
    }

    /**
     * Construit le message de tir pour le joueur courant
     * @return le message formaté
     */
    private String construireMessageTir() {
        PartieMonoJoueur partieCourante = partiesTojoueurs[indexJoueurCourant];
        String nomJoueur = nomsJoueurs[indexJoueurCourant];
        int numeroTour = partieCourante.numeroTourCourant();
        int numeroBoule = partieCourante.numeroProchainLancer();
        
        return String.format("Prochain tir : joueur %s, tour n° %d, boule n° %d", 
                            nomJoueur, numeroTour, numeroBoule);
    }

    /**
     * Passe au joueur suivant (boucle aux joueurs)
     */
    private void passerAuJoueurSuivant() {
        indexJoueurCourant = (indexJoueurCourant + 1) % nomsJoueurs.length;
    }

    /**
     * Teste si tous les joueurs ont terminé leurs 10 tours
     * @return true si tous les joueurs sont terminés
     */
    private boolean estTerminee() {
        for (PartieMonoJoueur partie : partiesTojoueurs) {
            if (!partie.estTerminee()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Trouve l'index d'un joueur par son nom
     * @param nomJoueur le nom du joueur à chercher
     * @return l'index du joueur, ou -1 s'il n'existe pas
     */
    private int trouverIndexJoueur(String nomJoueur) {
        for (int i = 0; i < nomsJoueurs.length; i++) {
            if (nomsJoueurs[i].equals(nomJoueur)) {
                return i;
            }
        }
        return -1;
    }
}
