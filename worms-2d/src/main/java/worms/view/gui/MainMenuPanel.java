package worms.view.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class MainMenuPanel extends JPanel {
    private static final String ATLAS_PATH = "/ui/buttons/buttons_atlas.png";// atlas regroupant tous les sprites de boutons
    private static final String BG_PATH = "/ui/mainmenu/backgrounds/MainMenuBg.png";// image de fond du menu
    private static final String TITLE_PATH = "/ui/mainmenu/title/title_worms.png";// image du titre du menu

    private static final String BUTTON_PANEL_PATH = "/ui/mainmenu/panel/buttons_panel.png";// image de panneau derrière les boutons

    private static final int STATE_COLS = 3; // normal / hover / pressed
    private static final int ROWS = 4; // un bouton par ligne
    private static final int BUTTON_H = 64; // hauteur cible des boutons

    private static final int BASE_W = 1280;
    private static final int BASE_H = 720;

    private static final int BASE_TITLE_H = 360;
    private static final int BASE_TITLE_GAP = 48;
    private static final int BASE_BUTTONS_TOP_GAP = 90;

    // Padding du panneau derrière les boutons (scalé)
    private static final int BASE_PANEL_PAD_X = 28;
    private static final int BASE_PANEL_PAD_Y = 26;

    // =========================
    // CHANGE #1: extra vertical space inside the panel (top + bottom), scaled
    private static final int BASE_PANEL_EXTRA_Y = 10; // tweak this (6..20)
    // =========================

    // Valeurs scalées (mis à jour au resize)
    private int scaledButtonH = BUTTON_H;
    private int scaledTitleH = BASE_TITLE_H;
    private int scaledTitleGap = BASE_TITLE_GAP;
    private int scaledButtonsTopGap = BASE_BUTTONS_TOP_GAP;

    private int scaledPanelPadX = BASE_PANEL_PAD_X;
    private int scaledPanelPadY = BASE_PANEL_PAD_Y;

    private int scaledPanelExtraY = BASE_PANEL_EXTRA_Y;

    private BufferedImage backgroundImage;
    private BufferedImage buttonPanelImage;
    private BufferedImage atlasImg;
    private BufferedImage titleImage;
    private int tileW, tileH;

    private JPanel colButtons;
    private JButton btnPlay, btnLoad, btnOptions, btnQuit;

    private Component topSpacer;

    public MainMenuPanel(Runnable onNewGame, Runnable onLoad, Runnable onOptions, Runnable onQuit) {

        setLayout(new GridBagLayout()); // centrage propre du contenu
        setBackground(new Color(22, 25, 31)); // couleur fallback si le fond ne charge pas

        // On charge les images nécessaires
        loadImages();
        // On charge la grille de boutons depuis l’atlas
        loadAtlasGrid(STATE_COLS, ROWS);

        // Création des boutons en fonction de leur rang dans l’atlas et de leur action
        btnPlay = makeAtlasGridButton(0, onNewGame);
        btnLoad = makeAtlasGridButton(1, onLoad);
        btnOptions = makeAtlasGridButton(2, onOptions);
        btnQuit = makeAtlasGridButton(3, onQuit);

        // col is a normal JPanel (no drawing here -> prevents clipping)
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));

        topSpacer = Box.createVerticalStrut(scaledButtonsTopGap);
        col.add(topSpacer);

        // Alignement horizontal centré pour chaque élément
        btnPlay.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLoad.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnOptions.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnQuit.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Espacements verticaux entre les éléments
        col.add(btnPlay);
        col.add(Box.createVerticalStrut(8));
        col.add(btnLoad);
        col.add(Box.createVerticalStrut(8));
        col.add(btnOptions);
        col.add(Box.createVerticalStrut(8));
        col.add(btnQuit);

        col.setMaximumSize(col.getPreferredSize()); // évite que la colonne s’étire trop
        this.colButtons = col;

        // Positionnement de la colonne dans le GridBagLayout
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1;
        gc.weighty = 1;
        gc.anchor = GridBagConstraints.CENTER;
        gc.fill = GridBagConstraints.NONE;
        add(col, gc);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                rescaleUI();
            }
        });

        SwingUtilities.invokeLater(this::rescaleUI);
    }

    private void loadImages() {
        try {
            // Chargement de l’image de fond
            backgroundImage = ImageIO.read(getClass().getResource(BG_PATH));
        } catch (Exception e) {
            System.err.println("[MainMenuPanel] background not found");
        }

        try {
            // Chargement de l’image du titre
            titleImage = ImageIO.read(getClass().getResource(TITLE_PATH));
        } catch (Exception e) {
            System.err.println("[MainMenuPanel] title not found : " + TITLE_PATH);
            titleImage = null;
        }

        try {
            // Chargement du panneau derrière les boutons
            buttonPanelImage = ImageIO.read(getClass().getResource(BUTTON_PANEL_PATH));
        } catch (Exception e) {
            System.err.println("[MainMenuPanel] button panel not found : " + BUTTON_PANEL_PATH);
            buttonPanelImage = null;
        }
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        paintTitleOverlay(g);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // On scale le fond pour couvrir tout l’écran, façon "cover"
        if (backgroundImage != null) {
            int iw = backgroundImage.getWidth(), ih = backgroundImage.getHeight();
            int pw = getWidth(), ph = getHeight();
            double sx = pw / (double) iw, sy = ph / (double) ih;
            double s = Math.max(sx, sy); // on choisit le scale qui remplit tout
            int dw = (int) Math.round(iw * s);
            int dh = (int) Math.round(ih * s);
            int dx = (pw - dw) / 2;
            int dy = (ph - dh) / 2;

            g2.drawImage(backgroundImage, dx, dy, dw, dh, null);
        }

        drawButtonsPanel(g2);

        g2.dispose();
    }

    private void drawButtonsPanel(Graphics2D g2) {
        if (buttonPanelImage == null || colButtons == null) return;

        Rectangle b = colButtons.getBounds();

        int extraTop = (topSpacer != null) ? topSpacer.getHeight() : 0;

        int x = b.x - scaledPanelPadX;


        int y = (b.y + extraTop) - scaledPanelPadY - scaledPanelExtraY;
        int w = b.width + scaledPanelPadX * 2;
        int h = (b.height - extraTop) + scaledPanelPadY * 2 + (scaledPanelExtraY * 2);

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(buttonPanelImage, x, y, w, h, null);
    }

    private void paintTitleOverlay(Graphics g) {
        if (titleImage == null || colButtons == null) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        Rectangle b = colButtons.getBounds();

        int th = scaledTitleH;
        double scale = th / (double) titleImage.getHeight();
        int tw = (int) Math.round(titleImage.getWidth() * scale);

        int x = (getWidth() - tw) / 2;
        int y = b.y - th - scaledTitleGap;
        y = Math.max(10, y);

        g2.drawImage(titleImage, x, y, tw, th, null);
        g2.dispose();
    }

    private void loadAtlasGrid(int cols, int rows) {
        // Charge l’atlas une seule fois / évite double chargement
        if (atlasImg != null) return;
        try {
            java.net.URL url = getClass().getResource(ATLAS_PATH);
            if (url == null) {
                System.err.println("[MainMenuPanel] Atlas not found: " + ATLAS_PATH);
                return;
            }
            // Lecture de l’image complète
            atlasImg = ImageIO.read(url);
            // Dimensions d’un tile
            tileW = atlasImg.getWidth() / cols;
            tileH = atlasImg.getHeight() / rows;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private BufferedImage cropTile(int row, int col) {
        // Découpe un sprite dans l’atlas selon la ligne/colonne
        int sx = col * tileW;
        int sy = row * tileH;
        return atlasImg.getSubimage(sx, sy, tileW, tileH);
    }

    private ImageIcon scaleToHeight(BufferedImage src, int targetH) {
        // Redimensionne un sprite à la hauteur voulue avec interpolation
        int w = src.getWidth(), h = src.getHeight();
        if (h == targetH) return new ImageIcon(src);
        double s = targetH / (double) h;
        int newW = (int) Math.round(w * s);

        BufferedImage out = new BufferedImage(newW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.drawImage(src, 0, 0, newW, targetH, null);
        g2.dispose();
        return new ImageIcon(out);
    }

    private JButton makeAtlasGridButton(int row, Runnable action) {
        // Si l’atlas a pas chargé, on fallback avec un bouton classique
        if (atlasImg == null) {
            JButton b = new JButton("Button");
            if (action != null) b.addActionListener(e -> action.run());
            return b;
        }

        // Récupération des 3 états du bouton dans l’atlas
        var baseNormal = cropTile(row, 0);
        var baseHover = cropTile(row, 1);
        var basePressed = cropTile(row, 2);

        // Mise à l’échelle des sprites
        ImageIcon iconNormal = scaleToHeight(baseNormal, BUTTON_H);
        ImageIcon iconHover = scaleToHeight(baseHover, BUTTON_H);
        ImageIcon iconPressed = scaleToHeight(basePressed, BUTTON_H);

        // Création du bouton custom
        JButton b = new JButton(iconNormal);
        b.setRolloverEnabled(true);
        b.setRolloverIcon(iconHover); // sprite hover
        b.setPressedIcon(iconPressed); // sprite pressed

        // store base sprites so rescaleButton() works
        b.putClientProperty("baseNormal", baseNormal);
        b.putClientProperty("baseHover", baseHover);
        b.putClientProperty("basePressed", basePressed);

        // On désactive toute la déco Swing pour garder seulement l’image
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder());
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFocusable(false);

        // Dimensions fixes basées sur l’icône
        int w = iconNormal.getIconWidth();
        Dimension d = new Dimension(w, BUTTON_H);
        b.setPreferredSize(d);
        b.setMinimumSize(d);
        b.setMaximumSize(d);

        // Action liée au clic
        if (action != null) b.addActionListener(e -> action.run());
        return b;
    }

    private void rescaleUI() {
        // Scale responsive basé sur la taille du panel vs la taille de référence
        double s = Math.min(getWidth() / (double) BASE_W, getHeight() / (double) BASE_H);

        // Clamp pour éviter des tailles extrêmes
        s = Math.max(0.6, Math.min(2.0, s));

        int newButtonH = (int) Math.round(BUTTON_H * s);
        int newTitleH = (int) Math.round(BASE_TITLE_H * s);
        int newTitleGap = (int) Math.round(BASE_TITLE_GAP * s);

        int newTopGap = (int) Math.round(BASE_BUTTONS_TOP_GAP * s);
        int newPadX = (int) Math.round(BASE_PANEL_PAD_X * s);
        int newPadY = (int) Math.round(BASE_PANEL_PAD_Y * s);

        int newExtraY = (int) Math.round(BASE_PANEL_EXTRA_Y * s);

        if (newButtonH == scaledButtonH &&
            newTitleH == scaledTitleH &&
            newTitleGap == scaledTitleGap &&
            newTopGap == scaledButtonsTopGap &&
            newPadX == scaledPanelPadX &&
            newPadY == scaledPanelPadY &&
            newExtraY == scaledPanelExtraY) {
            return;
        }

        scaledButtonH = newButtonH;
        scaledTitleH = newTitleH;
        scaledTitleGap = newTitleGap;

        scaledButtonsTopGap = newTopGap;
        scaledPanelPadX = newPadX;
        scaledPanelPadY = newPadY;

        scaledPanelExtraY = newExtraY;

        if (topSpacer instanceof JComponent jc) {
            Dimension d = new Dimension(0, scaledButtonsTopGap);
            jc.setPreferredSize(d);
            jc.setMinimumSize(d);
            jc.setMaximumSize(new Dimension(Integer.MAX_VALUE, scaledButtonsTopGap));
        }

        // On rescale les boutons (icônes + tailles)
        rescaleButton(btnPlay);
        rescaleButton(btnLoad);
        rescaleButton(btnOptions);
        rescaleButton(btnQuit);

        revalidate();
        repaint();
    }

    private void rescaleButton(JButton b) {
        if (b == null) return;

        BufferedImage baseNormal = (BufferedImage) b.getClientProperty("baseNormal");
        BufferedImage baseHover = (BufferedImage) b.getClientProperty("baseHover");
        BufferedImage basePressed = (BufferedImage) b.getClientProperty("basePressed");
        if (baseNormal == null || baseHover == null || basePressed == null) return;

        ImageIcon iconNormal = scaleToHeight(baseNormal, scaledButtonH);
        ImageIcon iconHover = scaleToHeight(baseHover, scaledButtonH);
        ImageIcon iconPressed = scaleToHeight(basePressed, scaledButtonH);

        b.setIcon(iconNormal);
        b.setRolloverIcon(iconHover);
        b.setPressedIcon(iconPressed);

        int w = iconNormal.getIconWidth();
        Dimension d = new Dimension(w, scaledButtonH);
        b.setPreferredSize(d);
        b.setMinimumSize(d);
        b.setMaximumSize(d);
    }
}