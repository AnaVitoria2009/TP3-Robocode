package lp2.g01;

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
	private double energiaAnterior = 100;
	
	//Para o torneio
	private String alvoAtual = null;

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

        if (getOthers() > 3) {
            estado = TORNEIO;
        } else {
            estado = PROCURANDO;
        }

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
                    estado = PROCURANDO;
                    break;

                case ATAQUE:
                    break;

                case TORNEIO:
                   if (getRadarTurnRemaining() == 0.0) {
                       setTurnRadarRight(360);
					}
					if (getVelocity() == 0) {
                        setAhead(100 * direcao);
                  }
                  break;
            }

            execute();
        }
    }

    private void procurarAlisson() {
		//so manda girar se o radar estiver parado
		if (getRadarTurnRemaining() == 0.0) {
			setTurnRadarRight(360);
    	}
	}

	@Override
    public void onScannedRobot(ScannedRobotEvent e) {
        boolean eAlisson = e.getName().startsWith("lp2.alisson") || e.getName().contains("alisson");

        if (estado == TORNEIO) {
            
            if (alvoAtual == null) {
                alvoAtual = e.getName();
            }

            
            if (e.getName().equals(alvoAtual)) {
                
                double anguloRadar = Utils.normalRelativeAngle(getHeadingRadians() + e.getBearingRadians() - getRadarHeadingRadians());
                setTurnRadarRightRadians(anguloRadar * 1.9);

                esquivar(e);
                atacar(e);
            }
        } else if (eAlisson) {
            
            double anguloRadar = Utils.normalRelativeAngle(getHeadingRadians() + e.getBearingRadians() - getRadarHeadingRadians());
            setTurnRadarRightRadians(anguloRadar * 1.9);

            if (!terminouVolta && estado == PROCURANDO) {
                estado = PAREDE;
            } else if (terminouVolta) {
                estado = ATAQUE;
                atacar(e);
            }
        }
    }

    public void achaAlisson(ScannedRobotEvent e) {

       if (!terminouVolta && estado == PROCURANDO) {
	   		estado = PAREDE;
		} else if (terminouVolta) {
			estado = ATAQUE;
			atacar(e);
		}
           
    }
	
	//Quando o inimigo morre, limpa a mira
	@Override
    public void onRobotDeath(RobotDeathEvent e) {
        if (e.getName().equals(alvoAtual)) {
            alvoAtual = null;
        }
    }
	
	private void esquivar(ScannedRobotEvent e) {
        setTurnRightRadians(e.getBearingRadians() + Math.PI / 2);

        // Energy Drop Dodge
        double variacaoEnergia = energiaAnterior - e.getEnergy();
        if (variacaoEnergia > 0 && variacaoEnergia <= 3) {
            direcao *= -1;
        }
        energiaAnterior = e.getEnergy();

        // Wall Avoidance
        double margem = getBorda() + 15;
        double movimento = 130 * direcao;

        double preX = getX() + Math.sin(getHeadingRadians()) * movimento;
        double preY = getY() + Math.cos(getHeadingRadians()) * movimento;

        if (preX < margem || preX > getBattleFieldWidth() - margem ||
            preY < margem || preY > getBattleFieldHeight() - margem) {
            direcao *= -1;
        }

        setAhead(130 * direcao);
    }

	public void localizarParede() {
        double esquerda = getX(), direita = getBattleFieldWidth() - getX();
        double baixo = getY(), cima = getBattleFieldHeight() - getY();
        double paredeProxima = Math.min(Math.min(esquerda, direita), Math.min(baixo, cima));
        double borda = getBorda();

        if (paredeProxima == esquerda) { turnRight(Utils.normalRelativeAngleDegrees(270 - getHeading())); ahead(esquerda - borda); }
        else if (paredeProxima == direita) { turnRight(Utils.normalRelativeAngleDegrees(90 - getHeading())); ahead(direita - borda); }
        else if (paredeProxima == baixo) { turnRight(Utils.normalRelativeAngleDegrees(180 - getHeading())); ahead(baixo - borda); }
        else if (paredeProxima == cima) { turnRight(Utils.normalRelativeAngleDegrees(0 - getHeading())); ahead(cima - borda); }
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
		
		//estratégia:Linear Targeting (Mira Preditiva)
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
    }

    //bateu em outro robo
    @Override
    public void onHitRobot(HitRobotEvent e) {
        direcao *= -1;
    }
	
	//Caso seja empurado pra parede
	@Override
    public void onHitWall(HitWallEvent e) {
        // Failsafe caso seja empurrada para a parede
        direcao *= -1;
    }

   //quando vencer

    @Override
    public void onWin(WinEvent e) {

        setTurnRight(360);
        setTurnGunRight(360);
    }
}