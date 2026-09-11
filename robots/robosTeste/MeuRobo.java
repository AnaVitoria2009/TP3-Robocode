package robosTeste;

import robocode.*;
import java.awt.Color;


public class MeuRobo extends AdvancedRobot {

    // Guarda a direção que o robô está andando.
    // 1 = vai para um lado
    // -1 = vai para o lado contrário
    private int moveDirection = 1;

    public void run() {

        // define as cores do robô
        setBodyColor(Color.BLUE); // corpo azul
        setGunColor(Color.BLACK); // canhão preto
        setRadarColor(Color.RED); // radar vermelho

        // permite que o canhão e o radar girem separados do corpo
        setAdjustGunForRobotTurn(true);
        setAdjustRadarForGunTurn(true);

        // O robô fica executando isso o tempo todo
        while (true) {

            // faz o radar girar para procurar inimigos
            setTurnRadarRight(360);

            execute();
        }
    }


    // esse metodo e chamado quando o radar encontra um inimigo
    public void onScannedRobot(ScannedRobotEvent e) {

        // descobre o ângulo em que o inimigo esta
        double absBearing = getHeadingRadians() + e.getBearingRadians();

        // calcula quanto o radar precisa girar para apontar para o inimigo
        double radarTurn = normalizeBearing(
                Math.toDegrees(absBearing) - getRadarHeading());

        // faz o radar apontar para o inimigo
        setTurnRadarRight(radarTurn);


        // define a força do tiro.
        // quanto mais perto o inimigo estiver, mais forte será o tiro
        // a força fica entre 0.5 e 3.0.
        double bulletPower = Math.min(
                3.0,
                Math.max(0.5, 400 / e.getDistance()));

        // calcula a velocidade da bala
        double bulletSpeed = 20 - 3 * bulletPower;


        // descobre a posição atual do inimigo
        double enemyX = getX()
                + e.getDistance() * Math.sin(absBearing);

        double enemyY = getY()
                + e.getDistance() * Math.cos(absBearing);

        // descobre a direção em que o inimigo está indo./
        double enemyHeading = e.getHeadingRadians();

        // descobre a velocidade do inimigo
        double enemyVelocity = e.getVelocity();


        // começa considerando a posição atual do inimigo
        double predictedX = enemyX;
        double predictedY = enemyY;

        // tenta descobrir onde o inimigo estará quando a bala chegar
        // faz esse cálculo 5 vezes para melhorar a previsão
        for (int i = 0; i < 5; i++) {

            // calcula a distância entre o robô e a posição prevista
            double dist = Math.hypot(
                    predictedX - getX(),
                    predictedY - getY());

            // calcula quanto tempo a bala levaria para chegar
            double time = dist / bulletSpeed;

            // calcula a posição futura do inimigo no eixo x
            predictedX = enemyX
                    + Math.sin(enemyHeading)
                    * enemyVelocity
                    * time;

            // calcula a posição futura do inimigo no eixo y
            predictedY = enemyY
                    + Math.cos(enemyHeading)
                    * enemyVelocity
                    * time;
        }


        // calcula o ângulo para o canhão mirar na posição futura
        double gunAngle = Math.toDegrees(
                Math.atan2(
                        predictedX - getX(),
                        predictedY - getY()));

        // descobre quanto o canhão precisa girar
        double gunTurn = normalizeBearing(
                gunAngle - getGunHeading());

        // gira o canhão para a direção calculada
        setTurnGunRight(gunTurn);


        // so atira se o canhão estiver quase alinhado
        if (Math.abs(gunTurn) < 10) {
            setFire(bulletPower);
        }


        // faz o robô se movimentar de lado em relação ao inimigo
        // isso dificulta que o inimigo acerte o robô
        double angleToEnemy = Math.toDegrees(absBearing);

        // soma 90 graus para deixar o movimento perpendicular ao inimigo
        double perpendicular = angleToEnemy + 90 * moveDirection;

        // gira o robô para a direção do movimento
        setTurnRight(
                normalizeBearing(perpendicular - getHeading()));

        // faz o robô andar
        setAhead(150 * moveDirection);


        // define uma distância mínima das paredes
        double margin = 60;

        // verifica se o robô está perto da borda da arena
        if (getX() < margin ||
            getX() > getBattleFieldWidth() - margin ||
            getY() < margin ||
            getY() > getBattleFieldHeight() - margin) {

            // inverte a direção do movimento
            moveDirection *= -1;
        }

        execute();
    }


    // quando o robô bate na parede
    public void onHitWall(HitWallEvent e) {

        // inverte a direção para sair da parede
        moveDirection *= -1;
    }


    // quando o robô é atingido por uma bala.
    public void onHitByBullet(HitByBulletEvent e) {

        // muda a direção para ficar mais difícil de acertar
        moveDirection *= -1;
    }


    // corrige o ângulo para ficar entre -180 e 180 graus
    private double normalizeBearing(double angle) {

        // se passar de 180, diminui 360
        while (angle > 180)
            angle -= 360;

        // se ficar menor que -180, soma 360
        while (angle < -180)
            angle += 360;

        // retorna o ângulo corrigido
        return angle;
    }
}