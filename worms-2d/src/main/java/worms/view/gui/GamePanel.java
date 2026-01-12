package worms.view.gui;

import java.awt.geom.AffineTransform;
import java.awt.FontMetrics;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Stroke;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;

import worms.controller.TourController;
import worms.model.CollisionWorld;
import worms.model.Position;
import worms.model.Rectangle;
import worms.model.Settings;
import worms.model.ShootingModel;
import worms.model.Team;
import worms.model.Game;
import worms.model.Weapon;
import worms.model.Worm;
import worms.view.gui.inventory.InventoryPanel;

public class GamePanel extends JPanel implements CollisionWorld, LoadPv {
    // Instance equipe
    private TeamView team1;

    private TeamView team2;

    private TeamView[] tabTeam = new TeamView[2];
    private int indexteam = 0;
    private int indexCurrentWorm = 0;// index

    private TourView tour;
    // Instance de CurrentWormView
    private WormView CurrentWormView;

    // Instance de la partie
    private Game game;

    // Instance des équipes
    private Team equipeA;
    private Team equipeB;

    // Instance de CurrentWormModel
    private Worm CurrentWormModel;

    private boolean paused = false;

    // Ajout de loop de jeu
    private Timer gameTimer;

    /* Modèle de tir */
    private final ShootingModel shootingModel = new ShootingModel();

    /* Vue de l'arme (fusil) */
    private final WeaponView weaponView = new WeaponView();

    // Largeur logique de la carte (en pixels)
    private int mapWidth;

    // Hauteur logique de la carte (en pixels)
    private int mapHeight;

    private int[][] map;

    private BufferedImage terrainMasked;

    private BufferedImage skyTexture;
    private BufferedImage terrainTexture;
    private BufferedImage waterTexture;

    private BufferedImage terrainLayer;
    private BufferedImage waterLayer;

    private BufferedImage scoreImage;

    private BufferedImage arrow;
    private PauseOverlayPanel pauseOverlay;
    private LoadSaveClass save;
    private BufferedImage[] pvRedTeam = new BufferedImage[10];
    private BufferedImage[] pvBlueTeam = new BufferedImage[10];

    private static final String SCORE_PATH = "/ui/maps/worms-map-score.png";
    private static final String MAP_PATH = "/ui/maps/worms-map-skeleton.png";
    private static final String SKY_PATH = "/ui/maps/worms-map-sky.png";
    private static final String TERRAIN_TEX_PATH = "/ui/maps/worms-map-terrain.png";
    private static final String WATER_TEX_PATH = "/ui/maps/worms-map-water.png";

    // référence vers l'inventaire (injecté depuis GameWindow)
    private InventoryPanel inventoryPanel;
    private JPanel inventoryBackdrop;

    // permet de détecter un changement de ver actif pour ne pas reset l'arme à
    // chaque update
    private Worm lastWeaponOwner = null;

    // projectile grenade
    private static final String GRENADE_PROJECTILE_PATH = "/ui/inventory/icons/grenade.png";
    private BufferedImage grenadeProjectileImg;

    // projectile dynamite
    private static final String DYNAMITE_PROJECTILE_PATH = "/ui/inventory/icons/dynamite.png";
    private BufferedImage dynamiteProjectileImg;

    // projectile balle
    private static final String RIFLE_BULLET_PATH = "/ui/sprites/weapons/ammo/munitionsFusil.png";
    private BufferedImage rifleBulletImg;

    // projectile bazooka
    private static final String BAZOOKA_PROJECTILE_PATH = "/ui/inventory/icons/munitionsBazooka.png";
    private BufferedImage bazookaProjectileImg;

    // taille max affichée du projectile grenade
    private static final int GRENADE_PROJECTILE_MAX_PX = 18;

    // taille max affichée du projectile dynamite
    private static final int DYNAMITE_PROJECTILE_MAX_PX = 22;

    // taille max bazooka projectile
    private static final int BAZOOKA_PROJECTILE_MAX_PX = 20;
    // taille max de la balle
    private static final int RIFLE_BULLET_MAX_PX = 12;

    private static final String ARROW_PATH = "/ui/arrow.png";

    private static final String PV_BLUE_PATH = "/ui/pv/blue/";
    private static final String PV_RED_PATH = "/ui/pv/red/";

    // cache des angles pour éviter que la balle reste à 0 rad (image "vers la
    // droite")
    private final List<Double> cachedBulletAngles = new java.util.ArrayList<>();

    private static class ExplosionFx {
        int x, y;
        int radius;
        int age;
        int maxAge;
        Color color;

        ExplosionFx(int x, int y, int radius, java.awt.Color color, int maxAge) {
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.maxAge = maxAge;
            this.color = color;
            this.age = 0;
        }
    }

    private final List<ExplosionFx> explosionFx = new java.util.ArrayList<>();
    private static final int EXPLOSION_FX_TICKS = 22;

    private int dynamitePulseTick = 0;

    // ---- Random spawn ----
    private boolean spawnsInitialized = false;
    private final java.util.Random spawnRng = new java.util.Random();

