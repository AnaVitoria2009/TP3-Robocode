package robosTeste;
import robocode.*;
import java.awt.*;
//import java.awt.Color;

// API help : https://robocode.sourceforge.io/docs/robocode/robocode/Robot.html

/**
 * Lily - a robot by (your name here)
 */
public class Lily extends AdvancedRobot
{
	boolean movingForward = true;
	/**
	 * run: Lily's default behavior
	 */
	public void run() {
		// Set colors
		setBodyColor(new Color(233, 66, 255));
		setGunColor(new Color(242, 184, 255));
		setRadarColor(new Color(73, 255, 66));
		setBulletColor(new Color(252, 154, 28));
		setScanColor(new Color(247, 188, 84));
		
		setAdjustGunForRobotTurn(true);
		setAdjustRadarForGunTurn(true);


		// Robot main loop
		while(true) {
			setAhead(180);
			setTurnRight(20);
			setTurnRadarRight(10);
			execute();
		}
	}

	/**
	 * onScannedRobot: What to do when you see another robot
	 */
	public void onScannedRobot(ScannedRobotEvent e) {
		double bearing = e.getBearing();
		double distance = e.getDistance();
		setTurnRadarRight(bearing);
		setTurnGunRight(bearing);

		if (distance < 150) {
			setFire(3);
		}
		else if (distance < 300) {
			setFire(2);
		}
		else {
			setFire(1);
		}
		if (distance < 100) {
			reverseDirection();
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
		// Only reverse if we initiated the collision
		if (e.isMyFault()) {
			reverseDirection();
		}
		
		if (e.getBearing() > -180 && e.getBearing() < 180) {
			setFire(3);
			setBack(400);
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
	
	/**
	 * onHitByBullet: What to do when you're hit by a bullet
	 */
	public void onHitByBullet(HitByBulletEvent e) {
		reverseDirection();
		setTurnRight(45);
	}
	
	/**
	 * onHitWall: What to do when you hit a wall
	 */
	public void onHitWall(HitWallEvent e) {
		// Replace the next line with any behavior you would like
		reverseDirection();
		setTurnRight(90);
	}	
}
