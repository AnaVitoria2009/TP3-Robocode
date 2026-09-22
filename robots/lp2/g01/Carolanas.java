package lp2.g01;

import robocode.*;
import java.awt.*;
import robocode.util.Utils;

public class Carolanas extends AdvancedRobot {

    // Direção atual de movimento lateral (1 = um lado, -1 = o lado oposto).
    // Usada tanto na esquiva quanto no movimento padrão.
    private int direcao = 1;

    // Controle da sequência obrigatória do alisson (etapa 1): só roda UMA vez,
    // e não trava o combate geral contra o resto do tempo/outros robôs.
    private boolean sequenciaAlissonFeita = false;
    private boolean fazendoSequencia = false;

    // Priorização de alvo mais próximo dentro do mesmo giro de radar.
    private long ultimoTick = -1;
    private double menorDistanciaNoTick = Double.MAX_VALUE;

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

        setAdjustRadarForGunTurn(true);
        setAdjustRadarForRobotTurn(true);
        setAdjustGunForRobotTurn(true);

        setTurnRadarRight(Double.POSITIVE_INFINITY);

        // Combate e movimento sempre ativos, com ou sem o alisson na arena.
        while (true) {
            if (getRadarTurnRemaining() == 0.0) {
                setTurnRadarRight(360);
            }
            movimentoPadrao();
            execute();
        }
    }

    // Movimento usado quando não há nenhum robô mirado no momento
    private void movimentoPadrao() {
        if (getVelocity() == 0 && getDistanceRemaining() == 0 && !fazendoSequencia) {

            double centroX = getBattleFieldWidth() / 2 - getX();
            double centroY = getBattleFieldHeight() / 2 - getY();
            double distCentro = Math.hypot(centroX, centroY);

            //se estiver longe do centro da arena, anda em direção a ele
            if (distCentro > 100) {
                double anguloCentro = Math.toDegrees(Math.atan2(centroX, centroY));
                setTurnRight(Utils.normalRelativeAngleDegrees(anguloCentro - getHeading()));
                setAhead(Math.min(distCentro, 150));

                //se já estiver perto do centro, circula devagar em vez de parar,
                //invertendo a direção quando se aproxima demais da borda
            } else {
                double margem = getSentryBorderSize() + 30;
                double movimento = 100 * direcao;

                double preX = getX() + Math.sin(getHeadingRadians()) * movimento;
                double preY = getY() + Math.cos(getHeadingRadians()) * movimento;

                // Inverte a direção antes de bater na parede, prevendo a
                // posição futura em vez de reagir só depois de bater.
                if (preX < margem || preX > getBattleFieldWidth() - margem ||
                    preY < margem || preY > getBattleFieldHeight() - margem) {
                    direcao *= -1;
                    setTurnRight(45);
                }
                setAhead(100 * direcao);
            }
        }
    }

    @Override
    public void onScannedRobot(ScannedRobotEvent e) {

        // Priorização de alvo mais próximo no mesmo giro de radar.
        if (getTime() != ultimoTick) {
            ultimoTick = getTime();
            menorDistanciaNoTick = Double.MAX_VALUE;
        }
        if (e.getDistance() > menorDistanciaNoTick) {
            return;
        }
        menorDistanciaNoTick = e.getDistance();

        // Radar lock: mantém o radar sempre apontado pro inimigo visto
        // Recalcula o ângulo absoluto até o inimigo e gira o radar até lá,
        // multiplicando por 1.9 pra "ultrapassar" um pouco e reengatar
        // rápido caso o inimigo esteja se movendo.
        double anguloRadar = Utils.normalRelativeAngle(
                getHeadingRadians() + e.getBearingRadians() - getRadarHeadingRadians()
        );
        setTurnRadarRightRadians(anguloRadar * 1.9);

        boolean eAlisson = e.getName().startsWith("lp2.alisson") || e.getName().contains("alisson");

        // Etapa 1
        if (eAlisson && !sequenciaAlissonFeita) {
            fazendoSequencia = true;
            localizarParede();
            darVolta();
            irCentro();
            sequenciaAlissonFeita = true;
            fazendoSequencia = false;
            return; 
        }

        // Combate geral é sempre ativo contra qualquer robô, alisson incluso,
        // independente de quantos outros robôs existem na arena.
        esquivar(e);
        atacar(e);
    }

    private void esquivar(ScannedRobotEvent e) {
        setTurnRightRadians(e.getBearingRadians() + Math.PI / 2 * direcao);

        double margem = getSentryBorderSize() + 30;
        double movimento = 130 * direcao;

        double preX = getX() + Math.sin(getHeadingRadians()) * movimento;
        double preY = getY() + Math.cos(getHeadingRadians()) * movimento;

        if (preX < margem || preX > getBattleFieldWidth() - margem ||
            preY < margem || preY > getBattleFieldHeight() - margem) {
            direcao *= -1;
        }

        setAhead(130 * direcao);

        if (Math.random() > 0.9) {
            direcao *= -1;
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
            ahead(getHeading() % 180 == 0 ? altura : largura);
            turnRight(90);
            ahead(getHeading() % 180 == 0 ? altura : largura);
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
        double absoluteBearing = getHeadingRadians() + e.getBearingRadians();

        double forcaTiro = Math.min(400 / Math.max(e.getDistance(), 1), 3);
        double velocidadeBala = 20 - (3 * forcaTiro);

        double anguloPrevisao = (e.getVelocity() * Math.sin(e.getHeadingRadians() - absoluteBearing)) / velocidadeBala;
        double virarArma = Utils.normalRelativeAngle(absoluteBearing - getGunHeadingRadians() + anguloPrevisao);
        setTurnGunRightRadians(virarArma);

        if (getGunHeat() == 0 && Math.abs(virarArma) < 0.1) {
            setFire(forcaTiro);
        }
    }

    @Override
    public void onHitByBullet(HitByBulletEvent e) {
        direcao *= -1;
        setAhead(100 * direcao);
        setTurnRight(45);
    }

    @Override
    public void onHitRobot(HitRobotEvent e) {
        setFire(3);
        setBack(80);
    }

    @Override
    public void onWin(WinEvent e) {
        setTurnRight(360);
        setTurnGunRight(360);
    }
}