    // Constructeur : charge la map squelette et la convertit en tableau.
    public GamePanel() {

        setLayout(new FlowLayout(FlowLayout.LEFT)); // boutons en haut à gauche
        team1 = new TeamView("bleu", new Position(300, 200));
        team2 = new TeamView("rouge", new Position(400, 100));
        loadImages();
        loadScoreImage();
        if (terrainMasked != null) {
            convertMaskToArray();
            buildLayersFromMask();
        }

        if (Settings.getIaActivated()) {
            team2.setAsIa();
        }
        tabTeam[0] = team1;
        tabTeam[1] = team2;

        // creation de game avec les 2 équipes
        this.game = new Game(team1.getTeamModel(), team2.getTeamModel());

        tour = new TourView(team1.getTeam()[indexCurrentWorm], team2, this);
        CurrentWormView = tour.getCurrentWorm();
        CurrentWormModel = CurrentWormView.getmodel();

        /* Sélection par défaut d'une arme si dispo */
        if (shootingModel.getSelectedWeapon() == null && team1.getTeamModel() != null) {
            if (team1.getTeamModel().getInventaire() != null && !team1.getTeamModel().getInventaire().isEmpty()) {
                shootingModel.cmdSelectWeapon(team1.getTeamModel().getInventaire().get(0));
            }
        }

        // Ajout de temps de jeu
        gameTimer = new Timer(16, e -> {

            if (!spawnsInitialized && getWidth() > 2 && getHeight() > 2) {
                spawnsInitialized = true;
                randomizeAllWormSpawns();
            }

            if (paused)
                return;

            int sizeA_before = game.getEquipeA().getMembres().size();
            int sizeB_before = game.getEquipeB().getMembres().size();

            for (WormView worm : team1.getTeam()) {
                if (worm == null || worm.getmodel() == null)
                    continue;
                if (worm.getmodel().estMort())
                    continue;
                worm.getmodel().update(this);
                worm.updateAnimation();
            }
            for (WormView worm : team2.getTeam()) {
                if (worm == null || worm.getmodel() == null)
                    continue;
                if (worm.getmodel().estMort())
                    continue;
                worm.getmodel().update(this);
                worm.updateAnimation();
            }

            Team enemyTeamModel = null;
            Team activeTeamModel = null;

            if (CurrentWormModel != null && CurrentWormModel.getTeam() != null) {
                activeTeamModel = CurrentWormModel.getTeam();
                enemyTeamModel = tour.getEnemyTeam().getTeamModel();
            }

            if (game != null) {
                game.calculScore();
            }

            int sizeA_after = game.getEquipeA().getMembres().size();
            int sizeB_after = game.getEquipeB().getMembres().size();

            boolean someoneRemoved = (sizeA_after != sizeA_before) || (sizeB_after != sizeB_before);

            if (someoneRemoved) {
                if (team1 != null)
                    team1.syncWithModel();
                if (team2 != null)
                    team2.syncWithModel();
            }

            int sizeA_beforeRemove = team1.getTeamModel().getMembres().size();
            int sizeB_beforeRemove = team2.getTeamModel().getMembres().size();

            team1.getTeamModel().retirerMorts();
            team2.getTeamModel().retirerMorts();

            int sizeA_afterRemove = team1.getTeamModel().getMembres().size();
            int sizeB_afterRemove = team2.getTeamModel().getMembres().size();

            if (sizeA_afterRemove != sizeA_beforeRemove || sizeB_afterRemove != sizeB_beforeRemove) {
                team1.syncWithModel();
                team2.syncWithModel();
            }

            // si partie finie = stop
            if (end()) {
                repaint();
                return;
            }

            if (CurrentWormModel == null
                    || CurrentWormModel.estMort()
                    || CurrentWormModel.getTeam() == null
                    || !CurrentWormModel.getTeam().getMembres().contains(CurrentWormModel)) {

                endTurn();
                return;
            }

            if (shootingModel.getSelectedWeapon() == null && activeTeamModel != null) {
                if (activeTeamModel.getInventaire() != null && !activeTeamModel.getInventaire().isEmpty()) {
                    Weapon w = activeTeamModel.getInventaire().get(0);
                    shootingModel.cmdSelectWeapon(w);
                }
            }

            shootingModel.tick(this, getWidth(), getHeight(), CurrentWormModel, enemyTeamModel);

            for (worms.model.ShootingModel.ExplosionEvent ev : shootingModel.drainExplosionEvents()) {
                java.awt.Color c = java.awt.Color.WHITE;
                if (ev.type != null && ev.type.contains("bazooka"))
                    c = new java.awt.Color(255, 140, 0);
                else if (ev.type != null && ev.type.contains("grenade"))
                    c = new java.awt.Color(255, 220, 120);

                explosionFx.add(new ExplosionFx(ev.x, ev.y, ev.radius, c, EXPLOSION_FX_TICKS));
            }

            for (int i = explosionFx.size() - 1; i >= 0; i--) {
                ExplosionFx fx = explosionFx.get(i);
                fx.age++;
                if (fx.age >= fx.maxAge)
                    explosionFx.remove(i);
            }

            dynamitePulseTick++;

            repaint();
        });
        gameTimer.start();

        JButton pauseBtn = new JButton("pause");
        pauseBtn.setFocusable(false); // évite de voler le focus clavier
        pauseBtn.addActionListener(e -> {

            // si inventaire ouvert, on ignore la pause
            if (inventoryPanel != null && inventoryPanel.isVisible())
                return;

            // toggle pause via bouton
            if (isPaused()) {
                resumeGame();
            } else {
                pauseGame();
            }
            requestFocusInWindow(); // rend le focus au GamePanel après le clic
        });
        this.add(pauseBtn);

        // bouton inventaire => ouverture/fermeture + voile noir + gel du jeu
        JButton invBtn = new JButton("inventaire");
        invBtn.setFocusable(false); // évite de voler le focus clavier
        invBtn.addActionListener(e -> {
            if (inventoryPanel == null || inventoryBackdrop == null)
                return;

            // ne pas ouvrir si pause overlay visible
            if (pauseOverlay != null && pauseOverlay.isVisible()) {
                return;
            }

            boolean opening = !inventoryPanel.isVisible();

            if (opening) {
                freezeGameForInventory();

                inventoryBackdrop.setVisible(true);
                inventoryPanel.setVisible(true);

                // focus sur le voile => le clavier ne pilote plus le ver
                inventoryBackdrop.requestFocusInWindow();

                repaint();
            } else {
                inventoryPanel.setVisible(false);
                inventoryBackdrop.setVisible(false);
                unfreezeGameForInventory();
            }
        });
        this.add(invBtn);

        // initilisation button de sauvegarde
        JButton save = new JButton("save");
        save.setFocusable(false); // évite de voler le focus clavier
        save.addActionListener(e -> {
            saveGame();
            requestFocusInWindow(); // rend le focus au GamePanel après le clic

        });
        this.add(save);

        // initialisation bouton pour passer son tour
        JButton nextTour = new JButton("passer son tour");
        nextTour.setFocusable(false); // le bouton ne vole pas le focus clavier
        nextTour.addActionListener(e -> {
            new TourController(this).actionPerformed(e);
            requestFocusInWindow(); // rend le focus au GamePanel après le clic
        });
        this.add(nextTour);

    }

    // retourne vrai quand une des équipes a perdu tous ses verres
    public boolean end() {
        return (team1.getTeamModel().getMembres().isEmpty())
                || (team2.getTeamModel().getMembres().isEmpty());
    }

    public void endTurn() {
        // avance Game model (score + equipe active)
        if (game != null && !game.isPartieTerminee()) {
            game.tourSuivant();
        }

        // avance TourView
        if (tour != null) {
            tour.setEnd(true);
        }

        update();
    }

