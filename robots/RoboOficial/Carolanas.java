package lp2.g01;

import robocode.*;
import robocode.util.Utils;

public class Carolanas extends AdvancedRobot {

    int direcao = 1;

    String alvo = "";
    double alvoDist = Double.MAX_VALUE;

    long ultimaTroca = 0;

    public void run() {

        setAdjustGunForRobotTurn(true);
        setAdjustRadarForGunTurn(true);
        setAdjustRadarForRobotTurn(true);

        setTurnRadarRightRadians(Double.POSITIVE_INFINITY);

        while (true) {

            // Mudança periódica de direção
            if (getTime() - ultimaTroca > 40) {
                direcao *= -1;
                ultimaTroca = getTime();
            }

            setAhead(120 * direcao);

            execute();
        }
    }

    public void onScannedRobot(ScannedRobotEvent e) {

        // Radar independente
        double radar = Utils.normalRelativeAngle(
            getHeadingRadians()
            + e.getBearingRadians()
            - getRadarHeadingRadians()
        );

        setTurnRadarRightRadians(radar * 2);

        // Escolha do alvo mais próximo
        if (e.getDistance() < alvoDist || alvo.equals("")) {
            alvo = e.getName();
            alvoDist = e.getDistance();
        }

        // Ataca o alvo escolhido
        if (e.getName().equals(alvo)) {
            atacar(e);

            // Movimento lateral
            double movimento =
                Utils.normalRelativeAngle(
                    e.getBearingRadians() + Math.PI / 2
                );

            setTurnRightRadians(movimento);

            // Evita parede
            double margem = 80;

            double x = getX();
            double y = getY();

            if (x < margem || x > getBattleFieldWidth() - margem ||
                y < margem || y > getBattleFieldHeight() - margem) {

                direcao *= -1;
            }

            setAhead(150 * direcao);
        }
    }

    void atacar(ScannedRobotEvent e) {

        double absoluto =
            getHeadingRadians() + e.getBearingRadians();

        double potencia =
            Math.min(3, 400 / Math.max(e.getDistance(), 1));

        // Economiza energia em batalha com muitos robôs
        if (getOthers() > 2) {
            potencia = Math.min(potencia, 1.5);
        }

        double velocidade = 20 - 3 * potencia;

        double previsao =
            e.getVelocity()
            * Math.sin(e.getHeadingRadians() - absoluto)
            / velocidade;

        double giro =
            Utils.normalRelativeAngle(
                absoluto
                - getGunHeadingRadians()
                + previsao
            );

        setTurnGunRightRadians(giro);

        if (getGunHeat() == 0 &&
            Math.abs(giro) < 0.12) {

            setFire(potencia);
        }
    }

    public void onHitByBullet(HitByBulletEvent e) {

        direcao *= -1;
        ultimaTroca = getTime();

        setAhead(150 * direcao);
    }

    public void onHitRobot(HitRobotEvent e) {

        direcao *= -1;

        if (getGunHeat() == 0) {
            setFire(3);
        }

        setBack(80);
    }

    public void onHitWall(HitWallEvent e) {

        direcao *= -1;
        setBack(100);
    }
}