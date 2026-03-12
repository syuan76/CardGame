import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GameView extends JFrame {
    private final int WINDOW_WIDTH = 1000;
    private final int WINDOW_HEIGHT = 800;
    private final int TITLE_BAR_HEIGHT = 23;

    private Game backend;
    private Image hiddenCard;

    private JPanel canvas;
    private JButton restartButton;

    public GameView(Game backend) {
        this.backend = backend;
        hiddenCard = new ImageIcon("src/main/resources/back.png").getImage();

        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setTitle("Crazy 8's");
        this.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);

        // 1. Create a custom JPanel to handle all the drawing
        canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g); // This ensures the background and components are drawn first

                // Instructions window
                if (backend.getState() == Game.STATE_INSTR) {
                    paintInstructions(g);
                    // Main game window
                } else if (backend.getState() == Game.STATE_MAIN) {
                    paintGame(g);
                    // Game over window
                } else if (backend.getState() == Game.STATE_END) {
                    paintEnd(g);
                }
            }
        };

        // 2. Set the canvas layout to null so we can freely position the button
        canvas.setLayout(null);
        canvas.setBackground(Color.WHITE); // Set default background

        // 3. Initialize the restart button
        restartButton = new JButton("Play Again");
        restartButton.setBounds(400, 400, 200, 50);
        restartButton.setFont(new Font("Serif", Font.BOLD, 20));
        restartButton.setVisible(false); // Hidden until the game ends

        // Tell the button what to do when clicked
        restartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                restartButton.setVisible(false);
                backend.restart();
            }
        });

        // 4. Add the button to the canvas, and the canvas to the window
        canvas.add(restartButton);
        this.add(canvas);

        this.setVisible(true);
    }

    public void showRestartButton() {
        restartButton.setVisible(true);
    }

    public void paintInstructions(Graphics g) {
        g.setColor(Color.BLUE);
        g.setFont(new Font("Serif", Font.BOLD, 50));
        g.drawString("INSTRUCTIONS: CRAZY 8'S", 150, 100);
        g.setColor(Color.BLACK);
        g.setFont(new Font("Serif", Font.PLAIN, 25));
        g.drawString("- Try to get rid of all your cards! This is a two-player card game. To start, each player is dealt 7", 20, 150);
        g.drawString("  cards.", 20,180);
        g.drawString("- You can play any card of the same suit as the Top Card.", 20, 220);
        g.drawString("- You can play any card of the same rank as the Top Card.", 20, 260);
        g.drawString("- You can always play an 8, and then you can change the suit to whatever you want.", 20, 300);
        g.drawString("- If you have no valid card to play, you can draw up to 3 cards from the deck. You can't draw", 20, 340);
        g.drawString("  if you have any cards that you can play in your hand. If you've drawn 3 cards and still can't", 20, 370);
        g.drawString("  play you must pass and the next player plays.", 20, 400);
        g.drawString("- If the deck is empty and neither player can make anymore progress, the game is over and the", 20, 440);
        g.drawString("  winner is determined by the player with the least amount of cards in their hand.", 20, 470);
        g.drawString("- First to get rid of all their cards wins. Good luck, and have fun!", 20, 510);
        g.setColor(Color.MAGENTA);
        g.setFont(new Font("Serif", Font.PLAIN, 40));
        g.drawString("Start by entering your names in the console!", 145, 600);
    }

    public void paintGame(Graphics g) {
        // Set background to white
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);
        // Draw Top Card in the center of the window
        g.drawImage(backend.getTopCard().getImage(), 450, 300, 965/8, 1358/8, this);
        // Label hands with player names
        g.setColor(Color.BLUE);
        g.setFont(new Font("Serif", Font.BOLD, 25));
        g.drawString(backend.getPlayer1().getName(), 25, 60);
        g.drawString(backend.getPlayer2().getName(), 25, WINDOW_HEIGHT - 25);
        // Show current player's cards, other player's cards are face down
        if (backend.getPlayerTurn() == 1) {
            for (int i = 0; i < backend.getPlayer1().getHand().size(); i++) {
                // Card size is 1/8 of original file size
                g.drawImage(backend.getPlayer1().getHand().get(i).getImage(), 25 + 20*i, 75, 965/8, 1358/8, this);
                // Label cards with their index
                g.setColor(Color.BLACK);
                g.setFont(new Font("Serif", Font.PLAIN, 15));
                g.drawString("[" + i + "]", 25 + 20*i, 260);
            }
            for (int i = 0; i < backend.getPlayer2().getHand().size(); i++) {
                // Card size is 1/8 of original file size
                g.drawImage(hiddenCard, 25 + 20*i, WINDOW_HEIGHT - 225, 965/8, 1358/8, this);
                // Label cards with their index
                g.drawString("[" + i + "]", 25 + 20*i, WINDOW_HEIGHT - 235);
            }
        } else if (backend.getPlayerTurn() == 2) {
            for (int i = 0; i < backend.getPlayer1().getHand().size(); i++) {
                g.drawImage(hiddenCard, 25 + 20 * i, 75, 965/8, 1358/8, this);
                // Label cards with their index
                g.setColor(Color.BLACK);
                g.setFont(new Font("Serif", Font.PLAIN, 15));
                g.drawString("[" + i + "]", 25 + 20*i, 260);
            }
            for (int i = 0; i < backend.getPlayer2().getHand().size(); i++) {
                g.drawImage(backend.getPlayer2().getHand().get(i).getImage(), 25 + 20 * i, WINDOW_HEIGHT - 225, 965 / 8, 1358 / 8, this);
                // Label cards with their index
                g.drawString("[" + i + "]", 25 + 20*i, WINDOW_HEIGHT - 235);
            }
        }
    }

    public void paintEnd(Graphics g) {
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);
        g.setColor(Color.BLUE);
        g.setFont(new Font("Serif", Font.BOLD, 50));
        g.drawString("GAME OVER", 150, 100);
        if (backend.getWinner() == 1) {
            g.drawString(backend.getPlayer1().getName() + " won!", 150, 300);
        } else if (backend.getWinner() == 2) {
            g.drawString(backend.getPlayer2().getName() + " won!", 150, 300);
        } else if (backend.getWinner() == 3) {
            g.drawString("The deck is empty and neither player can make progress anymore! The winner will be the one with the smallest number of cards in their hand.", 150, 300);
            if (backend.getPlayer1().getHand().size() > backend.getPlayer2().getHand().size()) {
                g.drawString(backend.getPlayer1().getName() + " won!", 250, 350);
            } else if (backend.getPlayer2().getHand().size() > backend.getPlayer1().getHand().size()) {
                g.drawString(backend.getPlayer2().getName() + " won!", 250, 350);
            } else {
                g.drawString("Tie!", 250, 350);
            }
        }
    }
}