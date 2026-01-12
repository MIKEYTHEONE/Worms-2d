package worms;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import worms.view.console.GameLoopConsole;
import worms.view.gui.GameWindow;

public class Main {
    /** 
     * @param args
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage : java Main --console | --gui");
            return;
        }

        switch (args[0]) {
            case "--console":
                GameLoopConsole.main(null);
                break;
            case "--gui":
                SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run(){
                                try {
                                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                                } catch (Exception ignored) {}

                                new GameWindow().setVisible(true);
                            }
                        });
                break;
            default:
                System.out.println("Argument inconnu : " + args[0]);
                System.out.println("Utilisez --console pour le mode texte, --gui pour le mode graphique");
                break;
        }
    }
}