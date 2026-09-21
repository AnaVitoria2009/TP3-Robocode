package RoboOficial;

import robocode.*;
import java.awt.*;
import robocode.util.Utils;

public class Carolanas extends AdvancedRobot {
    private boolean achouAlisson = false;
	
    private double getBorda() {
        return getSentryBorderSize() + 18;
    }

    public void run() {
        setBodyColor(new Color(233, 66, 255));
        setGunColor(new Color(242, 184, 255));
        setRadarColor(new Color(73, 255, 66));
        setBulletColor(new Color(252, 154, 28));
        setScanColor(new Color(247, 188, 84));

        while (true) {
            turnRadarRight(360);
        }
    }

    public void onScannedRobot(ScannedRobotEvent e) {
        achaAlisson(e);
    }

    public void onHitByBullet(HitByBulletEvent e) {
        back(10);
    }

    public void onHitWall(HitWallEvent e) {
        back(20);
    }

	/*	Codigos referentes a etapa 1: */
    public void achaAlisson(ScannedRobotEvent e) {
        if (e.getName().startsWith("lp2.alisson")) {
            if (!achouAlisson) {
                achouAlisson = true;
                localizarParede();
                darVolta();
                irCentro();
            }
            atacar(e);
        }
    }

    public void localizarParede() {
        double esquerda = getX();
        double direita = getBattleFieldWidth() - getX();
        double baixo = getY();
        double cima = getBattleFieldHeight() - getY();
        double paredeProxima = Math.min(Math.min(esquerda, direita), Math.min(baixo, cima));
        double borda = getBorda();

        if (paredeProxima == esquerda) {
            turnRight(Utils.normalRelativeAngleDegrees(270 - getHeading()));
            ahead(esquerda - borda);
        } else if (paredeProxima == direita) {
            turnRight(Utils.normalRelativeAngleDegrees(90 - getHeading()));
            ahead(direita - borda);
        } else if (paredeProxima == baixo) {
            turnRight(Utils.normalRelativeAngleDegrees(180 - getHeading()));
            ahead(baixo - borda);
        } else if (paredeProxima == cima) {
            turnRight(Utils.normalRelativeAngleDegrees(0 - getHeading()));
            ahead(cima - borda);
        }
    }

    public void darVolta() {
        double borda = getBorda();
        double largura = getBattleFieldWidth() - (borda * 2);
        double altura = getBattleFieldHeight() - (borda * 2);
        
        turnRight(90);
        double distAteCanto;

        if (Math.abs(getHeading() - 0) < 45) {
            distAteCanto = (getBattleFieldHeight() - borda) - getY();
        } else if (Math.abs(getHeading() - 180) < 45) {
            distAteCanto = getY() - borda;
        } else if (Math.abs(getHeading() - 90) < 45) {
            distAteCanto = (getBattleFieldWidth() - borda) - getX();
        } else {
            distAteCanto = getX() - borda;
        }

        ahead(distAteCanto);

        for (int i = 0; i < 2; i++) {
            turnRight(90);
            if (getHeading() % 180 == 0) {
                ahead(altura);
            } else {
                ahead(largura);
            }
            
            turnRight(90);
            if (getHeading() % 180 == 0) {
                ahead(altura);
            } else {
                ahead(largura);
            }
        }
        
        ahead(distAteCanto);
    }

    public void irCentro() {
        double centroX = getBattleFieldWidth() / 2;
        double centroY = getBattleFieldHeight() / 2;

        double distanciaX = centroX - getX();
        double distanciaY = centroY - getY();

        double angulo = Math.toDegrees(Math.atan2(distanciaX, distanciaY));
        turnRight(Utils.normalRelativeAngleDegrees(angulo - getHeading()));
        ahead(Math.hypot(distanciaX, distanciaY));
    }

    public void atacar(ScannedRobotEvent e) {
        double angulo = getHeading() + e.getBearing();
        double virar = Utils.normalRelativeAngleDegrees(angulo - getGunHeading());

        turnGunRight(virar);
        
        if (getGunHeat() == 0) {
            fire(3);
        }
    }
}