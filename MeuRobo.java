import robocode.*;
import java.awt.Color;


public class MeuRobo extends AdvancedRobot {

    // Direção do movimento evasivo: 1 = um sentido, -1 = sentido oposto
    private int moveDirection = 1;

    public void run() {
        // Cores só pra identificar 
        setBodyColor(Color.BLUE);
        setGunColor(Color.BLACK);
        setRadarColor(Color.RED);

        // Deixa radar, canhão e corpo girarem de forma independente
        setAdjustGunForRobotTurn(true);
        setAdjustRadarForGunTurn(true);

        while (true) {
            // Radar gira infinitamente até escanear alguém.
            // Isso é sobrescrito dentro de onScannedRobot enquanto o
            // inimigo estiver à vista, criando o efeito de "radar lock".
            setTurnRadarRight(360);
            execute();
        }
    }

    public void onScannedRobot(ScannedRobotEvent e) {
        // ---- 1) Trava o radar no inimigo ----
        // Ângulo absoluto até o inimigo
        double absBearing = getHeadingRadians() + e.getBearingRadians();

        // Reaponta o radar pra continuar exatamente em cima do inimigo
        double radarTurn = normalizeBearing(
                Math.toDegrees(absBearing) - getRadarHeading());
        setTurnRadarRight(radarTurn);

        // ---- 2) Mira preditiva (linear targeting) ----
        double bulletPower = Math.min(3.0, Math.max(0.5, 400 / e.getDistance()));
        double bulletSpeed = 20 - 3 * bulletPower;

        // Estima a posição futura do inimigo com base na velocidade dele
        double enemyX = getX() + e.getDistance() * Math.sin(absBearing);
        double enemyY = getY() + e.getDistance() * Math.cos(absBearing);
        double enemyHeading = e.getHeadingRadians();
        double enemyVelocity = e.getVelocity();

        // Tempo estimado até a bala chegar (aproximação iterativa simples)
        double predictedX = enemyX;
        double predictedY = enemyY;
        for (int i = 0; i < 5; i++) {
            double dist = Math.hypot(predictedX - getX(), predictedY - getY());
            double time = dist / bulletSpeed;
            predictedX = enemyX + Math.sin(enemyHeading) * enemyVelocity * time;
            predictedY = enemyY + Math.cos(enemyHeading) * enemyVelocity * time;
        }

        double gunAngle = Math.toDegrees(
                Math.atan2(predictedX - getX(), predictedY - getY()));
        double gunTurn = normalizeBearing(gunAngle - getGunHeading());
        setTurnGunRight(gunTurn);

        // Só atira quando o cano já está bem alinhado, pra não desperdiçar tiro
        if (Math.abs(gunTurn) < 10) {
            setFire(bulletPower);
        }

        // ---- 3) Movimento evasivo perpendicular ao inimigo ----
        double angleToEnemy = Math.toDegrees(absBearing);
        double perpendicular = angleToEnemy + 90 * moveDirection;
        setTurnRight(normalizeBearing(perpendicular - getHeading()));
        setAhead(150 * moveDirection);

        // Se estiver perto da borda da arena, inverte o sentido do movimento
        double margin = 60;
        if (getX() < margin || getX() > getBattleFieldWidth() - margin ||
            getY() < margin || getY() > getBattleFieldHeight() - margin) {
            moveDirection *= -1;
        }

        execute();
    }

    public void onHitWall(HitWallEvent e) {
        // Se bater na parede mesmo assim, inverte o sentido do movimento
        moveDirection *= -1;
    }

    public void onHitByBullet(HitByBulletEvent e) {
        // Ao tomar dano, muda de direção pra ficar mais imprevisível
        moveDirection *= -1;
    }

    // Normaliza um ângulo para o intervalo [-180, 180], útil pra girar
    // sempre pelo caminho mais curto
    private double normalizeBearing(double angle) {
        while (angle > 180) angle -= 360;
        while (angle < -180) angle += 360;
        return angle;
    }
}