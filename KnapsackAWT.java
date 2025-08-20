import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.Arrays;

public class KnapsackAWT extends Frame {
    private TextField weightsField, valuesField, capacityField;
    private TextArea resultArea;
    private Canvas canvas;
    private BufferedImage buffer; // Buffer for smooth rendering

    private int[][] dp; // DP table
    private int n, capacity; // Number of items and capacity
    private int[] weights, values; // Item weights and values

    public KnapsackAWT() {
        super("Knapsack Problem Solver");

        // Layout for inputs
        setLayout(new FlowLayout());

        // Input labels and fields
        Label weightsLabel = new Label("Enter Weights (comma-separated):");
        weightsField = new TextField(20);
        Label valuesLabel = new Label("Enter Values (comma-separated):");
        valuesField = new TextField(20);
        Label capacityLabel = new Label("Capacity:");
        capacityField = new TextField(5);

        // Solve button
        Button solveButton = new Button("Solve");
        solveButton.addActionListener(e -> solveKnapsack());

        // Result and visualization
        resultArea = new TextArea(5, 50);
        resultArea.setEditable(false);
        canvas = new Canvas() {
            @Override
            public void paint(Graphics g) {
                if (buffer != null) {
                    g.drawImage(buffer, 0, 0, null); // Draw the buffered image
                }
            }
        };
        canvas.setSize(700, 400);

        // Add components to the Frame
        add(weightsLabel);
        add(weightsField);
        add(valuesLabel);
        add(valuesField);
        add(capacityLabel);
        add(capacityField);
        add(solveButton);
        add(resultArea);
        add(canvas);

        // Frame settings
        setSize(800, 600);
        setVisible(true);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }

    private void solveKnapsack() {
        // Parse input
        try {
            String[] weightsInput = weightsField.getText().split(",");
            String[] valuesInput = valuesField.getText().split(",");
            weights = Arrays.stream(weightsInput).mapToInt(Integer::parseInt).toArray();
            values = Arrays.stream(valuesInput).mapToInt(Integer::parseInt).toArray();
            n = weights.length;
            capacity = Integer.parseInt(capacityField.getText().trim());
        } catch (NumberFormatException e) {
            resultArea.setText("Invalid input! Please enter valid numbers.");
            return;
        }

        // Initialize DP table
        dp = new int[n + 1][capacity + 1];

        // Solve using DP
        Thread solver = new Thread(() -> {
            for (int i = 1; i <= n; i++) {
                for (int w = 0; w <= capacity; w++) {
                    if (weights[i - 1] <= w) {
                        dp[i][w] = Math.max(dp[i - 1][w], dp[i - 1][w - weights[i - 1]] + values[i - 1]);
                    } else {
                        dp[i][w] = dp[i - 1][w];
                    }
                }
                // Update the buffer after completing a row
                updateBuffer(i);
                canvas.repaint();
                try {
                    Thread.sleep(300); // Delay for visualization
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }

            // Display the optimal value
            resultArea.setText("Optimal Value: " + dp[n][capacity]);
        });

        solver.start();
    }

    private void updateBuffer(int currentRow) {
        if (buffer == null) {
            buffer = new BufferedImage(700, 400, BufferedImage.TYPE_INT_RGB);
        }
        Graphics g = buffer.getGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 700, 400); // Clear the buffer

        int cellWidth = 50;
        int cellHeight = 30;

        // Draw weights header
        g.setColor(Color.BLACK);
        g.drawString("Weights (Capacity)", 150, 50);
        for (int w = 0; w <= capacity; w++) {
            g.drawString(String.valueOf(w), 200 + w * cellWidth, 70);
        }

        // Draw the DP table
        for (int i = 0; i <= currentRow; i++) { // Only draw up to the current row
            for (int w = 0; w <= capacity; w++) {
                int x = 200 + w * cellWidth;
                int y = 100 + i * cellHeight;

                // Highlight the current row
                if (i == currentRow) {
                    g.setColor(new Color(173, 216, 230)); // Light blue for current row
                } else {
                    g.setColor(Color.ORANGE); // Default cell color
                }

                g.fillRect(x, y - cellHeight, cellWidth, cellHeight);
                g.setColor(Color.BLACK);
                g.drawRect(x, y - cellHeight, cellWidth, cellHeight);

                // Draw cell value
                g.drawString(String.valueOf(dp[i][w]), x + 15, y - 10);
            }

            // Draw item values on the left side
            if (i > 0) {
                g.setColor(Color.BLACK);
                g.drawString("Item " + i + " (Value: " + values[i - 1] + ")", 100, 100 + i * cellHeight);
            }
        }
    }

    public static void main(String[] args) {
        new KnapsackAWT();
    }
}
