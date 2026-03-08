//Name: Aderolu Haneef
//Language - Java
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// Main class for the Snake Game
public class SnakeGame extends JPanel implements ActionListener {
    // Constants for the game dimensions and settings
    private static final int WIDTH = 400; // Width of the game panel
    private static final int HEIGHT = 400; // Height of the game panel
    private static final int UNIT_SIZE = 20; // Size of each unit (snake segment, apple, etc.)
    private static final int GAME_UNITS = (WIDTH * HEIGHT) / (UNIT_SIZE * UNIT_SIZE); // Total number of units in the game panel
    private static final int DELAY_EASY = 150; // Delay for Easy level (milliseconds)
    private static final int DELAY_MEDIUM = DELAY_EASY / 2; // Delay for Medium level (half of Easy)
    private static final int DELAY_HARD = DELAY_EASY / 3; // Delay for Hard level (one-third of Easy)

    // Arrays to store the x and y coordinates of each snake segment
    private final int[] x = new int[GAME_UNITS];
    private final int[] y = new int[GAME_UNITS];

    // Variables to keep track of the snake's state and game progress
    private int bodyParts = 6; // Initial number of snake segments
    private int applesEaten; // Number of apples eaten by the snake
    private int consecutiveApples = 0; // Number of consecutive apples eaten
    private int appleX; // X coordinate of the apple
    private int appleY; // Y coordinate of the apple
    private int bigAppleX; // X coordinate of the big apple
    private int bigAppleY; // Y coordinate of the big apple
    private boolean bigAppleVisible = false; // Flag to indicate if the big apple is visible
    private Timer bigAppleTimer; // Timer to hide the big apple after 5 seconds
    private Timer gameTimer; // Timer to control the game speed
    private Random random; // Random number generator for apple positions
    private char direction = 'R'; // Initial direction of the snake (Right)
    private boolean running = false; // Flag to indicate if the game is running
    private int delay; // Delay based on the selected difficulty level
    private List<Integer> hallOfFame; // List to store the Hall of Fame scores
    private Color snakeColor; // Color of the snake
    private Color ballColor; // Color of the regular apple
    private Color bigBallColor; // Color of the big apple
    private boolean snakeIsEllipse; // Flag to indicate if the snake should be drawn as ellipses

    // Constructor to initialize the game with selected difficulty level and colors
    public SnakeGame(int delay, Color snakeColor, Color ballColor, Color bigBallColor, boolean snakeIsEllipse) {
        this.delay = delay; // Set the game delay based on the selected level
        this.snakeColor = snakeColor; // Set the snake color
        this.ballColor = ballColor; // Set the regular apple color
        this.bigBallColor = bigBallColor; // Set the big apple color
        this.snakeIsEllipse = snakeIsEllipse; // Set the snake shape
        random = new Random(); // Initialize the random number generator
        hallOfFame = loadHallOfFame(); // Load the Hall of Fame scores from a file
        setPreferredSize(new Dimension(WIDTH, HEIGHT)); // Set the preferred size of the game panel
        setBackground(Color.BLACK); // Set the background color of the game panel to black
        setFocusable(true); // Make the game panel focusable to receive key events
        addKeyListener(new MyKeyAdapter()); // Add a key listener to handle user input
        startGame(); // Start the game
    }

    // Method to start the game
    public void startGame() {
        newApple(); // deploy a new apple
        running = true; // Set the running  to true
        gameTimer = new Timer(delay, this); // Initialize the game timer with the selected delay
        gameTimer.start(); // Start the game timer
    }

