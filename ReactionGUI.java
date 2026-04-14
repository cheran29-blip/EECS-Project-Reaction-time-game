import com.fazecast.jSerialComm.SerialPort;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ReactionGUI {

    private static JLabel statusLabel;
    private static JLabel timeLabel;
    private static JLabel averageLabel;
    private static JLabel attemptsLabel;

    private static int totalTime = 0;
    private static int successfulAttempts = 0;

    public static void main(String[] args) {

        // create main window
        JFrame frame = new JFrame("Reaction Time Game");
        frame.setSize(500, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(4, 1));

        // labels for display
        statusLabel = new JLabel("Connecting...", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));

        timeLabel = new JLabel("Reaction Time: -- ms", SwingConstants.CENTER);
        timeLabel.setFont(new Font("Arial", Font.BOLD, 22));

        averageLabel = new JLabel("Average Time: -- ms", SwingConstants.CENTER);
        averageLabel.setFont(new Font("Arial", Font.PLAIN, 18));

        attemptsLabel = new JLabel("Successful Attempts: 0", SwingConstants.CENTER);
        attemptsLabel.setFont(new Font("Arial", Font.PLAIN, 18));

        // add everything to frame
        frame.add(statusLabel);
        frame.add(timeLabel);
        frame.add(averageLabel);
        frame.add(attemptsLabel);

        frame.setVisible(true);

        // connect to Arduino (COM port)
        SerialPort port = SerialPort.getCommPort("COM6");
        port.setBaudRate(9600);
        port.setNumDataBits(8);
        port.setNumStopBits(SerialPort.ONE_STOP_BIT);
        port.setParity(SerialPort.NO_PARITY);
        port.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 0, 0);

        // try opening port
        if (!port.openPort()) {
            statusLabel.setText("Failed to connect to Arduino");
            return;
        }

        SwingUtilities.invokeLater(() -> statusLabel.setText("Connected to Arduino"));

        try {
            Thread.sleep(2500); // give Arduino time to reset
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(port.getInputStream()));

            while (true) {

                String line = reader.readLine(); // read data from Arduino

                if (line == null) {
                    continue; // skip if nothing received
                }

                line = line.trim();
                System.out.println("Arduino: " + line); // debug output

                // system waiting state
                if (line.equals("WAIT")) {
                    SwingUtilities.invokeLater(() ->
                            statusLabel.setText("Wait for the light..."));
                }

                // LED just turned on
                else if (line.equals("LIGHT_ON")) {
                    SwingUtilities.invokeLater(() ->
                            statusLabel.setText("LIGHT ON - press now!"));
                }

                // received reaction time
                else if (line.startsWith("TIME:")) {
                    String time = line.substring(5);

                    totalTime += Integer.parseInt(time);
                    successfulAttempts++;

                    int average = totalTime / successfulAttempts;

                    SwingUtilities.invokeLater(() -> {
                        statusLabel.setText("Good reaction!");
                        timeLabel.setText("Reaction Time: " + time + " ms");
                        averageLabel.setText("Average Time: " + average + " ms");
                        attemptsLabel.setText("Successful Attempts: " + successfulAttempts);
                    });
                }

                // pressed too early
                else if (line.equals("FALSE_START")) {
                    SwingUtilities.invokeLater(() -> {
                        statusLabel.setText("False start!");
                        timeLabel.setText("Reaction Time: -- ms");
                    });
                }

                // round finished
                else if (line.equals("LIGHT_OFF")) {
                    SwingUtilities.invokeLater(() ->
                            statusLabel.setText("Round complete"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            SwingUtilities.invokeLater(() -> statusLabel.setText("Read error"));
        }
    }
}