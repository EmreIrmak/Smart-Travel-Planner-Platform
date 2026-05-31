package view;

import models.City;
import models.WeatherState;
import patterns.observer.WeatherObserver;
import repository.CityRepository;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Custom JPanel to draw the Bar Chart and Pie Chart dynamically.
 * Implements WeatherObserver to react to updates from the separate thread.
 */
public class WeatherChartsPanel extends JPanel implements WeatherObserver {

    private BarChartPanel barChartPanel;
    private PieChartPanel pieChartPanel;

    public WeatherChartsPanel() {
        setLayout(new BorderLayout(10, 0));
        setBorder(BorderFactory.createTitledBorder("Dynamic Weather Dashboard (Observer)"));
        setBackground(new Color(245, 245, 245));

        barChartPanel = new BarChartPanel();
        pieChartPanel = new PieChartPanel();

        JScrollPane barScroll = new JScrollPane(barChartPanel);
        barScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        barScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        barScroll.setBorder(BorderFactory.createEmptyBorder());
        barScroll.getViewport().setBackground(new Color(245, 245, 245));

        add(barScroll, BorderLayout.CENTER);
        add(pieChartPanel, BorderLayout.EAST);
        setPreferredSize(new Dimension(1000, 320));
    }

    @Override
    public void onWeatherUpdated() {
        // Redraw charts on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            barChartPanel.repaint();
            pieChartPanel.repaint();
        });
    }

    // --- Inner class for Scrollable Bar Chart ---
    private class BarChartPanel extends JPanel {
        public BarChartPanel() {
            setBackground(new Color(245, 245, 245));
        }

        @Override
        public Dimension getPreferredSize() {
            List<City> cities = CityRepository.getInstance().getCities();
            // Assign fixed 60 pixels per bar so it stretches and activates the scrollbar
            int width = cities == null ? 400 : (cities.size() * 60) + 40; 
            return new Dimension(width, 280);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            List<City> cities = CityRepository.getInstance().getCities();
            if (cities == null || cities.isEmpty()) return;

            int barWidth = 60;
            int width = cities.size() * barWidth; 
            int zeroLineY = 160;

            g.setColor(Color.DARK_GRAY);
            g.drawLine(20, zeroLineY, 20 + width, zeroLineY); 
            g.drawString("Temperatures (°C)", 20, 20);

            for (int i = 0; i < cities.size(); i++) {
                City city = cities.get(i);
                int tempHeight = (int) Math.abs(city.getCurrentTemperature() * 3); // Scale up
                
                int barX = 20 + (i * barWidth);
                if (city.getCurrentTemperature() >= 0) {
                    g.setColor(new Color(220, 53, 69)); // Red for positive
                    g.fillRect(barX + 5, zeroLineY - tempHeight, barWidth - 10, tempHeight);
                } else {
                    g.setColor(new Color(13, 110, 253)); // Blue for negative
                    g.fillRect(barX + 5, zeroLineY, barWidth - 10, tempHeight);
                }
                
                g.setColor(Color.BLACK);
                String abbr = city.getName();
                // Apply the requirement: Take first 5 letters and add a dot
                if (abbr.length() > 5) {
                    abbr = abbr.substring(0, 5) + ".";
                }
                
                // Align text safely below the maximum negative drop
                g.drawString(abbr, barX + 5, 260);
                
                // Also draw the exact temperature value near the bar
                g.setColor(Color.GRAY);
                g.setFont(new Font("SansSerif", Font.PLAIN, 10));
                g.drawString(String.format("%.1f", city.getCurrentTemperature()), barX + 5, zeroLineY + (city.getCurrentTemperature() >= 0 ? 15 : -5));
                g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            }
        }
    }

    // --- Inner class for Fixed Pie Chart ---
    private class PieChartPanel extends JPanel {
        public PieChartPanel() {
            setPreferredSize(new Dimension(350, 280));
            setBackground(new Color(245, 245, 245));
            setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Color.LIGHT_GRAY)); // Separator line
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            List<City> cities = CityRepository.getInstance().getCities();
            if (cities == null || cities.isEmpty()) return;

            int x = 20;
            int y = 40;
            int width = 180;
            int height = 180;

            Map<WeatherState, Integer> counts = new HashMap<>();
            for (WeatherState state : WeatherState.values()) counts.put(state, 0);
            for (City city : cities) counts.put(city.getCurrentWeatherState(), counts.get(city.getCurrentWeatherState()) + 1);

            int total = cities.size();
            int startAngle = 0;
            
            Color[] colors = {new Color(255, 193, 7), Color.LIGHT_GRAY, new Color(23, 162, 184), Color.WHITE};
            WeatherState[] states = WeatherState.values();

            g.setColor(Color.DARK_GRAY);
            g.drawString("Weather Distribution", x, y - 15);

            for (int i = 0; i < states.length; i++) {
                int count = counts.get(states[i]);
                if (count == 0) continue; // Skip empty states for cleaner pie

                int arcAngle = (int) Math.round((count / (double) total) * 360);
                
                g.setColor(colors[i]);
                g.fillArc(x, y, width, height, startAngle, arcAngle);
                g.setColor(Color.BLACK);
                g.drawArc(x, y, width, height, startAngle, arcAngle);
                startAngle += arcAngle;
                
                // Draw Legend
                g.setColor(colors[i]);
                g.fillRect(x + width + 30, y + (i * 30), 20, 20);
                g.setColor(Color.BLACK);
                g.drawRect(x + width + 30, y + (i * 30), 20, 20);
                g.drawString(states[i].name() + " (" + count + ")", x + width + 60, y + (i * 30) + 15);
            }
        }
    }
}