    public void update() {
        if (!end()) {
            tour.update();
            team1 = tour.getActifTeam();
            team2 = tour.getEnemyTeam();
            CurrentWormView = tour.getCurrentWorm();

            CurrentWormModel = (CurrentWormView != null) ? CurrentWormView.getmodel() : null;

            // on ne reset l'arme QUE si le ver actif a changé (sinon déplacement => pas de
            // switch Rifle)
            if (CurrentWormModel != null && CurrentWormModel != lastWeaponOwner) {
                lastWeaponOwner = CurrentWormModel;

                Team activeTeamModel = CurrentWormModel.getTeam();
                if (activeTeamModel != null && activeTeamModel.getInventaire() != null
                        && !activeTeamModel.getInventaire().isEmpty()) {

                    Weapon selected = shootingModel.getSelectedWeapon();
                    boolean stillValid = false;

                    if (selected != null && selected.getNom() != null) {
                        for (Weapon w : activeTeamModel.getInventaire()) {
                            if (w != null && w.getNom() != null && w.getNom().equalsIgnoreCase(selected.getNom())) {
                                stillValid = true;
                                break;
                            }
                        }
                    }

                    // si aucune arme sélectionnée OU arme plus valide => on prend la 1ère
                    if (selected == null || !stillValid) {
                        shootingModel.cmdSelectWeapon(activeTeamModel.getInventaire().get(0));
                    }
                }
            }

            repaint();
        } else {
            System.out.print("partie terminé");
        }
    }

    public ShootingModel getShootingModel() {
        return shootingModel;
    }

    public boolean isPaused() {
        return paused;
    }

