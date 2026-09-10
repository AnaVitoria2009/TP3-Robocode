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
			
		
			
		// Robot main loop
		while(true) {
			//codigo de maups.github apenas para compreender estrategias
			if(getRadarTurnRemaining() == 0.0){
				setTurnRadarRight(Double.POSITIVE_INFINITY);
			}
			
			setAhead(180);
			setTurnRight(20);
			setTurnRadarRight(10);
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
		double gunTurn = absoluteBearing - getGunHeadingRadians();
		double future = e.getVelocity() * Math.sin(e.getHeadingRadians() - absoluteBearing) / Rules.getBulletSpeed(1);
		setTurnGunRightRadians(Utils.normalRelativeAngle(gunTurn + future));
		setFire(1.0);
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
