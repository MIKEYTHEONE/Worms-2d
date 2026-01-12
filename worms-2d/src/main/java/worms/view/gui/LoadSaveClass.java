package worms.view.gui;
 import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.time.LocalDateTime;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import worms.model.SaveLoad.SaveLoad;
    
    /**
    Panel qui affiche l'écran de sauvegarde/chargement
    deux mode :
    mode sauvegarde: permet de sauvegarder une partie
    mode chargement: permet de charger une partie
    */
public class LoadSaveClass extends JPanel {
    

   ActionListener CurrentActionList; //l'ecouteur d'evenement courant
    GamePanel game;
   SaveLoad model;
   

    static JButton[]tabButtons= new JButton[4];
    JPanel buttonpanel=new JPanel();

    public LoadSaveClass(Runnable show,Runnable onCancel,Runnable onQuit,GamePanel game){
        this.game=game;
        model=new SaveLoad();

        //Initialisation des boutons de sauvegarde/chargement
         buttonpanel.setLayout(new GridLayout(2,2));
        for(int i=0;i<tabButtons.length;i++){
            JButton b=new JButton("savegarde "+i);
            tabButtons[i]=b;
            if(CurrentActionList==null){
                tabButtons[i].addActionListener(e ->{showErrorWindow("choisissez un mode! (save ou load)");});
            }
            else{
                tabButtons[i].addActionListener(CurrentActionList);
            }
            buttonpanel.add(tabButtons[i]); 
        }
        buttonpanel.setSize(new Dimension( ));
        this.add(buttonpanel);
        //Initilisation bouton annexes
        JPanel annex=new JPanel();
        annex.setLayout(new GridLayout(5,1));
        //revenir dans le menu
         JButton btnCancel = new JButton("Back");
         annex.add(btnCancel);

         btnCancel.addActionListener(e -> {
            if (onCancel != null) onCancel.run();
        });
        //Activer mode chargement partie
        JButton load=new JButton("load");
        load.addActionListener(e->{this.setLoadMode();});
        annex.add(load);
        //Activer mode sauvegarde
        JButton save=new JButton("save");
        save.addActionListener(e->{this.setSaveMode();});
        annex.add(save);
        //quitter le jeu
        JButton quit=new JButton("quit");
        quit.addActionListener(e->{onQuit.run();});
        annex.add(quit);
        this.add(annex);

        
    }
    public void showErrorWindow(String m){
        JFrame error=new JFrame("error");
                        error.setSize(new Dimension(500,500));
                        error.setLayout(new FlowLayout());
                        JLabel message=new JLabel(m);
                        error.add(message);
                        JButton closeError=new JButton("ok");
                        closeError.addActionListener(event -> {error.setVisible(false);});
                        error.add(closeError);
                        error.setVisible(true);
    }
/**
 * Initialisation ActionListener qui gère la sauvegarde
 */
    public class SaveListener implements ActionListener{ //Initialisation ActionListener qui gère la sauvegarde
        @Override
        public void actionPerformed(ActionEvent e) {
            //savegarder le jeux et modifier le fond du boutons pour montrer que la sauvegarde est occupé
           
           for(int i=0;i<tabButtons.length;i++){ //on parcours tabButtons pour trouver quel bouton à été clické
                if(e.getSource()==tabButtons[i]){
                     model.save(game,"sauvegarde"+i+".txt"); 
                     //on modifie le fond du bouton pour faire savoir qu'il "contient"une sauvegarde
                     tabButtons[i].setBackground(Color.GREEN);
                     String date=LocalDateTime.now().toString();
                     tabButtons[i].setText("Sauvegarde effectué le:"+date);
                }
           }
          
          
        }
    }
/**
 * Initialisation ActionListener qui gère le chargement du jeu
 */
    public class LoadListener implements ActionListener{
         @Override
        public void actionPerformed(ActionEvent e) {
            for(int i=0;i<tabButtons.length;i++){
                if(e.getSource()==tabButtons[i]){//on detecte le bouton qui a été clické
                     if(!new File("savefiles/sauvegarde"+i+".txt").exists()){// on vérifie qu'il existe bien un fichier lié à ce boutton
                        //Si ce n'est pas le cas on affiche une fenêtre d'erreur
                        showErrorWindow("il n'y a pas de sauvegarde à charger");
                     }
                     else{ //on charge le fichier sauvegarder
                        File file=new File("savefiles/sauvegarde"+i+".txt");
                        model.load(file,game);
                        game.loadGame();//on affiche le GamePanel modifié
                        //on réafiche le jeu
                        

                     }
                }
                
           }
           
       
        }
    }

    
    /**
 * active le mode sauvegarde
 */

    public void setSaveMode(){
        CurrentActionList=new SaveListener();
        for (JButton tabButton : tabButtons) {
           tabButton.addActionListener(CurrentActionList);
       }

    }
     /**
 * active le mode chargement
 */
    public void setLoadMode(){
        CurrentActionList=new LoadListener();
        System.out.println(CurrentActionList.getClass().toString());
       for (JButton tabButton : tabButtons) {
           tabButton.addActionListener(CurrentActionList);
       }

    }

} 