    public void pauseGame() {
        if (paused)
            return;
        paused = true;

        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop();
        }
        if (pauseOverlay != null) {
            pauseOverlay.setVisible(true);
        }
        repaint();
    }

    public void resumeGame() {
        if (!paused)
            return;
        paused = false;

        if (pauseOverlay != null) {
            pauseOverlay.setVisible(false);
        }
        if (gameTimer != null && !gameTimer.isRunning()) {
            gameTimer.start();
        }

        requestFocusInWindow();
        repaint();
    }

    public void saveGame() {
        if (save != null) {
            save.setVisible(true);
            requestFocusInWindow();
            repaint();
        }
    }

    public void loadGame() {
        save.setVisible(false);
        requestFocusInWindow();
        repaint();

    }

    public void setsave(LoadSaveClass save) {
        this.save = save;
    }

    // Getter pour l'acces du controller sur le Worm.
    public TourView getCurrentTour() {
        return tour;
    }

    // Passe à l'équipe suivante
    public void incrementeIndexTeam() {
        indexteam = (indexteam + 1) % tabTeam.length;
    }

    // Setter pour l'overlay de pause.
    public void setPauseOverlay(PauseOverlayPanel p) {
        this.pauseOverlay = p;
    }

    // Charge l'image du score
    private void loadScoreImage() {
        try {
            scoreImage = ImageIO.read(getClass().getResource(SCORE_PATH));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[GamePanel] Impossible de charger le score");
        }
    }

    // Charge l'image la carte squelette + la carte visible depuis les ressources.
    private void loadImages() {
        try {
            terrainMasked = ImageIO.read(getClass().getResource(MAP_PATH));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[GamePanel] Impossible de charger la carte squelette : " + MAP_PATH);
            terrainMasked = null;
        }

        try {
            skyTexture = ImageIO.read(getClass().getResource(SKY_PATH));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[GamePanel] Impossible de charger le ciel : " + SKY_PATH);
            skyTexture = null;
        }

        try {
            terrainTexture = ImageIO.read(getClass().getResource(TERRAIN_TEX_PATH));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[GamePanel] Impossible de charger la texture terrain : " + TERRAIN_TEX_PATH);
            terrainTexture = null;
        }

        try {
            waterTexture = ImageIO.read(getClass().getResource(WATER_TEX_PATH));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[GamePanel] Impossible de charger la texture eau : " + WATER_TEX_PATH);
            waterTexture = null;
        }

        try {
            grenadeProjectileImg = ImageIO.read(getClass().getResource(GRENADE_PROJECTILE_PATH));
        } catch (IOException | IllegalArgumentException e) {
            grenadeProjectileImg = null;
            System.err.println("[GamePanel] Impossible de charger : " + GRENADE_PROJECTILE_PATH);
        }

        try {
            dynamiteProjectileImg = ImageIO.read(getClass().getResource(DYNAMITE_PROJECTILE_PATH));
        } catch (IOException | IllegalArgumentException e) {
            dynamiteProjectileImg = null;
            System.err.println("[GamePanel] Impossible de charger : " + DYNAMITE_PROJECTILE_PATH);
        }

        try {
            rifleBulletImg = ImageIO.read(getClass().getResource(RIFLE_BULLET_PATH));
        } catch (IOException | IllegalArgumentException e) {
            rifleBulletImg = null;
            System.err.println("[GamePanel] Impossible de charger : " + RIFLE_BULLET_PATH);
        }

        try {
            bazookaProjectileImg = ImageIO.read(getClass().getResource(BAZOOKA_PROJECTILE_PATH));
        } catch (IOException | IllegalArgumentException e) {
            bazookaProjectileImg = null;
            System.err.println("[GamePanel] Impossible de charger : " + BAZOOKA_PROJECTILE_PATH);
        }

        try {
            arrow = ImageIO.read(getClass().getResource(ARROW_PATH));
        } catch (IOException e) {
            System.err.println("Impossible de charger la flèche");
        }
        // Chargement des barres de pvs
        try {
            for (int i = 0; i < 10; i++) {
                pvBlueTeam[i] = ImageIO.read(getClass().getResource(PV_BLUE_PATH + (i + 1) + "b.png"));
            }
        } catch (IOException e) {
            System.err.println("impossible de charger la barre de pv: ");
        }
        try {
            for (int i = 0; i < 10; i++) {
                pvRedTeam[i] = ImageIO.read(getClass().getResource(PV_RED_PATH + (i + 1) + "r.png"));
            }
        } catch (Exception e) {
            System.err.println("impossible de charger la barre de pv: ");
        }
    }

    // Convertit l'image squelette en tableau logique.
    /*
     * Chaque pixel est analysé pour déterminer s'il s'agit :
     * - d'air (0)
     * - de terrain (1)
     * - d'eau (2)
     */
    private void convertMaskToArray() {
        mapWidth = terrainMasked.getWidth();
        mapHeight = terrainMasked.getHeight();

        map = new int[mapHeight][mapWidth];

        for (int y = 0; y < mapHeight; y++) {
            for (int x = 0; x < mapWidth; x++) {

                int rgb = terrainMasked.getRGB(x, y);

                Color c = new Color(rgb, true);
                if (c.getAlpha() == 0) {
                    map[y][x] = 0; // air
                    continue;
                }

                if (c.getBlue() > 200 && c.getRed() < 50 && c.getGreen() < 50) {
                    map[y][x] = 2; // Eau
                } else if (c.getBlue() < 20 && c.getRed() < 20 && c.getGreen() < 20) {
                    map[y][x] = 1; // Terrain
                } else {
                    map[y][x] = 0; // air
                }
            }
        }
    }

    private void buildLayersFromMask() {
        if (map == null || terrainMasked == null)
            return;

        terrainLayer = new BufferedImage(mapWidth, mapHeight, BufferedImage.TYPE_INT_ARGB);
        waterLayer = new BufferedImage(mapWidth, mapHeight, BufferedImage.TYPE_INT_ARGB);

        int fallbackTerrain = new Color(60, 40, 20).getRGB();
        int fallbackWater = new Color(30, 90, 180, 200).getRGB();

        for (int y = 0; y < mapHeight; y++) {
            for (int x = 0; x < mapWidth; x++) {

                if (map[y][x] == 1) {
                    if (terrainTexture != null) {
                        int tx = x % terrainTexture.getWidth();
                        int ty = y % terrainTexture.getHeight();
                        terrainLayer.setRGB(x, y, terrainTexture.getRGB(tx, ty));
                    } else {
                        terrainLayer.setRGB(x, y, fallbackTerrain);
                    }
                }

                if (map[y][x] == 2) {
                    if (waterTexture != null) {
                        int tx = x % waterTexture.getWidth();
                        int ty = y % waterTexture.getHeight();
                        waterLayer.setRGB(x, y, waterTexture.getRGB(tx, ty));
                    } else {
                        waterLayer.setRGB(x, y, fallbackWater);
                    }
                }
            }
        }
    }

    // Gettteur et Setteur

    public void setCurrentWorm(WormView worm) {// va permettre de definir le verre que l'utilisateur control
        CurrentWormView = worm;
        CurrentWormModel = worm.getmodel();
    }

    public int getindexCurrentWorm() {
        return indexCurrentWorm;
    }

    public void setindexCurrentWorm(int i) {
        indexCurrentWorm = i;
    }

    public void setIndexTeam(int i) {
        indexteam = i % 2;
    }

    public int getindexteam() {
        return indexteam;
    }

    public TeamView getCurrentTeam() {
        return tabTeam[indexteam];
    }

    public TeamView[] getTabTeam() {
        return tabTeam;
    }

    public void setTeamtab(TeamView t1, TeamView t2) {
        tabTeam[0] = t1;
        tabTeam[1] = t2;
        setTeam1(t1);
        setTeam2(t2);
    }

    public void setTeam1(TeamView t1) {
        team1 = t1;
    }

    public void setTeam2(TeamView t2) {
        team2 = t2;
    }

    public void setTour(TourView tour) {
        this.tour = tour;
    }

    // injection depuis GameWindow
    public void setInventoryUI(InventoryPanel inventoryPanel, JPanel inventoryBackdrop) {
        this.inventoryPanel = inventoryPanel;
        this.inventoryBackdrop = inventoryBackdrop;

        // clic inventaire => sélection arme dans le modèle de tir
        if (this.inventoryPanel != null) {
            this.inventoryPanel.setOnWeaponSelected(weaponName -> {
                if (CurrentWormModel == null || CurrentWormModel.getTeam() == null)
                    return;

                Team activeTeam = CurrentWormModel.getTeam();
                if (activeTeam.getInventaire() == null)
                    return;

                for (Weapon w : activeTeam.getInventaire()) {
                    if (w != null && w.getNom() != null && w.getNom().equalsIgnoreCase(weaponName)) {
                        shootingModel.cmdSelectWeapon(w);
                        break;
                    }
                }
            });
        }

        // clic sur le voile => fermeture inventaire + reprise du jeu
        if (this.inventoryBackdrop != null) {
            this.inventoryBackdrop.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (GamePanel.this.inventoryPanel != null && GamePanel.this.inventoryPanel.isVisible()) {
                        GamePanel.this.inventoryPanel.setVisible(false);
                        GamePanel.this.inventoryBackdrop.setVisible(false);
                        GamePanel.this.unfreezeGameForInventory();
                    }
                }
            });
        }
    }

    // gel du jeu pendant l'inventaire
    public void freezeGameForInventory() {
        if (paused)
            return;
        paused = true;

        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop();
        }
        repaint();
    }

    // reprise du jeu après fermeture inventaire
    public void unfreezeGameForInventory() {
        if (!paused)
            return;
        paused = false;

        if (gameTimer != null && !gameTimer.isRunning()) {
            gameTimer.start();
        }

        requestFocusInWindow();
        repaint();
    }

    // ===================================================
    // Méthodes pour spawner les vers aléatoirement
    // ===================================================

    private void randomizeAllWormSpawns() {
        if (team1 == null || team2 == null)
            return;

        int W = Math.max(1, getWidth());
        int H = Math.max(1, getHeight());

        if (W <= 2 || H <= 2) {
            Dimension pref = getPreferredSize();
            if (pref != null && pref.width > 0 && pref.height > 0) {
                W = pref.width;
                H = pref.height;
            } else {
                W = 1000;
                H = 700;
            }
        }

        List<Rectangle> used = new java.util.ArrayList<>();

        // spawn equipe1 worms
        for (WormView wv : team1.getTeam()) {
            if (wv == null || wv.getmodel() == null)
                continue;
            spawnOneWormOnTerrain(wv.getmodel(), used, W, H);
        }

        // spawn equipe2 worms
        for (WormView wv : team2.getTeam()) {
            if (wv == null || wv.getmodel() == null)
                continue;
            spawnOneWormOnTerrain(wv.getmodel(), used, W, H);
        }
    }

    private void spawnOneWormOnTerrain(Worm worm, List<Rectangle> used, int panelW, int panelH) {
        int ww = Math.max(6, worm.getHitboxWidth());
        int wh = Math.max(6, worm.getHitboxHeight());

        int marginX = Math.max(10, ww);
        int tries = 600;

        for (int t = 0; t < tries; t++) {
            int x = marginX + spawnRng.nextInt(Math.max(1, panelW - 2 * marginX));

            int groundY = getGroundY(x, ww, 0);
            if (groundY < 0)
                continue;

            int y = groundY - wh;
            if (y < 0 || y + wh >= panelH)
                continue;

            Rectangle hb = new Rectangle(new Position(x, y), ww, wh);

            if (collideWithTerrain(hb))
                continue;
            if (collideWithWater(hb))
                continue;

            boolean overlaps = false;
            for (Rectangle other : used) {
                if (other != null && hb.overlap(other)) {
                    overlaps = true;
                    break;
                }
            }
            if (overlaps)
                continue;

            setWormPosition(worm, x, y);

            used.add(hb);
            return;
        }
    }

    private void setWormPosition(Worm worm, int x, int y) {
        worm.setPosition(new Position(x, y));
    }

    // ===================================================
    // Méthodes utilitaires (physique / gameplay)
    // ===================================================

    // Renvoie true si la position (x,y) est occupée par du terrain.
    public boolean isTerrain(int x, int y) {
        return map[y][x] == 1;
    }

    // Renvoie true si la position (x,y) est occupée par de l'eau.
    public boolean isWater(int x, int y) {
        return map[y][x] == 2;
    }

    // Renvoie true si la position (x,y) est occupée par de l'air.
    public boolean isAir(int x, int y) {
        return map[y][x] == 0;
    }

    // ===================================================
    // Affichage de la map visible
    // ===================================================

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        if (skyTexture != null) {
            g2.drawImage(skyTexture, 0, 0, getWidth(), getHeight(), null);
        }

        if (terrainLayer != null) {
            g2.drawImage(terrainLayer, 0, 0, getWidth(), getHeight(), null);
        }

        if (waterLayer != null) {
            g2.drawImage(waterLayer, 0, 0, getWidth(), getHeight(), null);
        }

        if (scoreImage != null) {

            g2.drawImage(scoreImage, (getWidth() - 350) / 2, 10, 350, 175, null);
        }

        int panelX = getWidth() / 2 - 350 / 2;
        int panelY = 10;

        g2.setFont(FontLoader.loadPixelFont(45));
        g2.setColor(Color.BLACK); // Ici la couleur

        drawCenteredText(g2, String.valueOf(game.getEquipeA().getScore().getTeamScoreManche()), panelX + 125,
                panelY + 80, 40, 65);
        drawCenteredText(g2, String.valueOf(game.getEquipeB().getScore().getTeamScoreManche()), panelX + 190,
                panelY + 80, 40, 65);

        g2.setFont(FontLoader.loadPixelFont(75));
        g2.setColor(Color.BLACK); // Ici la couleur

        drawCenteredText(g2, String.valueOf(game.getEquipeB().getScore().getTeamScoreGlobal()), panelX + 250,
                panelY + 15, 75, 130);
        drawCenteredText(g2, String.valueOf(game.getEquipeA().getScore().getTeamScoreGlobal()), panelX + 20,
                panelY + 15, 75, 130);

        drawExplosionFx(g2);

        if (!shootingModel.isCursorAimWeaponSelected()) {
            AimArcRenderer.draw(g2, shootingModel.getAimPreview());
        } else if (shootingModel.isAiming()) {
            // dessine un viseur simple (curseur) pour le fusil
            int cx = shootingModel.getAimTargetX();
            int cy = shootingModel.getAimTargetY();
            g2.setColor(Color.WHITE);
            g2.drawLine(cx - 6, cy, cx + 6, cy);
            g2.drawLine(cx, cy - 6, cx, cy + 6);
        }

        // dessiner TOUS les tirs actifs (Rifle multi-bullets)
        if (shootingModel.hasActiveShot()) {

            String selectedName = (shootingModel.getSelectedWeapon() != null
                    && shootingModel.getSelectedWeapon().getNom() != null)
                            ? shootingModel.getSelectedWeapon().getNom().trim()
                            : "";
            boolean grenadeSelected = selectedName.equalsIgnoreCase("Grenade");

            boolean grenadeLikeShot = grenadeSelected;
            List<String> shotTypes = shootingModel.getAllShotTypes();
            if (shotTypes != null) {
                for (String t : shotTypes) {
                    if (t == null)
                        continue;
                    if (t.contains("grenade") || t.contains("dynamite")) {
                        grenadeLikeShot = true;
                        break;
                    }
                }
            }

            if (!grenadeLikeShot) {

                // trail du fusil
                for (List<Position> tr : shootingModel.getAllShotTrails()) {
                    if (tr != null && tr.size() >= 2) {
                        java.awt.Composite oldComp = g2.getComposite();
                        g2.setColor(Color.WHITE);

                        for (int i = 1; i < tr.size(); i++) {
                            float t = (float) i / (float) tr.size();
                            float alpha = 0.85f * (1.0f - t);

                            g2.setComposite(
                                    java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, alpha));

                            Position a = tr.get(i - 1);
                            Position b = tr.get(i);
                            g2.drawLine(a.getPositionX(), a.getPositionY(), b.getPositionX(), b.getPositionY());
                        }

                        g2.setComposite(oldComp);
                    }
                }

                // balle = image sur la vraie position + angle robuste (pas bloqué à 0 au 1er
                // frame)
                List<Position> heads = shootingModel.getAllShotPoints();
                List<List<Position>> trails = shootingModel.getAllShotTrails();
                List<String> types = shootingModel.getAllShotTypes();

                // trail du bazooka
                List<List<Position>> allTrails = shootingModel.getAllShotTrails();
                if (types != null && allTrails != null) {
                    for (int ti = 0; ti < allTrails.size() && ti < types.size(); ti++) {
                        String tname = (types.get(ti) != null) ? types.get(ti) : "";
                        if (!tname.contains("bazooka"))
                            continue;

                        List<Position> tr = allTrails.get(ti);
                        if (tr == null || tr.size() < 2)
                            continue;

                        java.awt.Composite oldComp = g2.getComposite();
                        java.awt.Color oldColor = g2.getColor();

                        g2.setColor(new java.awt.Color(255, 140, 0)); // orange

                        for (int i = 1; i < tr.size(); i++) {
                            float tt = (float) i / (float) tr.size();
                            float alpha = 0.85f * (1.0f - tt);

                            g2.setComposite(
                                    java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, alpha));

                            Position a = tr.get(i - 1);
                            Position b = tr.get(i);
                            g2.drawLine(a.getPositionX(), a.getPositionY(), b.getPositionX(), b.getPositionY());
                        }

                        g2.setComposite(oldComp);
                        g2.setColor(oldColor);
                    }
                }

                int headCount = (heads != null) ? heads.size() : 0;

                // s'assurer que le cache a la bonne taille
                while (cachedBulletAngles.size() < headCount) {
                    cachedBulletAngles.add(0.0);
                }

                for (int i = 0; i < headCount; i++) {
                    Position head = heads.get(i);
                    if (head == null)
                        continue;

                    double angle = cachedBulletAngles.get(i);
                    boolean angleUpdated = false;

                    if (trails != null && i < trails.size()) {
                        List<Position> tr = trails.get(i);

                        if (tr != null && tr.size() >= 2) {
                            Position newest = tr.get(0); // head (le plus récent)
                            Position prev = null;

                            // chercher un point précédent différent (évite dx=dy=0)
                            for (int j = 1; j < tr.size(); j++) {
                                Position cand = tr.get(j);
                                if (cand == null)
                                    continue;

                                if (cand.getPositionX() != newest.getPositionX()
                                        || cand.getPositionY() != newest.getPositionY()) {
                                    prev = cand;
                                    break;
                                }
                            }

                            if (prev != null) {
                                int dx = newest.getPositionX() - prev.getPositionX();
                                int dy = newest.getPositionY() - prev.getPositionY();
                                if (dx != 0 || dy != 0) {
                                    angle = Math.atan2(dy, dx);
                                    cachedBulletAngles.set(i, angle);
                                    angleUpdated = true;
                                }
                            }
                        }

                        // si trail trop courte / identique, calculer depuis muzzle -> head
                        if (!angleUpdated && tr != null && tr.size() >= 1) {
                            Position muzzle = computeMuzzlePositionForBullet(CurrentWormModel);
                            int dx = head.getPositionX() - muzzle.getPositionX();
                            int dy = head.getPositionY() - muzzle.getPositionY();

                            if (dx != 0 || dy != 0) {
                                angle = Math.atan2(dy, dx);
                                cachedBulletAngles.set(i, angle);
                                angleUpdated = true;
                            }
                        }
                    }

                    // dernier fallback pour éviter angle=0 (frame initial) => prendre l'angle de
                    // visée actuel
                    if (!angleUpdated && cachedBulletAngles.get(i) == 0.0) {
                        angle = shootingModel.getAimAngleRad();
                        cachedBulletAngles.set(i, angle);
                    }

                    boolean isBazookaShot = (types != null && i < types.size() && types.get(i) != null
                            && types.get(i).contains("bazooka"));

                    if (isBazookaShot) {
                        drawBazookaProjectile(g2, head.getPositionX(), head.getPositionY(), angle);
                    } else {
                        drawRifleBullet(g2, head.getPositionX(), head.getPositionY(), angle);
                    }

                }

                // si moins de têtes que dans le cache (projectiles morts), on réduit
                while (cachedBulletAngles.size() > headCount) {
                    cachedBulletAngles.remove(cachedBulletAngles.size() - 1);
                }

            } else if (grenadeLikeShot) {
                // projectile grenade et autres explosifs
                List<Position> pts = shootingModel.getAllShotPoints();
                List<String> types = shootingModel.getAllShotTypes();

                int n = (pts != null) ? pts.size() : 0;
                for (int i = 0; i < n; i++) {
                    Position p = pts.get(i);
                    if (p == null)
                        continue;

                    String t = (types != null && i < types.size() && types.get(i) != null) ? types.get(i) : "";
                    boolean isDynamite = t.contains("dynamite");

                    if (isDynamite) {
                        drawDynamiteProjectile(g2, p.getPositionX(), p.getPositionY());
                        drawDynamitePulse(g2, p.getPositionX(), p.getPositionY()); // (clignote)
                    } else {
                        drawGrenadeProjectile(g2, p.getPositionX(), p.getPositionY());
                    }
                }
            }

        }

        if (CurrentWormView != null && CurrentWormModel != null && !CurrentWormModel.estMort()) {
            CurrentWormView.draw(g);

            if (arrow != null) {
                g2.drawImage(arrow, CurrentWormModel.getX() + 10, CurrentWormModel.getY() - 15, 20, 20, null);
            }
        }

        for (WormView worm : team1.getTeam()) {
            if (worm == null || worm.getmodel() == null)
                continue;
            if (worm.getmodel().estMort())
                continue;
            worm.draw(g);
            int pv = worm.getmodel().getVie();
            BufferedImage pvShown = loadpv(pv, pvBlueTeam);
            g2.drawImage(pvShown, worm.getmodel().getX(), worm.getmodel().getY() - 45, 30, 30, null);
        }

        for (WormView worm : team2.getTeam()) {
            if (worm == null || worm.getmodel() == null)
                continue;
            if (worm.getmodel().estMort())
                continue;
            worm.draw(g);
            int pv = worm.getmodel().getVie();
            BufferedImage pvShown = loadpv(pv, pvRedTeam);
            g2.drawImage(pvShown, worm.getmodel().getX(), worm.getmodel().getY() - 45, 30, 30, null);
        }

        /* Dessin de l'arme sur le ver actif */
        if (CurrentWormModel != null && !CurrentWormModel.estMort()) {
            float angle = shootingModel.getAimAngleRad();
            int frame = shootingModel.getWeaponAnimFrame();

            String weaponName = (shootingModel.getSelectedWeapon() != null)
                    ? shootingModel.getSelectedWeapon().getNom()
                    : null;

            weaponView.draw(g2, CurrentWormModel, angle, frame, weaponName);
        }
    }

    // rendu du sprite grenade pour un projectile
    private void drawGrenadeProjectile(Graphics2D g2, int x, int y) {
        if (g2 == null)
            return;

        if (grenadeProjectileImg == null) {
            // fallback si l'image est introuvable
            g2.setColor(Color.WHITE);
            g2.fillOval(x - 2, y - 2, 4, 4);
            return;
        }

        int iw = grenadeProjectileImg.getWidth();
        int ih = grenadeProjectileImg.getHeight();
        if (iw <= 0 || ih <= 0)
            return;

        double s = Math.min((double) GRENADE_PROJECTILE_MAX_PX / (double) iw,
                (double) GRENADE_PROJECTILE_MAX_PX / (double) ih);

        int rw = (int) Math.max(1, Math.round(iw * s));
        int rh = (int) Math.max(1, Math.round(ih * s));

        int dx = x - rw / 2;
        int dy = y - rh / 2;

        g2.drawImage(grenadeProjectileImg, dx, dy, rw, rh, null);
    }

    // rendu du sprite dynamite pour un projectile
    private void drawDynamiteProjectile(Graphics2D g2, int x, int y) {
        if (g2 == null)
            return;

        if (dynamiteProjectileImg == null) {
            // fallback: try grenade, else dot
            if (grenadeProjectileImg != null) {
                drawGrenadeProjectile(g2, x, y);
                return;
            }
            g2.setColor(Color.WHITE);
            g2.fillOval(x - 2, y - 2, 4, 4);
            return;
        }

        int iw = dynamiteProjectileImg.getWidth();
        int ih = dynamiteProjectileImg.getHeight();
        if (iw <= 0 || ih <= 0)
            return;

        double s = Math.min((double) DYNAMITE_PROJECTILE_MAX_PX / (double) iw,
                (double) DYNAMITE_PROJECTILE_MAX_PX / (double) ih);

        int rw = (int) Math.max(1, Math.round(iw * s));
        int rh = (int) Math.max(1, Math.round(ih * s));

        int dx = x - rw / 2;
        int dy = y - rh / 2;

        g2.drawImage(dynamiteProjectileImg, dx, dy, rw, rh, null);
    }

    // clignotement / visuel du dynamite (pulse)
    private void drawDynamitePulse(Graphics2D g2, int x, int y) {
        if (g2 == null)
            return;

        // cycle de 36 ticks (environ 0.6s à 60fps)
        int period = 36;
        float ph = (period <= 0) ? 0f : (float) (dynamitePulseTick % period) / (float) period;

        // pulse
        float s = (float) Math.abs(Math.sin(ph * Math.PI));

        float alpha = 0.10f + 0.55f * s;
        int r = 8 + (int) Math.round(10 * s);

        Composite oldComp = g2.getComposite();
        Color oldColor = g2.getColor();
        Stroke oldStroke = g2.getStroke();

        g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER,
                Math.max(0f, Math.min(1f, alpha))));
        g2.setColor(new java.awt.Color(255, 80, 80)); // (rouge "danger")
        g2.setStroke(new java.awt.BasicStroke(2.0f));

        g2.drawOval(x - r, y - r, r * 2, r * 2);

        g2.setStroke(oldStroke);
        g2.setColor(oldColor);
        g2.setComposite(oldComp);
    }

    // rendu du sprite bazooka pour un projectile orientée selon la direction
    private void drawBazookaProjectile(Graphics2D g2, int x, int y, double angleRad) {
        if (g2 == null)
            return;

        if (bazookaProjectileImg == null) {
            g2.setColor(Color.WHITE);
            g2.fillOval(x - 2, y - 2, 4, 4);
            return;
        }

        int iw = bazookaProjectileImg.getWidth();
        int ih = bazookaProjectileImg.getHeight();
        if (iw <= 0 || ih <= 0)
            return;

        double s = Math.min((double) BAZOOKA_PROJECTILE_MAX_PX / (double) iw,
                (double) BAZOOKA_PROJECTILE_MAX_PX / (double) ih);

        AffineTransform old = g2.getTransform();
        AffineTransform tx = new AffineTransform(old);

        tx.translate(x, y);

        tx.rotate(angleRad + Math.PI / 2.0);

        tx.scale(s, s);
        tx.translate(-iw / 2.0, -ih / 2.0);

        g2.setTransform(tx);
        g2.drawImage(bazookaProjectileImg, 0, 0, null);
        g2.setTransform(old);
    }

    // rendu de la balle (fusil) orientée selon la direction (rotation)
    private void drawRifleBullet(Graphics2D g2, int x, int y, double angleRad) {
        if (g2 == null)
            return;

        if (rifleBulletImg == null) {
            // fallback si l'image est introuvable
            g2.setColor(Color.WHITE);
            g2.fillOval(x - 2, y - 2, 4, 4);
            return;
        }

        int iw = rifleBulletImg.getWidth();
        int ih = rifleBulletImg.getHeight();
        if (iw <= 0 || ih <= 0)
            return;

        double s = Math.min((double) RIFLE_BULLET_MAX_PX / (double) iw,
                (double) RIFLE_BULLET_MAX_PX / (double) ih);

        AffineTransform old = g2.getTransform();
        AffineTransform tx = new AffineTransform(old);

        // centre sur la position du projectile
        tx.translate(x, y);

        // rotation selon la direction de déplacement (0 rad = vers la droite)
        tx.rotate(angleRad);

        // scale (taille de la balle)
        tx.scale(s, s);

        // dessiner autour du centre de l'image
        tx.translate(-iw / 2.0, -ih / 2.0);

        g2.setTransform(tx);
        g2.drawImage(rifleBulletImg, 0, 0, null);
        g2.setTransform(old);
    }

    private void drawCenteredText(Graphics2D g2, String text, int x, int y, int width, int height) {
        FontMetrics fm = g2.getFontMetrics();
        int textX = x + (width - fm.stringWidth(text)) / 2;
        int textY = y + ((height - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(text, textX, textY);
    }

    private void drawExplosionFx(Graphics2D g2) {
        if (g2 == null || explosionFx.isEmpty())
            return;

        java.awt.Composite oldComp = g2.getComposite();
        java.awt.Color oldColor = g2.getColor();
        java.awt.RenderingHints oldHints = g2.getRenderingHints();

        g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

        for (ExplosionFx fx : explosionFx) {
            float t = (fx.maxAge <= 0) ? 1f : (fx.age / (float) fx.maxAge);
            t = Math.max(0f, Math.min(1f, t));

            float alpha = 0.95f * (1f - t);
            alpha = Math.max(0f, Math.min(1f, alpha));

            float grow = 0.45f + 0.95f * t;
            int baseR = (int) Math.round(fx.radius * grow);
            baseR = Math.max(6, baseR);

            long seed = ((long) fx.x * 73856093L) ^ ((long) fx.y * 19349663L) ^ (fx.radius * 83492791L);
            java.util.Random rng = new java.util.Random(seed);

            int puffs = 16;

            for (int i = 0; i < puffs; i++) {
                float k = i / (float) (puffs - 1);

                double a = rng.nextDouble() * Math.PI * 2.0;
                double dist = (0.15 + rng.nextDouble() * 0.85) * baseR * (0.55 + 0.65 * t);

                int px = fx.x + (int) Math.round(Math.cos(a) * dist);
                int py = fx.y + (int) Math.round(Math.sin(a) * dist);

                float puffScale = (0.55f + 0.75f * (1f - k));
                int pr = (int) Math.round((baseR * 0.55) * puffScale);
                pr = Math.max(4, pr);

                float puffAlpha = alpha * (0.35f + 0.65f * (1f - k));
                puffAlpha = Math.max(0f, Math.min(1f, puffAlpha));

                g2.setComposite(java.awt.AlphaComposite.getInstance(
                        java.awt.AlphaComposite.SRC_OVER, puffAlpha));

                g2.setColor(java.awt.Color.WHITE);
                g2.fillOval(px - pr, py - pr, pr * 2, pr * 2);
            }

            if (t < 0.25f) {
                float coreAlpha = 0.9f * (1f - (t / 0.25f));
                g2.setComposite(java.awt.AlphaComposite.getInstance(
                        java.awt.AlphaComposite.SRC_OVER, Math.max(0f, coreAlpha)));
                int coreR = Math.max(3, (int) (fx.radius * 0.35));
                g2.setColor(java.awt.Color.WHITE);
                g2.fillOval(fx.x - coreR, fx.y - coreR, coreR * 2, coreR * 2);
            }
        }

        g2.setRenderingHints(oldHints);
        g2.setComposite(oldComp);
        g2.setColor(oldColor);
    }

    // calcule une position de "muzzle" côté GamePanel (pour orienter la balle au
    // 1er frame)
    private Position computeMuzzlePositionForBullet(Worm worm) {
        if (worm == null)
            return new Position(0, 0);

        int cx = worm.getX() + worm.getHitboxWidth() / 2;
        int cy = worm.getY() + worm.getHitboxHeight() / 2;

        int offset = Math.max(6, worm.getHitboxWidth() / 3);
        int mx = worm.isFacingRight() ? (cx + offset) : (cx - offset);

        return new Position(mx, cy);
    }

    @Override
    public int getGroundY(int x, int width, int startY) {
        if (map == null || terrainMasked == null)
            return -1;

        // convertir les coordonnées du panel en coordonnées de la map réelle
        float scaleX = (float) mapWidth / getWidth();
        float scaleY = (float) mapHeight / getHeight();

        int mapX = (int) (x * scaleX);
        int mapStartY = (int) (startY * scaleY);
        int mapW = (int) (width * scaleX);

        // limiter les valeurs pour éviter les débordements
        mapX = Math.max(0, Math.min(mapWidth - 1, mapX));
        mapW = Math.max(1, mapW);

        // Scan vers le bas pour trouver le premier pixel de terrain
        for (int y = Math.max(0, mapStartY); y < mapHeight; y++) {
            for (int xx = mapX; xx < mapX + mapW; xx++) {
                if (xx >= 0 && xx < mapWidth && map[y][xx] == 1) {

                    return (int) (y / scaleY);
                }
            }
        }

        return -1;
    }

    public int panelToMapX(int panelX) {
        if (mapWidth == 0 || getWidth() == 0)
            return 0;
        float scaleX = (float) mapWidth / getWidth();
        int mapX = (int) (panelX * scaleX);
        return Math.max(0, Math.min(mapWidth - 1, mapX));
    }

    public int panelToMapY(int panelY) {
        if (mapHeight == 0 || getHeight() == 0)
            return 0;
        float scaleY = (float) mapHeight / getHeight();
        int mapY = (int) (panelY * scaleY);
        return Math.max(0, Math.min(mapHeight - 1, mapY));
    }

    public int mapToPanelX(int mapX) {
        if (mapWidth == 0)
            return 0;
        float scaleX = (float) getWidth() / mapWidth;
        return (int) (mapX * scaleX);
    }

    public int mapToPanelY(int mapY) {
        if (mapHeight == 0)
            return 0;
        float scaleY = (float) getHeight() / mapHeight;
        return (int) (mapY * scaleY);
    }

    // ========================
    // Collision avec la map
    // ========================

    @Override
    public boolean collideWithTerrain(Rectangle hitbox) {
        if (map == null || hitbox == null)
            return false;

        int mapLeft = panelToMapX(hitbox.getLeft());
        int mapRight = panelToMapX(hitbox.getRight());
        int mapTop = panelToMapY(hitbox.getTop());
        int mapBottom = panelToMapY(hitbox.getBottom());

        for (int y = mapTop; y <= mapBottom; y++) {
            for (int x = mapLeft; x <= mapRight; x++) {
                if (y >= 0 && y < mapHeight && x >= 0 && x < mapWidth && map[y][x] == 1) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean collideWithWater(Rectangle hitbox) {
        if (map == null || hitbox == null)
            return false;

        int mapLeft = panelToMapX(hitbox.getLeft());
        int mapRight = panelToMapX(hitbox.getRight());
        int mapTop = panelToMapY(hitbox.getTop());
        int mapBottom = panelToMapY(hitbox.getBottom());

        for (int y = mapTop; y <= mapBottom; y++) {
            for (int x = mapLeft; x <= mapRight; x++) {
                if (y >= 0 && y < mapHeight && x >= 0 && x < mapWidth && map[y][x] == 2) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void damageTerrainCircle(int centerX, int centerY, int radius) {
        // Supprime une zone circulaire de terrain au point d'impact.
        if (map == null || terrainLayer == null)
            return;
        if (radius <= 0)
            return;
        if (getWidth() <= 0 || getHeight() <= 0 || mapWidth <= 0 || mapHeight <= 0)
            return;

        int cx = panelToMapX(centerX);
        int cy = panelToMapY(centerY);

        float scaleX = (float) mapWidth / Math.max(1, getWidth());
        float scaleY = (float) mapHeight / Math.max(1, getHeight());

        float rx = Math.max(1f, radius * scaleX);
        float ry = Math.max(1f, radius * scaleY);

        int minX = clamp((int) (cx - rx - 1), 0, mapWidth - 1);
        int maxX = clamp((int) (cx + rx + 1), 0, mapWidth - 1);
        int minY = clamp((int) (cy - ry - 1), 0, mapHeight - 1);
        int maxY = clamp((int) (cy + ry + 1), 0, mapHeight - 1);

        float invRx2 = 1.0f / (rx * rx);
        float invRy2 = 1.0f / (ry * ry);

        for (int y = minY; y <= maxY; y++) {
            float dy = (y - cy);
            for (int x = minX; x <= maxX; x++) {
                float dx = (x - cx);

                // Cercle en coordonnées écran => ellipse en coordonnées map si l'échelle X/Y
                // diffère.
                float v = (dx * dx) * invRx2 + (dy * dy) * invRy2;
                if (v <= 1.0f) {
                    if (map[y][x] == 1) {
                        map[y][x] = 0; // air
                        terrainLayer.setRGB(x, y, 0x00000000); // transparent
                    }
                }
            }
        }
    }

    private static int clamp(int v, int lo, int hi) {
        if (v < lo)
            return lo;
        if (v > hi)
            return hi;
        return v;
    }

}