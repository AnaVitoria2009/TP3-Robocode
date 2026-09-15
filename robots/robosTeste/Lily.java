package robosTeste;

import robocode.*;
import java.awt.*;
import robocode.util.Utils;
import java.awt.geom.Point2D;
import java.util.ArrayList;

public class Lily extends AdvancedRobot
{
	boolean movingForward = true;
	private WaveSurfer body = new WaveSurfer();
	private Point2D targetLocation;
	private static int GF_SIZE = 25;
	private static int GF_CENTER = (GF_SIZE - 1) / 2;
	private ArrayList<EnemyWave> enemyWaves = new ArrayList<EnemyWave>();
	public static double[] dangerFactors = new double[GF_SIZE];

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
			
			body.updateWaves();
			body.surf();
			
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
		body.onScannedRobot(e);
		double angleToEnemy = getHeadingRadians() + e.getBearingRadians(); 

		double turnToEnemy = Utils.normalRelativeAngle(angleToEnemy - getRadarHeadingRadians());
		
		double extraTurn = Math.atan(36.0 / e.getDistance()) * (turnToEnemy >= 0 ? 1 : -1); 

		setTurnRadarRightRadians(turnToEnemy + extraTurn);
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
	
	public Point2D getMyLocation(){
		return new Point2D.Double(getX(), getY());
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
		setFire(3.0);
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
		double speed = Rules.getBulletSpeed(e.getBullet().getPower());
		Point2D location = new Point2D.Double(
			e.getBullet().getX(), e.getBullet().getY()
		);
	
		EnemyWave hitWave = null;
		for (EnemyWave ew : enemyWaves) {
			boolean isClose = Math.abs(ew.distanceFromMe()) < 50;
			boolean hasSameSpeed = Math.abs(ew.bulletSpeed - speed) < 0.001; 
			if (isClose && hasSameSpeed) {
				hitWave = ew;
				break;
			}
		}
		
		if (hitWave != null) {
			body.updateFactors(hitWave, location);
			enemyWaves.remove(hitWave); 
		}
	}

	public void onHitWall(HitWallEvent e) {
		reverseDirection();
		setTurnRight(90);
	}	
	
	//codigo de maups.github apenas para compreender estrategias
	private class WaveSurfer{
		private ScannedRobotEvent lastScan = null;
		
		public void onScannedRobot(ScannedRobotEvent e){
			if(lastScan != null){
				double bulletPower = lastScan.getEnergy() - e.getEnergy();
				if(0.1 <= bulletPower && bulletPower <= 3.0) {
					System.out.println("Tiro detectado");
					
					targetLocation = getEnemyLocation(e);
					
					enemyWaves.add(new EnemyWave(e, bulletPower));
				}
			}
			lastScan = e;
		}
		
		public void updateWaves(){
			for(int i=0; i<enemyWaves.size(); i++) {
				if (enemyWaves.get(i).test()){
					enemyWaves.remove(i);
					i--;
				}
			}
		}
		
		public void updateFactors(EnemyWave wave, Point2D location){
			int index = wave.getFactorIndex(location);
			for(int i=0; i<GF_SIZE; i++){
				dangerFactors[i] += 1.0 / (Math.pow(index - i, 2) + 1);
			}
		}
		
		public void surf() {
			EnemyWave closestWave = getClosestWave();
			if (closestWave != null) {
				goTo(closestWave.getSafestSpot());
			}
		}
	
		public EnemyWave getClosestWave() {
			double minDistance = Double.POSITIVE_INFINITY;
			EnemyWave closestWave = null;
			
			for (EnemyWave wave : enemyWaves) {
				double distance = wave.distanceFromMe();
				
				if (distance < minDistance && distance > wave.bulletSpeed) {
					closestWave = wave;
					minDistance = distance;
				}
			}
			return closestWave;
		}
		
		public void goTo(Point2D spot) {
			double x = spot.getX() - getX();
			double y = spot.getY() - getY();
			double turn = Math.atan2(x, y);
			
			setTurnRightRadians(Utils.normalRelativeAngle(turn - getHeadingRadians()));
			setAhead(Math.hypot(x, y));
		}
	}
	
	private class EnemyWave{
		private Point2D gunLocation;
		private double bulletSpeed;
		private double bearing;
		private double lateralDirection;
		private double t0;
		
		public EnemyWave(ScannedRobotEvent e, double power){
			this.bulletSpeed = Rules.getBulletSpeed(power);
			this.lateralDirection = getDirection(e);
			this.bearing = getAbsoluteBearing(e) + Math.PI;
			this.gunLocation = targetLocation;
			this.t0 = getTime() - 1;
		}
		
		public double distanceFromMe(){
			double radius = (getTime() - t0) * bulletSpeed;
			return gunLocation.distance(getMyLocation()) - radius;
		}
		
		public boolean test(){
			return distanceFromMe() < -50;
		}
		
		public int getFactorIndex(Point2D location){
			double offset = Utils.normalRelativeAngle(getAbsoluteBearing(gunLocation, location) - bearing);
			double factor = offset / maxEscapeAngle(bulletSpeed) * lateralDirection;
			int index = (int) Math.round(factor * GF_CENTER + GF_CENTER);
			return Math.max(0, Math.min(index, GF_SIZE - 1));
		}
		
		public Point2D getSafestSpot() {
			int safestIndex = GF_CENTER;
			
			for (int i = 0; i < GF_SIZE; i++) {
				if (dangerFactors[i] < dangerFactors[safestIndex]) {
					safestIndex = i;
				}
			}
			
			double offset = (double) (safestIndex - GF_CENTER) / GF_CENTER;
			double angle = lateralDirection * offset * maxEscapeAngle(bulletSpeed);
			double distance = gunLocation.distance(getMyLocation());
			return project(gunLocation, angle + bearing, distance);
		}
	}
	
	public Point2D getEnemyLocation(ScannedRobotEvent e){
		double absoluteBearing = getAbsoluteBearing(e);
		double enemyX = getX() + Math.sin(absoluteBearing) * e.getDistance();
		double enemyY = getY() + Math.cos(absoluteBearing) * e.getDistance();
		return new Point2D.Double(enemyX, enemyY);
	}
	
	public double getDirection(ScannedRobotEvent e){
		double lateralVelocity = e.getVelocity() * Math.sin(e.getHeadingRadians() - getHeadingRadians() - e.getBearingRadians());
		if(lateralVelocity >= 0){
			return 1;
		}
		
		return -1;
	}
	
	public double getAbsoluteBearing(ScannedRobotEvent e){
		return getHeadingRadians() + e.getBearingRadians();
	}
	
	public double getAbsoluteBearing(Point2D source, Point2D target){
		return Math.atan2(target.getX() - source.getX(), target.getY() - source.getY());
	}
	
	public double maxEscapeAngle(double bulletSpeed){
		return Math.asin(8.0 / bulletSpeed);
	}
	
	public Point2D project(Point2D source, double angle, double distance){
		return new Point2D.Double(
			source.getX() + Math.sin(angle) * distance,
			source.getY() + Math.cos(angle) * distance
		);
	}
}