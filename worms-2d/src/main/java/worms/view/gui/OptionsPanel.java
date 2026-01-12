package worms.view.gui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.function.Consumer;

import javax.imageio.ImageIO;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import worms.model.Settings;

public class OptionsPanel extends JPanel{

    private final JSpinner spWormsPerTeam;  // spinner : nombre de worms par équipe
    private final JSpinner spTurnDuration;  // spinner : durée d’un tour
    private JComboBox<String> cbMapSize;    // choix futur de taille de map
     //activation du joeur coté ordinateur
    private final ButtonGroup groupeIa;
    private final JRadioButtonMenuItem menu;

    private BufferedImage bgImage;
    private static final String BG_PATH = "/ui/options/Options-BG.png";

    // Zones "virtuelles" où seront placés les contrôles + boutons
    private static final Rectangle CONTROLS_BOX = new Rectangle(155, 145, 770, 250);
    private static final Rectangle BUTTONS_BOX = new Rectangle(300, 395, 460, 80);

    private JPanel controls;  // panneau pour tous les réglages
    private JPanel buttons;   // panneau pour Apply / Back / Reset

    private OutlinedLabel lbWorms, lbTurn, lbMap,lbIa;  // Labels pixel-font avec contour
    private float baseFontSize = 18f;
    private float scale = 1f;  // facteur de scale dynamique si la fenêtre change