    // Override the paintComponent method to draw the game elements
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g); // Call the superclass's paintComponent method
        draw(g); // Call the draw method to render the game elements
    }

    // Method to draw the game elements
    public void draw(Graphics g) {
        if (running) { // If the game is running
            Graphics2D g2d = (Graphics2D) g; // Cast the Graphics object to Graphics2D for advanced drawing

            // Draw the apple
            g.setColor(ballColor); // Set the color of the apple
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE); // Draw the apple as an oval

            // Draw the big apple if it is visible
            if (bigAppleVisible) {
                g.setColor(bigBallColor); // Set the color of the big apple
                g.fillOval(bigAppleX, bigAppleY, UNIT_SIZE * 2, UNIT_SIZE * 2); // Draw the big apple as a larger oval
            }

            // Draw the snake
            for (int i = 0; i < bodyParts; i++) { // Loop through each segment of the snake
                if (i == 0) { // If it's the head of the snake
                    g.setColor(snakeColor); // Set the color of the snake head
                } else { // If it's a body segment of the snake
                    g.setColor(new Color(45, 180, 0)); // Set the color of the snake body segments
                }
                if (snakeIsEllipse) { // If the snake should be drawn as ellipses
                    Ellipse2D.Double segment = new Ellipse2D.Double(x[i], y[i], UNIT_SIZE, UNIT_SIZE); // Create an ellipse for the segment
                    g2d.fill(segment); // Fill the ellipse
                } else { // If the snake should be drawn as rectangles
                    g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE); // Draw the segment as a rectangle
                }
            }

            // Draw the score
            g.setColor(Color.RED); // Set the color of the score text
            g.setFont(new Font("Ink Free", Font.BOLD, 40)); // Set the font of the score text
            FontMetrics metrics = g.getFontMetrics(); // Get the font metrics for alignment
            g.drawString("Score: " + applesEaten, (WIDTH - metrics.stringWidth("Score: " + applesEaten)) / 2, g.getFont().getSize()); // Draw the score text centered at the top
        } else { // If the game is not running
            gameOver(g); // Call the gameOver method to display the game over screen
        }
    }

    // Method to spawn a new apple
    public void newApple() {
        if (consecutiveApples >= 5) { // If 5 consecutive small apples have been eaten
            newBigApple(); // Spawn a big apple
        } else { // Otherwise, spawn a re.gular apple
            appleX = random.nextInt((int) (WIDTH / UNIT_SIZE)) * UNIT_SIZE; // Generate a random X coordinate for the apple
            appleY = random.nextInt((int) (HEIGHT / UNIT_SIZE)) * UNIT_SIZE; // Generate a random Y coordinate for the apple
        }
    }

    // Method to spawn a new big apple
    public void newBigApple() {
        bigAppleX = random.nextInt((int) (WIDTH / UNIT_SIZE)) * UNIT_SIZE; // Generate a random X coordinate for the big apple
        bigAppleY = random.nextInt((int) (HEIGHT / UNIT_SIZE)) * UNIT_SIZE; // Generate a random Y coordinate for the big apple
        bigAppleVisible = true; // Set the big apple visibility flag to true
        consecutiveApples = 0; // Reset the consecutive apples counter

        // Start a timer to hide the big apple after 5 seconds
        bigAppleTimer = new Timer(5000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bigAppleVisible = false; // Set the big apple visibility flag to false
                bigAppleTimer.stop(); // Stop the big apple timer
                newApple(); // Spawn a new regular apple
            }
        });
        bigAppleTimer.setRepeats(false); // Set the timer to run only once
        bigAppleTimer.start(); // Start the big apple timer
    }

    // Method to move the snake
    public void move() {
        for (int i = bodyParts; i > 0; i--) { // Shift the snake segments backward
            x[i] = x[i - 1]; // Move the x-coordinate of each segment to the previous segment's x-coordinate
            y[i] = y[i - 1]; // Move the y-coordinate of each segment to the previous segment's y-coordinate
        }
        switch (direction) { // Determine the direction of the snake's head
            case 'U': // If the direction is Up
                y[0] = y[0] - UNIT_SIZE; // Move the head up by one unit size
                if (y[0] < 0) { // If the head moves out of the top boundary
                    y[0] = HEIGHT - UNIT_SIZE; // Wrap the head to the bottom boundary
                }
                break;
            case 'D': // If the direction is Down
                y[0] = y[0] + UNIT_SIZE; // Move the head down by one unit size
                if (y[0] >= HEIGHT) { // If the head moves out of the bottom boundary
                    y[0] = 0; // Wrap the head to the top boundary
                }
                break;
            case 'L': // If the direction is Left
                x[0] = x[0] - UNIT_SIZE; // Move the head left by one unit size
                if (x[0] < 0) { // If the head moves out of the left boundary
                    x[0] = WIDTH - UNIT_SIZE; // Wrap the head to the right boundary
                }
                break;
            case 'R': // If the direction is Right
                x[0] = x[0] + UNIT_SIZE; // Move the head right by one unit size
                if (x[0] >= WIDTH) { // If the head moves out of the right boundary
                    x[0] = 0; // Wrap the head to the left boundary
                }
                break;
        }
    }

    // Method to check if the snake has eaten an apple or a big apple
    public void checkApple() {
        if ((x[0] == appleX) && (y[0] == appleY)) { // If the snake's head is at the same position as the apple
            bodyParts++; // Increase the number of snake segments
            applesEaten++; // Increase the number of apples eaten
            consecutiveApples++; // Increase the consecutive apples counter
            newApple(); // Spawn a new apple
        }

        if (bigAppleVisible && (x[0] == bigAppleX) && (y[0] == bigAppleY)) { // If the snake's head is at the same position as the big apple and the big apple is visible
            bodyParts++; // Increase the number of snake segments
            applesEaten += 10; // Increase the number of apples eaten by 10
            bigAppleVisible = false; // Set the big apple visibility flag to false
            bigAppleTimer.stop(); // Stop the big apple timer
            consecutiveApples = 0; // Reset the consecutive apples counter
            newApple(); // Spawn a new apple
        }
    }

    // Method to check for collisions (snake eating itself)
    public void checkCollisions() {
        // Checks if head collides with any part of the body
        for (int i = 1; i < bodyParts; i++) { // Loop through each body segment of the snake
            if ((x[0] == x[i]) && (y[0] == y[i])) { // If the head is at the same position as any body segment
                running = false; // Set the running flag to false (game over)
                showGameOverOptions(); // Show the game over options dialog
                break; // Exit the loop after showing the options
            }
        }
    }

    // Method to display the game over screen
    public void gameOver(Graphics g) {
        // Game Over text
        g.setColor(Color.RED); // Set the color of the game over text
        g.setFont(new Font("Ink Free", Font.BOLD, 40)); // Set the font of the game over text
        FontMetrics metrics1 = getFontMetrics(g.getFont()); // Get the font metrics for alignment
        g.drawString("Game Over", (WIDTH - metrics1.stringWidth("Game Over")) / 2, HEIGHT / 2); // Draw the game over text centered

        // Score text
        g.setColor(Color.RED); // Set the color of the score text
        g.setFont(new Font("Ink Free", Font.BOLD, 40)); // Set the font of the score text
        FontMetrics metrics2 = getFontMetrics(g.getFont()); // Get the font metrics for alignment
        g.drawString("Score: " + applesEaten, (WIDTH - metrics2.stringWidth("Score: " + applesEaten)) / 2, g.getFont().getSize()); // Draw the score text centered below the game over text
    }

    // Method to show game over options
    private void showGameOverOptions() {
        String[] options = {"Restart", "Quit", "Hall of Fame", "Clear Hall of Fame"}; // Define the options for the dialog
        int choice = JOptionPane.showOptionDialog(null, "Choose an option:", "Game Over", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]); // Show the dialog and get the user's choice

        switch (choice) { // Handle the user's choice
            case 0: // If the user chooses Restart
                saveScoreToHallOfFame(applesEaten); // Save the current score to the Hall of Fame
                resetGame(); // Reset the game
                break;
            case 1: // If the user chooses Quit
                System.exit(0); // Exit the application
                break;
            case 2: // If the user chooses Hall of Fame
                showHallOfFame(); // Show the Hall of Fame dialog
                showGameOverOptions(); // Show the game over options dialog again after viewing the Hall of Fame
                break;
            case 3: // If the user chooses Clear Hall of Fame
                clearHallOfFame(); // Clear the Hall of Fame scores
                showGameOverOptions(); // Show the game over options dialog again after clearing the Hall of Fame
                break;
            default: // If the user makes no selection or closes the dialog
                System.exit(0); // Exit the application
                break;
        }
    }

    // Method to reset the game
    private void resetGame() {
        bodyParts = 6; // Reset the number of snake segments to 6
        applesEaten = 0; // Reset the number of apples eaten to 0
        consecutiveApples = 0; // Reset the consecutive apples counter to 0
        direction = 'R'; // Reset the direction of the snake to Right
        running = false; // Set the running flag to false
        gameTimer.stop(); // Stop the game timer
        newApple(); // Spawn a new apple
        running = true; // Set the running flag to true
        gameTimer.start(); // Start the game timer
    }

    // Method to save the score to the Hall of Fame
    private void saveScoreToHallOfFame(int score) {
        if (hallOfFame.size() < 10 || score > hallOfFame.get(9)) { // If the Hall of Fame has less than 10 scores or the current score is higher than the lowest score in the Hall of Fame
            hallOfFame.add(score); // Add the current score to the Hall of Fame
            Collections.sort(hallOfFame, Collections.reverseOrder()); // Sort the scores in descending order
            if (hallOfFame.size() > 10) { // If the Hall of Fame has more than 10 scores
                hallOfFame.remove(10); // Remove the 11th score (keep only the top 10 scores)
            }
            saveHallOfFameToFile(); // Save the updated Hall of Fame scores to a file
        }
    }

    // Method to save the Hall of Fame scores to a file
    private void saveHallOfFameToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("hall_of_fame.txt"))) { // Create a BufferedWriter to write to the file
            for (int score : hallOfFame) { // Loop through each score in the Hall of Fame
                writer.write(String.valueOf(score)); // Write the score as a string
                writer.newLine(); // Move to the next line
            }
        } catch (IOException e) { // Catch any IOExceptions
            e.printStackTrace(); // Print the stack trace for debugging
        }
    }

    // Method to load the Hall of Fame scores from a file
    private List<Integer> loadHallOfFame() {
        List<Integer> scores = new ArrayList<>(); // Create a new ArrayList to store the scores
        try (BufferedReader reader = new BufferedReader(new FileReader("hall_of_fame.txt"))) { // Create a BufferedReader to read from the file
            String line;
            while ((line = reader.readLine()) != null) { // Read each line from the file until the end
                scores.add(Integer.parseInt(line)); // Parse the line as an integer and add it to the scores list
            }
        } catch (FileNotFoundException e) { // Catch FileNotFoundException if the file does not exist
            // File does not exist, create an empty list
        } catch (IOException e) { // Catch any IOExceptions
            e.printStackTrace(); // Print the stack trace for debugging
        }
        return scores; // Return the list of scores
    }

    // Method to show the Hall of Fame dialog
    private void showHallOfFame() {
        StringBuilder hallOfFameText = new StringBuilder(); // Create a StringBuilder to build the Hall of Fame text
        hallOfFameText.append("Hall of Fame\n"); // Append the title "Hall of Fame"
        for (int i = 0; i < hallOfFame.size(); i++) { // Loop through each score in the Hall of Fame
            hallOfFameText.append(i + 1).append(". ").append(hallOfFame.get(i)).append(" points\n"); // Append the rank and score
        }
        JOptionPane.showMessageDialog(null, hallOfFameText.toString(), "Hall of Fame", JOptionPane.INFORMATION_MESSAGE); // Show the Hall of Fame dialog with the text
    }

    // Method to clear the Hall of Fame scores
    private void clearHallOfFame() {
        hallOfFame.clear(); // Clear the Hall of Fame list
        saveHallOfFameToFile(); // Save the cleared Hall of Fame list to the file
        JOptionPane.showMessageDialog(null, "Hall of Fame cleared.", "Clear Hall of Fame", JOptionPane.INFORMATION_MESSAGE); // Show a confirmation dialog
    }

    // Override the actionPerformed method to handle timer actions
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) { // If the game is running
            move(); // Move the snake
            checkApple(); // Check if the snake has eaten an apple or a big apple
            checkCollisions(); // Check for collisions (snake hitting itself)
        }
        repaint(); // Repaint the game panel
    }

    // Inner class to handle key events
    private class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) { // Handle key press events
            switch (e.getKeyCode()) { // Determine which key was pressed
                case KeyEvent.VK_LEFT: // If the Left arrow key was pressed
                    if (direction != 'R') { // If the current direction is not Right
                        direction = 'L'; // Change the direction to Left
                    }
                    break;
                case KeyEvent.VK_RIGHT: // If the Right arrow key was pressed
                    if (direction != 'L') { // If the current direction is not Left
                        direction = 'R'; // Change the direction to Right
                    }
                    break;
                case KeyEvent.VK_UP: // If the Up arrow key was pressed
                    if (direction != 'D') { // If the current direction is not Down
                        direction = 'U'; // Change the direction to Up
                    }
                    break;
                case KeyEvent.VK_DOWN: // If the Down arrow key was pressed
                    if (direction != 'U') { // If the current direction is not Up
                        direction = 'D'; // Change the direction to Down
                    }
                    break;
            }
        }
    }

    // Main method to launch the game
    public static void main(String[] args) {
        // Level selection dialog
        String[] snakeOptions = {"Easy", "Medium", "Hard"}; // Define the level options
        int snakeChoice = JOptionPane.showOptionDialog(null, "Choose a level:", "Level Selection", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, snakeOptions, snakeOptions[0]); // Show the dialog and get the user's choice
        int delay;
        switch (snakeChoice) { // Handle the user's choice
            case 0: // If the user chooses Easy
                delay = DELAY_EASY; // Set the delay to Easy level
                break;
            case 1: // If the user chooses Medium
                delay = DELAY_MEDIUM; // Set the delay to Medium level
                break;
            case 2: // If the user chooses Hard
                delay = DELAY_HARD; // Set the delay to Hard level
                break;
            default: // If the user makes no selection or closes the dialog
                delay = DELAY_EASY; // Default to Easy level
                break;
        }

        // Color selection dialog
        Color snakeColor = JColorChooser.showDialog(null, "Choose Snake Color", Color.GREEN); // Show color chooser for snake color
        Color ballColor = JColorChooser.showDialog(null, "Choose Ball Color", Color.RED); // Show color chooser for ball color
        Color bigBallColor = JColorChooser.showDialog(null, "Choose Big Ball Color", Color.YELLOW); // Show color chooser for big ball color

        // Shape selection dialog
        String[] shapeOptions = {"Ellipse", "Rectangle"}; // Define the shape options
        int shapeChoice = JOptionPane.showOptionDialog(null, "Choose Snake Shape:", "Shape Selection", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, shapeOptions, shapeOptions[0]); // Show the dialog and get the user's choice
        boolean snakeIsEllipse = (shapeChoice == 0); // Determine if the snake should be drawn as ellipses

        JFrame snakeFrame = new JFrame("Snake Game"); // Create a new JFrame for the game
        SnakeGame snakeGame = new SnakeGame(delay, snakeColor, ballColor, bigBallColor, snakeIsEllipse); // Create a new SnakeGame instance with the selected settings
        snakeFrame.add(snakeGame); // Add the SnakeGame panel to the JFrame
        snakeFrame.pack(); // Pack the JFrame to fit the preferred size of the panel
        snakeFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Set the default close operation to exit the application
        snakeFrame.setLocationRelativeTo(null); // Center the JFrame on the screen
        snakeFrame.setVisible(true); // Make the JFrame visible
    }
}