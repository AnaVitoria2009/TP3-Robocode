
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
    private static final int TORNEIO = 5; // combate geral (pós-alisson ou torneio puro)
 
    private int estado = PROCURANDO;
    private boolean terminouVolta = false;
    private int direcao = 1;
 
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
 
        // Se já tem mais de 3 inimigos na arena, não tem etapa 1 (não é o teste
        // com o alisson) — já entra direto em modo de torneio geral.
        estado = (getOthers() > 3) ? TORNEIO : PROCURANDO;
 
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
                    // Continua girando o radar enquanto persegue o alisson,
                    // pra não ficar cego entre um scan e outro.
                    if (getRadarTurnRemaining() == 0.0) {
                        setTurnRadarRight(360);
                    }
                    break;
 
                case TORNEIO:
                    // Combate geral: nunca fica parado, sempre varre o radar
                    // e se movimenta, mesmo sem ninguém à vista no momento.
                    if (getRadarTurnRemaining() == 0.0) {
                        setTurnRadarRight(360);
                    }
                    movimentoPadrao();
                    break;
            }
 
            execute();
        }
    }
 
    private void procurarAlisson() {
        if (getRadarTurnRemaining() == 0.0) {
            setTurnRadarRight(360);
        }
    }
 
    // Movimento default usado quando ninguém está sendo mirado agora mesmo,
    // pra nunca deixar o robô estático (o que te derrotou na última batalha).
    private void movimentoPadrao() {
        if (getVelocity() == 0 && getDistanceRemaining() == 0) {
            double margem = getSentryBorderSize() + 30;
            double movimento = 120 * direcao;
 
            double preX = getX() + Math.sin(getHeadingRadians()) * movimento;
            double preY = getY() + Math.cos(getHeadingRadians()) * movimento;
 
            if (preX < margem || preX > getBattleFieldWidth() - margem ||
                preY < margem || preY > getBattleFieldHeight() - margem) {
                direcao *= -1;
                setTurnRight(45);
            }
            setAhead(120 * direcao);
        }
    }
 
    @Override
    public void onScannedRobot(ScannedRobotEvent e) {
 
        double anguloRadar = Utils.normalRelativeAngle(
                getHeadingRadians() + e.getBearingRadians() - getRadarHeadingRadians()
        );
        setTurnRadarRightRadians(anguloRadar * 1.9);
 
        if (estado == TORNEIO) {
            // Combate geral: ataca QUALQUER robô escaneado.
            esquivar(e);
            atacar(e);
 
        } else if (estado == ATAQUE) {
            // Ainda perseguindo o alisson especificamente: só reage a ele.
            if (e.getName().startsWith("lp2.alisson") || e.getName().contains("alisson")) {
                esquivar(e);
                atacar(e);
            }
 
        } else if (e.getName().startsWith("lp2.alisson") || e.getName().contains("alisson")) {
            achaAlisson(e);
        }
    }
 
    // Chamado assim que qualquer robô morre — usamos pra detectar a morte
    // do alisson e migrar pro modo de combate geral (é aqui que estava o bug:
    // sem isso, o robô ficava preso em ATAQUE sem nenhum inimigo válido).
    @Override
    public void onRobotDeath(RobotDeathEvent e) {
        if (e.getName().startsWith("lp2.alisson") || e.getName().contains("alisson")) {
            estado = TORNEIO;
        }
    }
 
    private void esquivar(ScannedRobotEvent e) {
        // Movimento perpendicular ao inimigo, com variação aleatória pra
        // dificultar previsão de mira (dodge lateral).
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
 
    public void achaAlisson(ScannedRobotEvent e) {
        if (!terminouVolta && estado == PROCURANDO) {
            estado = PAREDE;
        } else if (terminouVolta) {
            estado = ATAQUE;
            esquivar(e);
            atacar(e);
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
 
