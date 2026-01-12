package worms.view.gui;
import java.awt.image.BufferedImage;
public interface LoadPv {
    //Interface qui sert à charger la bonne barre de pv selon le verre
    public default BufferedImage loadpv(int pv,BufferedImage[]tabPv){
        if(pv<=100&&pv>90){
                return tabPv[9];
            }
            else if (pv<=90&&pv>80) {
                return tabPv[8];
            }
            else if (pv<=80&&pv>70) {
                return tabPv[7];
            }
            else if (pv<=70&&pv>60) {
                return tabPv[6];
            }
            else if (pv<=60&&pv>50) {
                return tabPv[5];
            }
            else if (pv<=50&&pv>40) {
                return tabPv[4];
            }
            else if (pv<=40&&pv>30) {
                return tabPv[3];
            }
            else if (pv<=30&&pv>20) {
                return tabPv[2];
            }
            else if (pv<=20&&pv>10) {
                return tabPv[1];
            }
           
            else{
                return tabPv[0];
            }
    } 
}
