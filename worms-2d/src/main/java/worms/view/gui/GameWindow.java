package worms.view.gui;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;

import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.OverlayLayout;

import worms.controller.WeaponController;
import worms.controller.WormController;
import worms.model.Settings;

import worms.view.gui.inventory.InventoryBootstrap;
import worms.view.gui.inventory.InventoryPanel;

public class GameWindow extends JFrame {

    /** Identifiant du panneau d'introduction (splash screen). */
    public static final String CARD_SPLASH = "splash";
    /** Identifiant du menu principal. */
    public static final String CARD_MENU = "menu";
    /** Identifiant du panneau des options. */
    public static final String CARD_OPTIONS = "options";
    /** Identifiant du panneau du jeu (partie en cours). */
    public static final String CARD_GAME = "game";
    /** Identifiant du panneau des options a partir du panel de pause. */
    public static final String CARD_PAUSE_OPTIONS = "pause_options";
    public static final String CARD_LOAD = "load";

    /** Paramètres courants du jeu, modifiables via le panneau des options. */
    private Settings settings = new Settings();

    /** Gestionnaire permettant d'afficher un écran parmi plusieurs. */
    private final CardLayout cards = new CardLayout();

    /** Conteneur racine où tous les panneaux sont déposés. */
    private final JPanel root = new JPanel(cards);

    private OptionsPanel options;
    private GamePanel game;
    JLayeredPane layered = new JLayeredPane();
    private PauseOverlayPanel pause;
    private LoadSaveClass load;

    // inventaire (panel overlay)
    private InventoryPanel inventory;

    // voile noir (plein écran) derrière l'inventaire
    private JPanel inventoryBackdrop;

    private final GraphicsDevice screenDevice;

    /**
     * Initialise la fenêtre, charge tous les écrans et affiche le splash screen.
     */
    public GameWindow() {
        super("Worms 2D");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setUndecorated(true);
        setResizable(false);

        screenDevice = getGraphicsConfiguration().getDevice();

        // === Création des panneaux ===

        SplashScreenPanel splash = new SplashScreenPanel(this::showMainMenu);

        MainMenuPanel menu = new MainMenuPanel(this::startNewGame, this::openLoadGame, this::openOptions,
                this::quitApp);

        options = new OptionsPanel(settings,
                s -> {
                    this.settings = s;
                    showMainMenu();
                },
                this::showMainMenu);

        layered.setLayout(null);
        game = null;
        load = null;

        layered.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                syncLayerBounds();
            }
        });

        // === Ajout des panneaux au CardLayout ===

        root.add(splash, CARD_SPLASH);
        root.add(menu, CARD_MENU);
        root.add(options, CARD_OPTIONS);
        root.add(layered, CARD_GAME);

        setContentPane(root);

        // On démarre sur le splash screen
        cards.show(root, CARD_SPLASH);

        enterFullscreen();
    }

    private void enterFullscreen() {
        if (screenDevice != null && screenDevice.isDisplayChangeSupported()) {
            screenDevice.setFullScreenWindow(this);
        } else {
            setExtendedState(JFrame.MAXIMIZED_BOTH);

        }
        setVisible(true);
    }

    // Affiche le menu principal.
    public void showMainMenu() {
        cards.show(root, CARD_MENU);
    }

    // ==== Les actions du menu (boutons) ====
    // A implementer plus tard !!!

    // Lance une nouvelle partie.
    private void startNewGame() {
        // on instance le jeux ici
        setGame();
        load.setVisible(false);

    }

    public void setGame() {
        game = new GamePanel();
        new WormController(game);

        WeaponController weaponController = new WeaponController(game, game.getShootingModel());
        game.addMouseListener(weaponController);
        game.addMouseMotionListener(weaponController);

        load = new LoadSaveClass(game::saveGame, () -> {
            load.setVisible(false);
            showMainMenu();
        }, this::quitApp, game);
        pause = new PauseOverlayPanel(game::resumeGame,
                () -> {
                    pause.setVisible(false);
                    game.pauseGame();
                    showMainMenu();
                });

        // création inventaire (panel) centré
        inventory = InventoryBootstrap.createAndShow();
        inventory.setVisible(false);
        inventory.setOpaque(false);

        // pour OverlayLayout => centre le panel
        inventory.setAlignmentX(0.5f);
        inventory.setAlignmentY(0.5f);

        // création du voile noir plein écran (dessiné derrière l'inventaire)
        inventoryBackdrop = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(0, 0, 0, 170)); // noir quasi-transparent
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        inventoryBackdrop.setOpaque(false);
        inventoryBackdrop.setVisible(false);
        inventoryBackdrop.setAlignmentX(0.5f);
        inventoryBackdrop.setAlignmentY(0.5f);
        inventoryBackdrop.setFocusable(true); // prend le focus pour bloquer le clavier du jeu

        game.setPauseOverlay(pause);
        game.setsave(load);

        // injection inventaire + voile noir dans GamePanel (toggle + freeze)
        game.setInventoryUI(inventory, inventoryBackdrop);

        layered.removeAll();
        layered.add(game, Integer.valueOf(0));
        layered.add(inventoryBackdrop, Integer.valueOf(1));
        layered.add(inventory, Integer.valueOf(2)); // inventaire au-dessus du jeu
        layered.add(pause, Integer.valueOf(3)); // pause au-dessus inventaire
        layered.add(load, Integer.valueOf(4)); // load au-dessus de tout

        syncLayerBounds();

        layered.revalidate();
        layered.repaint();

        cards.show(root, CARD_GAME);

        game.requestFocusInWindow();

    }

    private void syncLayerBounds() {
        int W = layered.getWidth();
        int H = layered.getHeight();
        if (W <= 0 || H <= 0)
            return;

        if (game != null)
            game.setBounds(0, 0, W, H);
        if (inventoryBackdrop != null)
            inventoryBackdrop.setBounds(0, 0, W, H);
        if (pause != null)
            pause.setBounds(0, 0, W, H);
        if (load != null)
            load.setBounds(0, 0, W, H);

        if (inventory != null) {
            java.awt.Dimension pref = inventory.getPreferredSize();
            int iw = (pref != null) ? pref.width : 600;
            int ih = (pref != null) ? pref.height : 400;
            inventory.setBounds((W - iw) / 2, (H - ih) / 2, iw, ih);
        }
    }

    // Ouvre l'écran de chargement de partie (fonctionnalité future).
    private void openLoadGame() {
        setGame();
        load.setVisible(true);
    }

    // Affiche le panneau des options.
    private void openOptions() {
        options.refresh(settings);
        cards.show(root, CARD_OPTIONS);
    }

    // Quitte l'application.
    private void quitApp() {
        if (screenDevice != null && screenDevice.getFullScreenWindow() == this) {
            screenDevice.setFullScreenWindow(null);
        }
        dispose();
        System.exit(0);
    }

    public GamePanel getGame() {
        return game;
    }
}
