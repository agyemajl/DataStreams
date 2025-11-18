import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileStreamer extends JFrame {

    JTextArea originalDisplay;
    JTextArea filteredDisplay;
    JTextField searchDisplay;
    JButton loadBtn, searchBtn, quitBtn;

    Path FilePath;

    public FileStreamer() {
        super("FileStreamer");

        originalDisplay = new JTextArea();
        filteredDisplay = new JTextArea();
        originalDisplay.setEditable(false);
        filteredDisplay.setEditable(false);

        JScrollPane scrollLeft = new JScrollPane(originalDisplay);
        JScrollPane scrollRight = new JScrollPane(filteredDisplay);

        JPanel textPanel = new JPanel(new GridLayout(1, 2));
        textPanel.add(scrollLeft);
        textPanel.add(scrollRight);

        searchDisplay = new JTextField(20);

        loadBtn = new JButton("Load File");
        searchBtn = new JButton("Search");
        quitBtn = new JButton("Quit");

        searchBtn.setEnabled(false);

        JPanel controlPanel = new JPanel();
        controlPanel.add(new JLabel("Search:"));
        controlPanel.add(searchDisplay);
        controlPanel.add(loadBtn);
        controlPanel.add(searchBtn);
        controlPanel.add(quitBtn);

        setLayout(new BorderLayout());
        add(textPanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);


        loadBtn.addActionListener(e -> loadFile());
        searchBtn.addActionListener(e -> searchFile());
        quitBtn.addActionListener(e -> System.exit(0));


        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }
    private void loadFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            FilePath = chooser.getSelectedFile().toPath();
            originalDisplay.setText("");
            filteredDisplay.setText("");

            try (Stream<String> lines = Files.lines(FilePath)) {
                List<String> allLines = lines.collect(Collectors.toList());
                allLines.forEach(line -> originalDisplay.append(line + "\n"));
                searchBtn.setEnabled(true);

            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error reading file.");
            }
        }
    }

    private void searchFile() {
        if (FilePath == null) return;

        String searchText = searchDisplay.getText().trim();
        filteredDisplay.setText("");

        try (Stream<String> lines = Files.lines(FilePath)) {
            List<String> matchingLines =
                    lines.filter(line -> line.toLowerCase().contains(searchText.toLowerCase()))
                            .collect(Collectors.toList());

            matchingLines.forEach(line -> filteredDisplay.append(line + "\n"));

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error searching file.");
        }
    }
}