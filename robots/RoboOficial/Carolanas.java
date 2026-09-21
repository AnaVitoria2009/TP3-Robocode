package RoboOficial;
import robocode.*;
import java.awt.*;

public class Carolanas extends AdvancedRobot{
	private boolean achouAlisson = false;
	public void run() {
		while(true) {
			setBodyColor(new Color(233, 66, 255));
			setGunColor(new Color(242, 184, 255));
			setRadarColor(new Color(73, 255, 66));
			setBulletColor(new Color(252, 154, 28));
			setScanColor(new Color(247, 188, 84));
		

			turnRadarRight(360);
		}
	}

	public void onScannedRobot(ScannedRobotEvent e) {
		achaAlisson(e);
		System.out.println("Robô encontrado: " + e.getName());
		//fire(1);
	}

	public void onHitByBullet(HitByBulletEvent e) {
		back(10);
	}
	
	public void onHitWall(HitWallEvent e) {
		back(20);
	}	
	
	/*	Codigos referentes a etapa 1: */

	//Localizar robo Alisson
	public void achaAlisson(ScannedRobotEvent e){
	if(e.getName().endsWith("lp2.alisson*")){
		if(!achouAlisson){
			achouAlisson = true;
			localizarParede();
			darVolta();
			irCentro();
		}
	}
		atacar(e);
	}
	
	public void localizarParede(){
		double esquerda = getX();
		double direita = getBattleFieldWidth() - getX();
		double baixo = getY();
       double cima = getBattleFieldHeight() - getY();
		double paredeProxima = Math.min(Math.min(esquerda, direita), Math.min(baixo, cima));
		int tamanhoBorda = getSentryBorderSize();
		
		if(paredeProxima == esquerda) {
			turnLeft(getHeading() - 270);
			ahead(esquerda - tamanhoBorda);
		}
		
		if(paredeProxima == direita) {
			turnRight(90 - getHeading());
			ahead(direita - tamanhoBorda);
		}
		
		if(paredeProxima == baixo) {
			turnRight(180 - getHeading());
			ahead(baixo - tamanhoBorda);
		}
		
		if(paredeProxima == cima) {
			turnRight(360 - getHeading());
			ahead(cima - tamanhoBorda);
		}
	}
	

	public void darVolta(){
		double largura = getBattleFieldWidth() - (getSentryBorderSize() * 2);
		double altura = getBattleFieldHeight() - (getSentryBorderSize() * 2);
		
		ahead(largura);
		turnRight(90);
		
		ahead(altura);
		turnRight(90);
		
		ahead(largura);
		turnRight(90);
		
		ahead(altura);
		turnRight(90);
	}
	
	public void irCentro(){
		double centroX = getBattleFieldWidth() / 2;
		double centroY = getBattleFieldHeight() / 2;
		
		double distanciaX = centroX - getX();
		double distanciaY = centroY - getY();
		
		double angulo = Math.toDegrees(Math.atan2(distanciaX, distanciaY));
		double virar = robocode.util.Utils.normalRelativeAngleDegrees(angulo - getHeading());
		
		turnRight(virar);
		ahead(Math.sqrt(distanciaX * distanciaX + distanciaY * distanciaY));
	}
	
	public void atacar(ScannedRobotEvent e){
		double angulo = getHeading() + e.getBearing();
		double virar = robocode.util.Utils.normalRelativeAngleDegrees(angulo - getGunHeading());
		
		turnGunRight(virar);
		fire(3);
	}
}