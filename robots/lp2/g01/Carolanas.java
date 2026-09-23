package lp2.g01;

import robocode.*;
import java.awt.*;
import robocode.util.Utils;

public class Carolanas extends AdvancedRobot {
   	private int estado = 0;
   	private boolean terminouVolta = false;
   	private int direcao = 1;
   	private double energiaAnterior = 100;

    private String alvoAtual = "";
    private double menorDistancia = Double.POSITIVE_INFINITY;

    private int estrategia = 0;
    private int desempenho = 0;

    private double getBorda() {
        return getSentryBorderSize() + 18;
    }

    public void run() {
        setColors(new Color(255, 61, 178), Color.WHITE, Color.PINK);

        setAdjustRadarForGunTurn(true);
        setAdjustRadarForRobotTurn(true);
        setAdjustGunForRobotTurn(true);

        while (true) {
            switch (estado) {
                case 0: // procura
                    if (getOthers() > 3)
                        estado = 5;
                    else if (getRadarTurnRemaining() == 0.0)
                        setTurnRadarRight(360);
                    break;

                case 1: // parede - etapa 1
                    localizarParede();
                    estado = 2;
                    break;

                case 2: // volta pelo campo - etapa 1
                    darVolta();
                    terminouVolta = true;
                    estado = 3;
                    break;

                case 3: // vai no centro - etapa 1
                    irCentro();
                    estado = 4;
                    break;

                case 4: // ataque
                case 5: // pro torneio
                    if (getRadarTurnRemaining() == 0.0)
                        setTurnRadarRight(360);
                    break;
            }
            execute();
        }
    }

    public void onScannedRobot(ScannedRobotEvent e) {
		// Etapa 1 - identificação do robo alisson
       	boolean eAlisson = e.getName().startsWith("lp2.alisson") || e.getName().contains("alisson");
       	if (estado == 0 && !eAlisson){
            estado = 5;
		}

        if (estado == 5 && !e.getName().contains("Border") && !e.isSentryRobot()) {
            double distancia = e.getDistance();
            if (alvoAtual.equals("") || e.getName().equals(alvoAtual) || distancia < menorDistancia - 50) {
                menorDistancia = distancia;
                alvoAtual = e.getName();
                energiaAnterior = e.getEnergy();
            }
			 
            if (e.getName().equals(alvoAtual)) {
                double radar = Utils.normalRelativeAngle(getHeadingRadians() + e.getBearingRadians() - getRadarHeadingRadians());
                setTurnRadarRightRadians(radar * 1.8);
                esquivar(e);
                atacar(e);
            }

        } else if (eAlisson) {
            setTurnRadarRightRadians(Utils.normalRelativeAngle(getHeadingRadians() + e.getBearingRadians() - getRadarHeadingRadians()) * 1.5);
            if (!terminouVolta && estado == 0)
                estado = 1;
            else if (estado == 4) {
                atacar(e);
                esquivar(e);
            }
        }
    }

    public void onRobotDeath(RobotDeathEvent e) {
        if (e.getName().equals(alvoAtual)) {
            alvoAtual = "";
            menorDistancia = Double.POSITIVE_INFINITY;
        }
    }

    public void onBulletHit(BulletHitEvent e) {
        if (++desempenho >= 3) {
            estrategia = 0;
            desempenho = 0;
        }
    }

    public void onBulletMissed(BulletMissedEvent e) {
        if (--desempenho <= -3) {
            estrategia = 1;
            desempenho = 0;
        }
    }

    private void esquivar(ScannedRobotEvent e) {
        double variacaoEnergia = energiaAnterior - e.getEnergy();
        if (variacaoEnergia > 0.1 && variacaoEnergia <= 3.0){
            direcao *= -1;
		}
        energiaAnterior = e.getEnergy();

        double movimento = estrategia == 1 ? (e.getDistance() < 150 ? 170 : 140) : (e.getDistance() < 150 ? 150 : 120);
        double margem = getBorda() + 30;
        double angulo = e.getBearingRadians() + Math.PI / 2;

        double preX = getX() + Math.sin(getHeadingRadians() + angulo) * movimento * direcao;
        double preY = getY() + Math.cos(getHeadingRadians() + angulo) * movimento * direcao;

        if (preX < margem || preX > getBattleFieldWidth() - margem || preY < margem || preY > getBattleFieldHeight() - margem) direcao *= -1;
        setTurnRightRadians(Utils.normalRelativeAngle(angulo - 0.25 * direcao));
        setAhead(movimento * direcao);
    }

    public void atacar(ScannedRobotEvent e) {
        double anguloAbsoluto = getHeadingRadians() + e.getBearingRadians();
        double distancia = e.getDistance();
        double velocidade = e.getVelocity();
        double forcaTiro;

        if (distancia < 120){
            forcaTiro = 3;
        } else if (distancia < 300) {
            forcaTiro = 2;
        } else {
            forcaTiro = 1;
		 }

        if (getEnergy() < 10){
            forcaTiro = 0.5;
		 }

        double previsao = 0;
        if (Math.abs(velocidade) > 0.1) {
            previsao = velocidade * Math.sin(e.getHeadingRadians() - anguloAbsoluto) / (20 - 3 * forcaTiro);
        }

        double virarArma = Utils.normalRelativeAngle(
            anguloAbsoluto - getGunHeadingRadians() + previsao
        );

        setTurnGunRightRadians(virarArma);
        if (getGunHeat() == 0 && Math.abs(virarArma) < (distancia < 150 ? 0.3 : 0.15) && getEnergy() > forcaTiro)
            setFire(forcaTiro);
    }

    public void localizarParede() {
        double esquerda = getX();
        double direita = getBattleFieldWidth() - esquerda;
        double baixo = getY();
        double cima = getBattleFieldHeight() - baixo;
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
        } else {
            turnRight(Utils.normalRelativeAngleDegrees(-getHeading()));
            ahead(cima - borda);
        }
    }

    public void darVolta() {
        double borda = getBorda();

        turnRight(90);
        if (Math.abs(getHeading()) < 45){
            ahead(getBattleFieldHeight() - borda - getY());
        } else if (Math.abs(getHeading() - 180) < 45){
            ahead(getY() - borda);
        } else if (Math.abs(getHeading() - 90) < 45){
            ahead(getBattleFieldWidth() - borda - getX());
        } else {
            ahead(getX() - borda);
		 }

        for (int i = 0; i < 4; i++) {
            turnRight(90);
            ahead(getHeading() % 180 == 0 ? getBattleFieldHeight() - borda * 2 : getBattleFieldWidth() - borda * 2);
        }
    }

    public void irCentro() {
        double distanciaX = getBattleFieldWidth() / 2 - getX();
        double distanciaY = getBattleFieldHeight() / 2 - getY();

        turnRight(Utils.normalRelativeAngleDegrees(Math.toDegrees(Math.atan2(distanciaX, distanciaY)) - getHeading()));
        ahead(Math.hypot(distanciaX, distanciaY));
    }

    public void onHitByBullet(HitByBulletEvent e) {
        direcao *= -1;
    }

    public void onHitRobot(HitRobotEvent e) {
        direcao *= -1;
    }

    public void onHitWall(HitWallEvent e) {
        direcao *= -1;
    }
}