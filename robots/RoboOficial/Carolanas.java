package RoboOficial;

import robocode.*;
import java.awt.*;
import robocode.util.Utils;

public class Carolanas extends AdvancedRobot {

    private static final int PROCURANDO = 0;
    private static final int PAREDE = 1;
    private static final int VOLTA = 2;
    private static final int CENTRO = 3;
    private static final int ATAQUE = 4;
    private static final int TORNEIO = 5;

    private int estado = PROCURANDO;

    private boolean achouAlisson = false;
    private boolean terminouVolta = false;

    private int direcao = 1;
    private long ultimoTurno = 0;

    // distância da área protegida
    private double distanciaBorda;

    private double getBorda() {
        return getSentryBorderSize() + 18;
    }

    @Override
    public void run() {

        setBodyColor(new Color(233, 66, 255));
        setGunColor(new Color(242, 184, 255));
        setRadarColor(new Color(73, 255, 66));
        setBulletColor(new Color(252, 154, 28));
        setScanColor(new Color(247, 188, 84));

        // corpo, canhão e radar independentes
        setAdjustRadarForGunTurn(true);
        setAdjustRadarForRobotTurn(true);
        setAdjustGunForRobotTurn(true);

        // distância segura da Border Guard
        distanciaBorda = getSentryBorderSize() + 20;

        // radar girando continuamente
        setTurnRadarRight(Double.POSITIVE_INFINITY);

        estado = PROCURANDO;

        while (true) {

            switch (estado) {

                case PROCURANDO:
                    procurarAlisson();
                    break;

                case PAREDE:
                    localizarParede();
                    estado = VOLTA;
                    break;

                case VOLTA:
                    darVolta();
                    terminouVolta = true;
                    estado = CENTRO;
                    break;

                case CENTRO:
                    irCentro();
                    estado = ATAQUE;
                    break;

                case ATAQUE:
                    break;

                case TORNEIO:
                    estrategiaTorneio();
                    break;
            }

            execute();
        }
    }

    private void procurarAlisson() {

        setTurnRadarRight(360);
    }

    @Override
    public void onScannedRobot(ScannedRobotEvent e) {

        double radarTurn =
                getHeadingRadians()
                + e.getBearingRadians()
                - getRadarHeadingRadians();

        setTurnRadarRightRadians(
                Utils.normalRelativeAngle(radarTurn)
        );

        if (e.getName().startsWith("lp2.alisson")) {

            achaAlisson(e);
        }

        if (estado == TORNEIO) {

            atacarTorneio(e);
        }
    }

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

        double paredeProxima =
                Math.min(
                    Math.min(esquerda, direita),
                    Math.min(baixo, cima)
                );

        double borda = getBorda();

        if (paredeProxima == esquerda) {

            turnRight(
                Utils.normalRelativeAngleDegrees(
                    270 - getHeading()
                )
            );

            ahead(esquerda - borda);

        } else if (paredeProxima == direita) {

            turnRight(
                Utils.normalRelativeAngleDegrees(
                    90 - getHeading()
                )
            );

            ahead(direita - borda);

        } else if (paredeProxima == baixo) {

            turnRight(
                Utils.normalRelativeAngleDegrees(
                    180 - getHeading()
                )
            );

            ahead(baixo - borda);

        } else if (paredeProxima == cima) {

            turnRight(
                Utils.normalRelativeAngleDegrees(
                    0 - getHeading()
                )
            );

            ahead(cima - borda);
        }
    }

    public void darVolta() {

        double borda = getBorda();

        double largura =
                getBattleFieldWidth() - (borda * 2);

        double altura =
                getBattleFieldHeight() - (borda * 2);

        turnRight(90);

        double distAteCanto;

        if (Math.abs(getHeading() - 0) < 45) {

            distAteCanto =
                    (getBattleFieldHeight() - borda)
                    - getY();

        } else if (Math.abs(getHeading() - 180) < 45) {

            distAteCanto =
                    getY() - borda;

        } else if (Math.abs(getHeading() - 90) < 45) {

            distAteCanto =
                    (getBattleFieldWidth() - borda)
                    - getX();

        } else {

            distAteCanto =
                    getX() - borda;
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

        double centroX =
                getBattleFieldWidth() / 2;

        double centroY =
                getBattleFieldHeight() / 2;

        double distanciaX =
                centroX - getX();

        double distanciaY =
                centroY - getY();

        double angulo =
                Math.toDegrees(
                    Math.atan2(
                        distanciaX,
                        distanciaY
                    )
                );

        turnRight(
            Utils.normalRelativeAngleDegrees(
                angulo - getHeading()
            )
        );

        ahead(
            Math.hypot(
                distanciaX,
                distanciaY
            )
        );
    }

    public void atacar(ScannedRobotEvent e) {

        double angulo =
                getHeading() + e.getBearing();

        double virar =
                Utils.normalRelativeAngleDegrees(
                    angulo - getGunHeading()
                );

        turnGunRight(virar);

        if (getGunHeat() == 0) {

            fire(3);
        }
    }

    private void estrategiaTorneio() {

        setAhead(120 * direcao);

        if (getTime() - ultimoTurno > 30) {

            direcao *= -1;

            setTurnRight(40);

            ultimoTurno = getTime();
        }

        // radar independente
        setTurnRadarRight(360);
    }

    private void atacarTorneio(ScannedRobotEvent e) {

        double distancia = e.getDistance();

        /*
         * calcula a direção do inimigo.
         */

        double angulo =
                getHeadingRadians()
                + e.getBearingRadians();

        double inimigoX =
                getX()
                + Math.sin(angulo) * distancia;

        double inimigoY =
                getY()
                + Math.cos(angulo) * distancia;

        /*
         * mira diretamente no inimigo
         */

        double mira =
                Math.toDegrees(
                    Math.atan2(
                        inimigoX - getX(),
                        inimigoY - getY()
                    )
                );

        double virar =
                Utils.normalRelativeAngleDegrees(
                    mira - getGunHeading()
                );

        setTurnGunRight(virar);

        /*
         * estratégia de tiro baseada na distância
         */

        if (getGunHeat() == 0) {

            if (distancia < 150) {

                setFire(3);

            } else if (distancia < 400) {

                setFire(2);

            } else {

                setFire(1);
            }
        }
    }

    @Override
    public void onHitWall(HitWallEvent e) {

        direcao *= -1;

        setBack(50);
        setTurnRight(90);
    }

    @Override
    public void onHitByBullet(HitByBulletEvent e) {

        /*
         * Troca a direção para tentar evitar
         * que o próximo tiro acerte.
         */

        direcao *= -1;

        setAhead(100 * direcao);
        setTurnRight(45);
    }

    //bateu em outro robo

    @Override
    public void onHitRobot(HitRobotEvent e) {

        setFire(3);
        setBack(80);
    }

   //quando vencer

    @Override
    public void onWin(WinEvent e) {

        setTurnRight(360);
        setTurnGunRight(360);
    }
}