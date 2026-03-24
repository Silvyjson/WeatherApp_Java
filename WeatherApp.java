import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.*;
import javax.swing.*;

public class WeatherApp extends JFrame {

    private JTextField cityField;
    private JTextArea resultArea;
    private JComboBox<String> unitBox;
    private DefaultListModel<String> historyModel;

    private final String API_KEY = "736cbf7b116f0174c273287da8fce130";

    public WeatherApp() {
        setTitle("Weather Information App");
        setSize(500, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top panel
        JPanel topPanel = new JPanel();
        cityField = new JTextField(15);
        JButton searchBtn = new JButton("Search");

        unitBox = new JComboBox<>(new String[]{"Celsius", "Fahrenheit"});

        topPanel.add(new JLabel("City:"));
        topPanel.add(cityField);
        topPanel.add(unitBox);
        topPanel.add(searchBtn);

        add(topPanel, BorderLayout.NORTH);

        // Center result area
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        add(new JScrollPane(resultArea), BorderLayout.CENTER);

        // History panel
        historyModel = new DefaultListModel<>();
        JList<String> historyList = new JList<>(historyModel);
        add(new JScrollPane(historyList), BorderLayout.EAST);

        // Button action
        searchBtn.addActionListener(e -> fetchWeather());

        setVisible(true);
    }

    private void fetchWeather() {
        String city = cityField.getText().trim();

        if (city.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a city name.");
            return;
        }

        try {
            String unit = unitBox.getSelectedItem().equals("Celsius") ? "metric" : "imperial";

            String urlStr = "https://api.openweathermap.org/data/2.5/weather?q=" 
                    + city + "&appid=" + API_KEY + "&units=" + unit;

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();

            displayWeather(response.toString(), city, unit);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error fetching weather data.");
        }
    }

    private void displayWeather(String json, String city, String unit) {

        try {
            // Simple parsing (basic)
            String temp = json.split("\"temp\":")[1].split(",")[0];
            String humidity = json.split("\"humidity\":")[1].split("}")[0];
            String wind = json.split("\"speed\":")[1].split(",")[0];
            String condition = json.split("\"main\":\"")[1].split("\"")[0];

            String unitSymbol = unit.equals("metric") ? "°C" : "°F";

            String result = "City: " + city +
                    "\nTemperature: " + temp + unitSymbol +
                    "\nHumidity: " + humidity + "%" +
                    "\nWind Speed: " + wind +
                    "\nCondition: " + condition;

            resultArea.setText(result);

            // Add to history
            historyModel.addElement(city + " (" + new Date() + ")");

            // Dynamic background
            if (condition.equalsIgnoreCase("Clear")) {
                getContentPane().setBackground(Color.YELLOW);
            } else if (condition.equalsIgnoreCase("Clouds")) {
                getContentPane().setBackground(Color.LIGHT_GRAY);
            } else {
                getContentPane().setBackground(Color.CYAN);
            }

        } catch (Exception e) {
            resultArea.setText("Error parsing weather data.");
        }
    }

    public static void main(String[] args) {
        new WeatherApp();
    }
}
