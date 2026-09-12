package robosTeste;
import robocode.*;
import java.awt.*;
import robocode.util.Utils;

public class Lily extends AdvancedRobot
{
	boolean movingForward = true;

	public void run() {
		// Set colors
		setBodyColor(new Color(233, 66, 255));
		setGunColor(new Color(242, 184, 255));
		setRadarColor(new Color(73, 255, 66));
		setBulletColor(new Color(252, 154, 28));
		setScanColor(new Color(247, 188, 84));
		
		setAdjustRadarForGunTurn(true); 
		setAdjustRadarForRobotTurn(true); 
		setAdjustGunForRobotTurn(true);
			
		// Robot main loop
		while(true) {
			//codigo de maups.github apenas para compreender estrategias
			if(getRadarTurnRemaining() == 0.0){
				setTurnRadarRight(Double.POSITIVE_INFINITY);
			}
			
			// tentando movimento alternado
			setAhead(180);
			setTurnRight(20);
			execute();
			
			setAhead(360);
			setTurnRight(40);
			execute();
			
			setAhead(240);
			setTurnRight(60);
			execute();
		}
	}

	public void onScannedRobot(ScannedRobotEvent e) {
		//codigo de maups.github apenas para compreender estrategias
		shoot(e);
		double angleToEnemy = getHeadingRadians() + e.getBearingRadians(); 

		double turnToEnemy = Utils.normalRelativeAngle(angleToEnemy - getRadarHeadingRadians());
		
		double extraTurn = Math.atan(36.0 / e.getDistance()) * (turnToEnemy >= 0 ? 1 : -1); 

		setTurnRadarRightRadians ( turnToEnemy + extraTurn ) ;
	}

	//codigo de maups.github apenas para compreender estrategias
	public void shoot(ScannedRobotEvent e){
		double absoluteBearing = e.getBearingRadians() + getHeadingRadians();
		
		//testando estrategia de tiro
		double potenciaTiro;
		if(e.getDistance() < 150){
			potenciaTiro = 3;
		} else if(e.getDistance() < 300){
			potenciaTiro = 2;
		} else {
			potenciaTiro = 1;
		}
		
		double futuroX = getX() + Math.sin(absoluteBearing) * e.getDistance(); 
		double futuroY = getY() + Math.cos(absoluteBearing) * e.getDistance(); 
		
		double velocidadeBala = Rules.getBulletSpeed(potenciaTiro);
		double tempo = e.getDistance() / velocidadeBala;

		futuroX += Math.sin(e.getHeadingRadians()) * e.getVelocity() * tempo; 
		futuroY += Math.cos(e.getHeadingRadians()) * e.getVelocity() * tempo; 
		
		double anguloFuturo = Math.atan2(futuroX - getX(), futuroY - getY());

		double gunTurn = Utils.normalRelativeAngle(anguloFuturo-getGunHeadingRadians());
		setTurnGunRightRadians(gunTurn);
		
		if (getGunHeat() == 0 && Math.abs(gunTurn) < Math.toRadians(5)) { 
		setFire(potenciaTiro); 
		}
	}
	
	//codigo do crazy para teste
	public void reverseDirection() {
		if (movingForward) {
			setBack(400);
			movingForward = false;
		} else {
			setAhead(400);
			movingForward = true;
		}
	}
	
	//codigo do crazy para teste
	public void onHitRobot(HitRobotEvent e) {
		if (e.isMyFault()) {
			reverseDirection();
		}
		
		if (e.getBearing() > -180 && e.getBearing() < 180) {
			setFire(3.0);
		}
	}
	
	//testando por curiosidade
	@Override
	public void onWin(WinEvent e){
		for (int i = 0; i < 5; i++) {
           turnRight(36);     
           turnLeft(36);
           turnGunRight(360);
			execute();
        }
	}
	
	public void onHitByBullet(HitByBulletEvent e) {
		reverseDirection();
		setTurnRight(180);
	}

	public void onHitWall(HitWallEvent e) {

		reverseDirection();
		setTurnRight(90);
	}	
}