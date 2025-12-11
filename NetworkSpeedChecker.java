import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.io.*;
import java.net.*;

public class NetworkSpeedChecker {
    private JFrame frame;
    private JTextArea resultArea;
    private JButton checkSpeedButton, checkDevicesButton;
    
    public NetworkSpeedChecker() {
        frame = new JFrame("Network Speed & Device Checker");
        frame.setSize(350, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setBackground(Color.GRAY); // Set output body background color to gray

        checkSpeedButton = createCircleButton("Scanning");
        checkDevicesButton = createCircleButton("Connected Device");
        
        checkSpeedButton.addActionListener(e -> new Thread(this::checkInternetSpeed).start());
        checkDevicesButton.addActionListener(e -> new Thread(this::checkConnectedDevices).start());
        
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));
        panel.setBackground(Color.GRAY);
        panel.add(checkSpeedButton);
        panel.add(checkDevicesButton);
        
        frame.add(panel, BorderLayout.NORTH);
        frame.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        
        frame.setVisible(true);
    }

    private JButton createCircleButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillOval(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
            @Override
            protected void paintBorder(Graphics g) {
                g.setColor(getForeground());
                g.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
            }
            @Override
            public boolean contains(int x, int y) {
                return new Ellipse2D.Float(0, 0, getWidth(), getHeight()).contains(x, y);
            }
        };
        button.setPreferredSize(new Dimension(100, 100)); // Circle size
        button.setBackground(new Color(216, 72, 15)); // Navy blue
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        return button;
    }
    
    private void checkInternetSpeed() {
        try {
            resultArea.append("Measuring download speed...\n");
            URL url = new URL("https://speed.cloudflare.com/__down?bytes=10000000"); // Reliable 10MB test file
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setUseCaches(false);
            connection.setDoInput(true);
            connection.setConnectTimeout(10000); // 10 seconds timeout
            connection.setReadTimeout(30000); // 30 seconds timeout

            long startTime = System.nanoTime();
            InputStream inputStream = connection.getInputStream();
            byte[] buffer = new byte[8192];
            int bytesRead;
            int totalBytes = 0;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                totalBytes += bytesRead;
            }
            inputStream.close();
            connection.disconnect();
            long endTime = System.nanoTime();

            double timeTaken = (endTime - startTime) / 1e9; // Convert nanoseconds to seconds
            double speedMbps = (totalBytes * 8) / (timeTaken * 1_000_000); // Convert bytes to Megabits per second

            resultArea.append("Download Speed: " + String.format("%.2f", speedMbps) + " Mbps\n");
        } catch (Exception e) {
            resultArea.append("Error measuring speed: " + e.getMessage() + "\n");
        }
    }
    
    private void checkConnectedDevices() {
        try {
            resultArea.append("Checking connected devices...\n");
            Process process = Runtime.getRuntime().exec("arp -a");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            
            String line;
            resultArea.append("Connected Devices:\n");
            while ((line = reader.readLine()) != null) {
                resultArea.append(line + "\n");
            }
        } catch (Exception e) {
            resultArea.append("Error checking devices: " + e.getMessage() + "\n");
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(NetworkSpeedChecker::new);
    }
}
