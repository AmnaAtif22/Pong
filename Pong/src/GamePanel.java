import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;
public class GamePanel extends JPanel implements Runnable {

    static final int GAME_WIDTH = 1000;
    static final int GAME_HEIGTH = (int)(GAME_WIDTH * (0.5555));
    static final Dimension SCREEN_SIZE = new Dimension(GAME_WIDTH,GAME_HEIGTH);
    static final int BALL_DIAMETER = 20;
    static  final int PADDEL_WIDTH = 25;
    static  final int PADDEL_HEIGTH = 100;
    Thread gameThread;
    Image image;
    Graphics graphics;
    Random random;
    Paddel paddel1;
    Paddel paddel2;
    Ball ball;
    Score score;

    GamePanel(){
        newPaddles();
        newBall();
        score = new Score(GAME_WIDTH, GAME_HEIGTH);
        this.setFocusable(true);
        this.addKeyListener(new AL());
        this.setPreferredSize(SCREEN_SIZE);

        gameThread = new Thread(this);
        gameThread.start();
    }

    public void newBall() {
        random = new Random();
        ball = new Ball((GAME_WIDTH/2)-(BALL_DIAMETER/2),random.nextInt(GAME_HEIGTH-BALL_DIAMETER),BALL_DIAMETER,BALL_DIAMETER);
    }

    public void newPaddles() {
       paddel1 = new Paddel(0,(GAME_HEIGTH/2)-(PADDEL_HEIGTH/2),PADDEL_WIDTH,PADDEL_HEIGTH,1);
       paddel2 = new Paddel(GAME_WIDTH-PADDEL_WIDTH,(GAME_HEIGTH/2)-(PADDEL_HEIGTH/2),PADDEL_WIDTH,PADDEL_HEIGTH,2);
    }
    public void paint(Graphics g){
        image = createImage(getWidth(),getHeight());
        graphics = image.getGraphics();
        draw(graphics);
        g.drawImage(image,0,0, this);


    }
    public void draw(Graphics g){
        paddel1.draw(g);
        paddel2.draw(g);
        ball.draw(g);
        score.draw(g);
    }
    public void move(){
        paddel1.move();
        paddel2.move();
        ball.move();
    }
    public void checkCollision(){

        // bounce ball off top & bottom window edges
        if(ball.y <= 0){
            ball.setYDirection(-ball.yVelocity);
        }
        if(ball.y >= GAME_HEIGTH-BALL_DIAMETER){
            ball.setYDirection(-ball.yVelocity);
        }
        //bounce ball off the paddles
        if(ball.intersects(paddel1)){
            ball.xVelocity = Math.abs(ball.xVelocity);
            ball.xVelocity++; //optional for more difficulty
            if(ball.yVelocity>0)
                ball.yVelocity++;//optional for more difficulty
            else
                ball.yVelocity--;
            ball.setXDirection(ball.xVelocity);
            ball.setYDirection(ball.yVelocity);
        }
        if(ball.intersects(paddel2)){
            ball.xVelocity = Math.abs(ball.xVelocity);
            ball.xVelocity++; //optional for more difficulty
            if(ball.yVelocity>0)
                ball.yVelocity++;//optional for more difficulty
            else
                ball.yVelocity--;
            ball.setXDirection(-ball.xVelocity);
            ball.setYDirection(ball.yVelocity);
        }

        //stops paddles at window edges
        if(paddel1.y<=0)
            paddel1.y=0;
        if(paddel1.y>= (GAME_HEIGTH-PADDEL_HEIGTH))
            paddel1.y = GAME_HEIGTH-PADDEL_HEIGTH;
        if(paddel2.y<=0)
            paddel2.y=0;
        if(paddel2.y>= (GAME_HEIGTH-PADDEL_HEIGTH))
            paddel2.y = GAME_HEIGTH-PADDEL_HEIGTH;
        //give a player 1 point and creates new paddles & ball

        if(ball.x <=0){
            score.player2++;
            newPaddles();
            newBall();
            System.out.println("player 2:" + score.player2);
        }
        if(ball.x <= GAME_WIDTH-BALL_DIAMETER){
            score.player1++;
            newPaddles();
            newBall();
            System.out.println("player 1:" + score.player1);
        }
    }
    public void run(){
        //game loop
        long lastTime = System.nanoTime();
        double amountOfTicks = 60.0;
        double ns = 1000000000/ amountOfTicks;
        double delta = 0;
        while(true) {
            long now = System.nanoTime();
            delta += (now -lastTime)/ns;
            lastTime = now;
            if(delta>=1) {
                move();
                checkCollision();
                repaint();
                delta--;
            }
        }

    }
    public class AL extends KeyAdapter{
        public void keyPressed(KeyEvent e){
            paddel1.KeyPressed(e);
            paddel2.KeyPressed(e);
        }
    public void keyReleased(KeyEvent e){
            paddel1.KeyReleased(e);
            paddel2.KeyReleased(e);
        }
    }

}
