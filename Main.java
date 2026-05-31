import patterns.observer.WeatherReportProvider;
import view.MainFrame;
import view.WeatherChartsPanel;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Create the Observer charts panel
        WeatherChartsPanel chartsPanel = new WeatherChartsPanel();

        // Create the background thread for weather updates (Publisher/Subject)
        WeatherReportProvider provider = new WeatherReportProvider();
        provider.addObserver(chartsPanel);
        Thread providerThread = new Thread(provider);
        providerThread.start();

        // Launch the GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Try to use system look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Fallback to default
            }
            
            MainFrame mainFrame = new MainFrame(chartsPanel);
            mainFrame.setVisible(true);
        });

        // Add shutdown hook to stop the background thread gracefully
        Runtime.getRuntime().addShutdownHook(new Thread(provider::stop));
    }
}