    public OptionsPanel(Settings settingsCourants, Consumer<Settings> onSave, Runnable onCancel){

        try {
            // Chargement du background
            bgImage = ImageIO.read(getClass().getResource(BG_PATH));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[OptionsPanel] Impossible de charger l'image de fond : " + BG_PATH);
        }
        
        setLayout(null);  // layout libre : on place manuellement controls / buttons

        // Spinners configurés selon les paramètres actuels
        spWormsPerTeam = new JSpinner(new SpinnerNumberModel(Settings.getWormsPerTeam(), 1, 8, 1));
        
        spTurnDuration = new JSpinner(new SpinnerNumberModel(Settings.getTurnDuration(), 10, 120, 5));

        

        // Combo de la taille de map (désactivé pour l’instant)
        cbMapSize = new JComboBox<>(new String[]{"Small", "Medium", "Large"});
        cbMapSize.setSelectedItem(Settings.getMapSize());
        cbMapSize.setEnabled(false);

        JRadioButton iaTrue=new JRadioButton("yes");
        iaTrue.setActionCommand("true");
        JRadioButton iaFalse=new JRadioButton("no");
        iaFalse.setActionCommand("false");
        
        
        groupeIa=new ButtonGroup();
        groupeIa.add(iaTrue);
        groupeIa.add(iaFalse);
        menu=new JRadioButtonMenuItem();
        menu.setLayout(new FlowLayout());
        menu.add(iaTrue);
        menu.add(iaFalse);

        // Labels stylés en police pixel + contour
        lbWorms = new OutlinedLabel("Worm per team");
        lbWorms.setFont(FontLoader.loadPixelFont(baseFontSize));
        lbWorms.setOutlineThickness(2);

        lbTurn = new OutlinedLabel("Round duration (in sec)");
        lbTurn.setFont(FontLoader.loadPixelFont(baseFontSize));
        lbTurn.setOutlineThickness(2);

        lbMap = new OutlinedLabel("Map size (TBD)");
        lbMap.setFont(FontLoader.loadPixelFont(baseFontSize));
        lbMap.setOutlineThickness(2);

        lbIa=new OutlinedLabel("Activation Ia");
        lbMap.setFont(FontLoader.loadPixelFont(baseFontSize));
        lbMap.setOutlineThickness(2);

        
        // PANEL DES CONTROLES
        controls = new JPanel(new GridBagLayout());
        controls.setOpaque(false);
        controls.setBounds(CONTROLS_BOX);  // position initiale
        add(controls);

        GridBagConstraints cc = new GridBagConstraints();
        cc.insets = new Insets(15, 20, 15, 20);
        cc.anchor = GridBagConstraints.LINE_START;
        cc.fill = GridBagConstraints.NONE;

        // Ajout des labels + spinners dans une grille
        cc.gridx = 0; cc.gridy = 0; controls.add(lbWorms, cc);
        cc.gridx = 1; cc.anchor = GridBagConstraints.CENTER; controls.add(spWormsPerTeam, cc); cc.anchor = GridBagConstraints.LINE_START;

        cc.gridx = 0; cc.gridy = 1; controls.add(lbTurn, cc);
        cc.gridx = 1; cc.anchor = GridBagConstraints.CENTER; controls.add(spTurnDuration, cc); cc.anchor = GridBagConstraints.LINE_START;

        cc.gridx = 0; cc.gridy = 2; controls.add(lbMap, cc);
        cc.gridx = 1; cc.anchor = GridBagConstraints.CENTER; controls.add(cbMapSize, cc); cc.anchor = GridBagConstraints.LINE_START;
        
        cc.gridx = 0; cc.gridy = 3; controls.add(lbIa, cc);
        cc.gridx = 1; cc.anchor = GridBagConstraints.CENTER; controls.add(menu, cc); cc.anchor = GridBagConstraints.LINE_START;
        // PANEL DES BOUTONS
        buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        buttons.setOpaque(false);
        buttons.setBounds(BUTTONS_BOX);
        add(buttons);

        JButton btnSave = makeButton("Apply");
        JButton btnCancel = makeButton("Back");
        JButton btnReset = makeButton("Reset");

        // Ajout des 3 boutons dans l’ordre
        buttons.add(btnReset);
        buttons.add(btnCancel);
        buttons.add(btnSave);


        // ACTION RESET → remet tout aux valeurs par défaut
        btnReset.addActionListener(e -> {
            Settings.resetDefaults();
            spWormsPerTeam.setValue(Settings.getWormsPerTeam());
            spTurnDuration.setValue(Settings.getTurnDuration());
            cbMapSize.setSelectedItem(Settings.getMapSize());
        });

        // ACTION BACK
        btnCancel.addActionListener(e -> {
            if (onCancel != null) onCancel.run();
        });

        // ACTION APPLY / SAVE
        btnSave.addActionListener(e -> {
            Settings.setWormsPerTeam((Integer)spWormsPerTeam.getValue());
            Settings.setTurnDuration((Integer)spTurnDuration.getValue());
            Settings.setMapSize(String.valueOf(cbMapSize.getSelectedItem()));
            Settings.setIa(Boolean.valueOf(groupeIa.getSelection().getActionCommand()));
            System.out.println(Settings.getWormsPerTeam());

            if(onSave != null) onSave.accept(settingsCourants);
        });

        // Adaptation auto quand la fenêtre se resize
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateScale();  // met à jour fonts / tailles / boutons
                centerBoxes();  // repositionne les blocs au centre
            }
        });
    }

    private void centerBoxes() {
        // Recentre les panneaux en fonction de la taille de la fenêtre + scale
        int panelW = getWidth();
        int panelH = getHeight();

        float vScale = Math.max(1f, panelH / 720f);

        int scaledControlsW = (int)(CONTROLS_BOX.width * scale);
        int scaledControlsH = (int)(CONTROLS_BOX.height * vScale);

        int scaledButtonsW = (int)(BUTTONS_BOX.width * scale);
        int scaledButtonsH = (int)(BUTTONS_BOX.height * vScale);

        // Placement du panneau de réglages
        int cx = (panelW - scaledControlsW) / 2;
        int cy = (panelH - scaledControlsH) / 2 - 40;
        controls.setBounds(cx, cy, scaledControlsW, scaledControlsH);

        // Placement du panneau de boutons juste en dessous
        int bx =(panelW - scaledButtonsW) / 2;
        int by = cy + scaledControlsH - (int)(5 * vScale);
        buttons.setBounds(bx, by, scaledButtonsW, scaledButtonsH);
    }

    private void updateScale() {
        // Scale basé sur la largeur par rapport à une base 1280px
        float newScale = getWidth() / 1280f;
        newScale = Math.max(1f, newScale);

        if(newScale == scale) return;
        scale = newScale;

        // Mise à jour dynamique des polices et contours
        float scaledFont = baseFontSize * scale;

        lbWorms.setFont(FontLoader.loadPixelFont(scaledFont));
        lbTurn.setFont(FontLoader.loadPixelFont(scaledFont));
        lbMap.setFont(FontLoader.loadPixelFont(scaledFont));
        lbIa.setFont(FontLoader.loadPixelFont(scaledFont));

        lbWorms.setOutlineThickness((int)(2 * scale));
        lbTurn.setOutlineThickness((int)(2 * scale));
        lbMap.setOutlineThickness((int)(2 * scale));
        lbIa.setOutlineThickness((int)(2 * scale));

        // Resize des spinners
        Dimension spinnerSize = new Dimension((int)(60 * scale), (int)(30 * scale));
        spWormsPerTeam.setPreferredSize(spinnerSize);
        spTurnDuration.setPreferredSize(spinnerSize);

        // Combo aussi
        cbMapSize.setPreferredSize(new Dimension((int)(120 * scale), (int)(30 * scale)));
        menu.setPreferredSize(new Dimension((int)(120 * scale), (int)(30 * scale)));

        // Boutons du bas
        for(Component c : buttons.getComponents()) {
            if(c instanceof JButton b) {
                b.setFont(b.getFont().deriveFont(12f * scale));
                b.setPreferredSize(new Dimension((int)(80 * scale), (int)(30 * scale)));
            }
        }

        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Simple affichage du fond sur toute la surface
        if(bgImage != null){
            g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), null);
        }
    }

    private JButton makeButton(String txt){
        // Bouton simple et propre
        JButton b = new JButton(txt);
        b.setFocusPainted(false);
        return b;
    }

    public void refresh(Settings s) {
        // Recharge l’UI à partir d’un Settings donné
        spWormsPerTeam.setValue(s.getWormsPerTeam());
        spTurnDuration.setValue(s.getTurnDuration());
        cbMapSize.setSelectedItem(s.getMapSize());
    }

}
