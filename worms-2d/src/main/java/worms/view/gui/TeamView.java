package worms.view.gui;

import worms.model.Position;
import worms.model.Settings;
import worms.model.Team;
import worms.model.Weapon;
import worms.model.Worm;
import java.util.ArrayList;
import java.util.List;

public class TeamView {
    /**
     * représente l'équipe coté gui
     */
    private WormView[] team;
    private Team teamModel;
    private ArrayList<WeaponView> inventaireview = new ArrayList<WeaponView>();

    public TeamView(String name, Position pos) {
        int numberWorms = Settings.getWormsPerTeam();
        team = new WormView[numberWorms];
        teamModel = new Team(name);

        teamModel.addWeapon(new Weapon("Rifle", 10, false, 9999, 0, 28.0f, 0.0f));

        teamModel.addWeapon(new Weapon("Grenade", 20, false, 9999, 20, 12.0f, 0.5f));

        teamModel.addWeapon(new Weapon("Dynamite", 50, true, 9999, 70, 10.5f, 0.55f));

        teamModel.addWeapon(new Weapon("Bazooka", 30, false, 9999, 30, 11.0f, 0.45f));

        for (int i = 0; i < numberWorms; i++) {
            Worm model = new Worm(name + i, new Position(pos.getPositionX() + (i * 15), pos.getPositionY()), 24, 24);

            model.setAmmo("Grenade", 5);
            model.setAmmo("Bazooka", 3);
            model.setAmmo("Dynamite", 1);
            model.setAmmo("Rifle", 8);

            WormView tmp = new WormView(model, this);
            team[i] = tmp;
            teamModel.addWorm(tmp.getmodel());
        }
    }

    public TeamView(Team model) {
        this.teamModel = model;
        int nbworm = teamModel.getMembres().size();
        team = new WormView[nbworm];
        for (int i = 0; i < nbworm; i++) {
            Worm worm = teamModel.get(i);
            team[i] = new WormView(worm, this);
        }

    }

    /**
     * active l'ia pour tous ses membres
     */
    public void setAsIa() {
        for (WormView worm : team) {
            worm.getmodel().setIa(true);
        }
        for (Worm worm : teamModel.getMembres()) {
            worm.setIa(true);
        }
    }

    public void syncWithModel() {
        List<Worm> alive = teamModel.getMembres();
        ArrayList<WormView> newViews = new ArrayList<>();

        for (Worm w : alive) {
            WormView found = null;

            // on réutilise le WormView existant
            if (team != null) {
                for (WormView vw : team) {
                    if (vw != null && vw.getmodel() == w) {
                        found = vw;
                        break;
                    }
                }
            }

            newViews.add(found != null ? found : new WormView(w, this));
        }

        team = newViews.toArray(new WormView[0]);
    }

    /**
     * 
     * @return team
     */
    public WormView[] getTeam() {
        return team;
    }

    /**
     * 
     * @return teamModel
     */
    public Team getTeamModel() {
        return teamModel;
    }

}
