package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import java.util.prefs.Preferences;


public class SnakeGame extends JFrame {
    public SnakeGame(){
        setTitle("Rắn săn mồi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        GamePanel panel = new GamePanel();
        add(panel);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        
        panel.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SnakeGame::new);
    }
}


class GamePanel extends JPanel implements ActionListener {
    
    private static final int TILE = 20;
    private static final int W = 30;
    private static final int H = 20;
    private static final Preferences prefs = Preferences.userNodeForPackage(SnakeGame.class);

    
    private Timer timer;
    private int delay = 100;
    private final ArrayList<Point> snake = new ArrayList<>();
    private Point apple;
    private boolean running = false, paused = false, showInst = true;
    private int score = 0;
    private int highScore = 0;
    private SnakeDir dir = SnakeDir.RIGHT;
    private final Random rand = new Random();

    
    enum SnakeDir { UP, DOWN, LEFT, RIGHT }

  
    public GamePanel() {
        setPreferredSize(new Dimension(W * TILE, H * TILE));
        setBackground(Color.BLACK);
        setFocusable(true);

        highScore = prefs.getInt("highScore", 0);

        timer = new Timer(delay, this);

       
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                int k = e.getKeyCode();

                
                if (showInst) {
                    showInst = false;
                    startGame();
                    return;
                }

                if ((!running || paused) && k == KeyEvent.VK_R) { 
                    restart();
                    return;
                }

                
                if (k == KeyEvent.VK_SPACE && running) {
                    paused = !paused;
                    return;
                }

                
                if (!running || paused) return;

                switch (k) {
                    case KeyEvent.VK_UP: if (dir != SnakeDir.DOWN) dir = SnakeDir.UP; break;
                    case KeyEvent.VK_DOWN: if (dir != SnakeDir.UP) dir = SnakeDir.DOWN; break;
                    case KeyEvent.VK_LEFT: if (dir != SnakeDir.RIGHT) dir = SnakeDir.LEFT; break;
                    case KeyEvent.VK_RIGHT: if (dir != SnakeDir.LEFT) dir = SnakeDir.RIGHT; break;
                }
            }
        });
    }

    

    private void startGame() {
        String[] opts = {"Dễ (Chậm)", "Trung bình", "Khó (Nhanh)"};
        int choice = JOptionPane.showOptionDialog(this, "Chọn cấp độ:", "Cấp độ",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opts, opts[0]);
        
        switch (choice) {
            case 0: delay = 150; break;
            case 1: delay = 100; break;
            case 2: delay = 60; break;
            default: delay = 100;
        }
        timer.setDelay(delay);
        initGame();
        timer.start();
    }

    private void initGame() {
        snake.clear();
        int sx = W / 2, sy = H / 2;
        
        snake.add(new Point(sx, sy));
        snake.add(new Point(sx - 1, sy));
        snake.add(new Point(sx - 2, sy));
        
        dir = SnakeDir.RIGHT;
        score = 0;
        running = true;
        paused = false;
        spawnApple();
    }

    private void restart() {
        showInst = false;
        startGame(); 
        
        this.requestFocusInWindow(); 
        repaint();
    }
    
    private void checkHighScore() {
        if (score > highScore) {
            highScore = score;
            prefs.putInt("highScore", highScore);
        }
    }

    private void spawnApple() {
        ArrayList<Point> empty = new ArrayList<>();
        for (int x = 0; x < W; x++)
            for (int y = 0; y < H; y++) {
                Point p = new Point(x, y);
                if (!snake.contains(p)) empty.add(p);
            }
        
        if (!empty.isEmpty())
            apple = empty.get(rand.nextInt(empty.size()));
        else
            running = false; 
    }

    private void moveSnake() {
        Point head = new Point(snake.get(0));
        
        switch (dir) {
            case UP -> head.y--;
            case DOWN -> head.y++;
            case LEFT -> head.x--;
            case RIGHT -> head.x++;
        }

       
        if (head.x < 0) head.x = W - 1;
        if (head.x >= W) head.x = 0;
        if (head.y < 0) head.y = H - 1;
        if (head.y >= H) head.y = 0;

       
        for (Point p : snake)
            if (p.equals(head)) { 
                running = false; 
                timer.stop(); 
                checkHighScore();
                return; 
            }

        snake.add(0, head);
        
        
        if (head.equals(apple)) { 
            score += 10; 
            spawnApple(); 
        } else {
            snake.remove(snake.size() - 1);
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (running && !paused) moveSnake();
        repaint();
    }

    

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
       
        if (showInst) {
            int bx = 40, by = 40, bw = W * TILE - 80, bh = 220;
            g2.setColor(Color.WHITE);
            g2.drawRect(bx, by, bw, bh);
            g2.setFont(new Font("Arial", Font.BOLD, 18));
            g2.drawString("Hướng dẫn chơi Rắn săn mồi:", bx + 20, by + 30);
            g2.setFont(new Font("Arial", Font.PLAIN, 16));
            String[] lines = {
                    "- Dùng phím Mũi tên để di chuyển",
                    "- Ăn trái táo để tăng điểm",
                    "- Tránh tự cắn vào mình",
                    "- Nhấn SPACE để tạm dừng",
                    "- Nhấn R để chơi lại khi game over"
            };
            for (int i = 0; i < lines.length; i++) g2.drawString(lines[i], bx + 20, by + 60 + 30 * i);
            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString("Nhấn bất kỳ phím nào để bắt đầu!", bx + 20, by + 210);
            return;
        }

      
        g2.setColor(Color.DARK_GRAY);
        for (int i = 0; i <= W; i++) g2.drawLine(i * TILE, 0, i * TILE, H * TILE);
        for (int i = 0; i <= H; i++) g2.drawLine(0, i * TILE, W * TILE, i * TILE);

        
        if (apple != null) {
            g2.setColor(Color.RED);
            g2.fillOval(apple.x * TILE + 2, apple.y * TILE + 2, TILE - 4, TILE - 4);
        }

        
        Color headColor = Color.GREEN;
        Color bodyColor = new Color(34, 139, 34);

        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.get(i);
            g2.setColor(i == 0 ? headColor : bodyColor);
            g2.fillRect(p.x * TILE, p.y * TILE, TILE, TILE);
        }

     
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 14));
       
        g2.drawString("Score: " + score, 10, 15);
        
        
        String hsMsg = "High Score: " + highScore;
        int hsWidth = g2.getFontMetrics().stringWidth(hsMsg);
        g2.drawString(hsMsg, W * TILE - hsWidth - 10, 15);


        
        if (!running) {
            g2.setColor(Color.RED);
            g2.setFont(new Font("Arial", Font.BOLD, 20));
            String msg = "Game Over! Press R to restart.";
            int x = (W * TILE - g2.getFontMetrics().stringWidth(msg)) / 2;
            int y = H * TILE / 2;
            g2.drawString(msg, x, y);
            
           
            if (score == highScore && score > 0) {
                 g2.setColor(Color.YELLOW);
                 String newRecordMsg = "NEW HIGH SCORE!";
                 int nrX = (W * TILE - g2.getFontMetrics().stringWidth(newRecordMsg)) / 2;
                 g2.drawString(newRecordMsg, nrX, H * TILE / 2 + 30);
            }
        } else if (paused) {
            g2.setColor(Color.YELLOW);
            g2.setFont(new Font("Arial", Font.BOLD, 20));
            String msg = "Paused. Press R to restart, SPACE to resume.";
            int x = (W * TILE - g2.getFontMetrics().stringWidth(msg)) / 2;
            int y = H * TILE / 2;
            g2.drawString(msg, x, y);
        }
    }
}
