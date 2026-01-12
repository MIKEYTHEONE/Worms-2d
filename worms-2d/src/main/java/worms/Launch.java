package worms;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;


import worms.view.gui.GameWindow;

public class Launch {
    public static void main(String[] args) {
        
           
                SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run(){
                                try {
                                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                                } catch (Exception ignored) {}

                                new GameWindow().setVisible(true);
                            }
                        });
              
        }
    }
