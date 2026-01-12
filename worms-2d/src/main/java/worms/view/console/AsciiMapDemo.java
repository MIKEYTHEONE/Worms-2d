// a mettre dans console
package worms.view.console;

import worms.model.maps.Ground;
import worms.model.maps.Map;
import worms.model.maps.Obstacles;
import worms.model.maps.Water;
import worms.model.Worm;
import worms.model.Position;


public class AsciiMapDemo{
    public static void main(String[] args){
        Map map1 = new Map(40,170);

        Water water = new Water(0,0,1,map1.getLength());

        Ground ground = new Ground(10,1,1,60);
        Ground ground2 = new Ground(100,1,1,60);

        Worm noa = new Worm("noa", new Position(65,2));

        Obstacles a = new Obstacles(12,2,1,50);
        Obstacles b = new Obstacles(14,3,1,46);
        Obstacles c = new Obstacles(16,4,1,42);
        Obstacles d = new Obstacles(18,5,1,38);
        Obstacles e = new Obstacles(20,6,1,130);
        Obstacles f = new Obstacles(108,2,1,50);
        Obstacles g = new Obstacles(110,3,1,46);
        Obstacles h = new Obstacles(112,4,1,42);
        Obstacles i = new Obstacles(114,5,1,38);
        Obstacles j = new Obstacles(0,7,1,52);
        Obstacles k = new Obstacles(0,8,1,10);
        Obstacles l = new Obstacles(0,9,1,8);
        Obstacles m = new Obstacles(0,10,1,6);
        Obstacles n = new Obstacles(30,8,1,20);
        Obstacles o = new Obstacles(32,9,1,20);
        Obstacles p = new Obstacles(34,10,1,20);
        Obstacles q = new Obstacles(36,11,1,20);
        Obstacles r = new Obstacles(38,12,1,20);
        Obstacles s = new Obstacles(40,13,1,20);
        Obstacles t = new Obstacles(42,14,1,80);
        Obstacles u = new Obstacles(0,14,1,36);
        Obstacles v = new Obstacles(0,15,1,32);
        Obstacles w = new Obstacles(0,16,1,28);
        Obstacles x = new Obstacles(0,17,1,24);
        Obstacles y = new Obstacles(0,18,1,20);
        Obstacles z = new Obstacles(0,19,1,16);
        Obstacles aa = new Obstacles(0,20,1,12);
        Obstacles bb = new Obstacles(104,15,1,20);
        Obstacles cc = new Obstacles(106,16,1,20);
        Obstacles dd = new Obstacles(108,17,1,20);
        Obstacles ee = new Obstacles(110,18,1,20);
        Obstacles ff = new Obstacles(112,19,1,20);
        Obstacles gg = new Obstacles(114,20,1,20);
        Obstacles hh = new Obstacles(116,21,1,20);
        Obstacles ii = new Obstacles(118,22,1,20);
        Obstacles jj = new Obstacles(120,23,1,20);
        Obstacles kk = new Obstacles(122,24,1,20);
        Obstacles ll = new Obstacles(124,25,1,20);
        Obstacles mm = new Obstacles(126,26,1,20);
        Obstacles nn = new Obstacles(128,27,1,20);
        Obstacles oo = new Obstacles(130,28,1,20);
        Obstacles pp = new Obstacles(132,29,1,20);
        Obstacles qq = new Obstacles(134,30,1,20);
        Obstacles rr = new Obstacles(136,31,1,20);
        Obstacles ss = new Obstacles(138,32,1,25);

        map1.addObstacle(a);
        map1.addObstacle(b);
        map1.addObstacle(c);
        map1.addObstacle(d);
        map1.addObstacle(e);
        map1.addObstacle(f);
        map1.addObstacle(g);
        map1.addObstacle(h);
        map1.addObstacle(i);
        map1.addObstacle(j);
        map1.addObstacle(k);
        map1.addObstacle(l);
        map1.addObstacle(m);
        map1.addObstacle(n);
        map1.addObstacle(o);
        map1.addObstacle(p);
        map1.addObstacle(q);
        map1.addObstacle(r);
        map1.addObstacle(s);
        map1.addObstacle(t);
        map1.addObstacle(u);
        map1.addObstacle(v);
        map1.addObstacle(w);
        map1.addObstacle(x);
        map1.addObstacle(y);
        map1.addObstacle(z);
        map1.addObstacle(aa);
        map1.addObstacle(bb);
        map1.addObstacle(cc);
        map1.addObstacle(dd);
        map1.addObstacle(ee);
        map1.addObstacle(ff);
        map1.addObstacle(gg);
        map1.addObstacle(hh);
        map1.addObstacle(ii);
        map1.addObstacle(jj);
        map1.addObstacle(kk);
        map1.addObstacle(ll);
        map1.addObstacle(mm);
        map1.addObstacle(nn);
        map1.addObstacle(oo);
        map1.addObstacle(pp);
        map1.addObstacle(qq);
        map1.addObstacle(rr);
        map1.addObstacle(ss);

        map1.addWater(water);
        map1.addSol(ground);
        map1.addSol(ground2);

        map1.addWormAvecLettre(noa);
        map1.toAscii();
    }
}