
package workshopregistrationform;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class WorkshopRegistrationForm extends JFrame {

    private static final String[] WORKSHOPS = {"Robotics", "Design", "Coding"};
    private static final String[] WORKSHOP_LABELS = {"Robotics · 150 TL", "Design · 100 TL", "Coding · 120 TL"};
    private static final int[] PRICES = {150, 100, 120};
    private static final int KIT_PRICE = 30;

    private final JTextField nameField = new JTextField(15);
    private final JComboBox<String> workshopBox = new JComboBox<>(WORKSHOP_LABELS);
    private final JRadioButton morningRadio = new JRadioButton("Morning");
    private final JRadioButton afternoonRadio = new JRadioButton("Afternoon");
    private final ButtonGroup sessionGroup = new ButtonGroup();
    private final JCheckBox kitCheck = new JCheckBox("Materials kit (+30 TL)");
    private final JLabel totalLabel = new JLabel("0 TL");
    private final JLabel warningLabel = new JLabel(" ");
    private final JTextArea summaryArea = new JTextArea(6, 20);
    private final JButton confirmButton = new JButton("Confirm");
    private final JButton clearButton = new JButton("Clear");

    public WorkshopRegistrationForm() {
        super("Workshop Registration");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Initial state: no workshop, no session selected
        workshopBox.setSelectedIndex(-1);
        sessionGroup.add(morningRadio);
        sessionGroup.add(afternoonRadio);
        summaryArea.setEditable(false);
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 16f));
        warningLabel.setForeground(Color.RED);

        buildLayout();
        addListeners();

        pack();
        setLocationRelativeTo(null);
    }

    private void buildLayout() {
        // Left column: name + workshop
        JPanel left = new JPanel(new GridLayout(4, 1, 5, 5));
        left.add(new JLabel("Participant name"));
        left.add(nameField);
        left.add(new JLabel("Workshop"));
        left.add(workshopBox);

        // Middle column: session, kit, fee, buttons
        JPanel middle = new JPanel(new GridLayout(5, 1, 5, 5));
        JPanel sessionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        sessionPanel.add(morningRadio);
        sessionPanel.add(afternoonRadio);
        JPanel feePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        feePanel.add(new JLabel("Total fee"));
        feePanel.add(totalLabel);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        buttonPanel.add(confirmButton);
        buttonPanel.add(clearButton);
        middle.add(new JLabel("Session"));
        middle.add(sessionPanel);
        middle.add(kitCheck);
        middle.add(feePanel);
        middle.add(buttonPanel);

        // Right column: summary (next to the session section)
        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(new TitledBorder("Registration summary"));
        right.add(new JScrollPane(summaryArea), BorderLayout.CENTER);

        JPanel top = new JPanel(new GridLayout(1, 3, 15, 0));
        top.add(left);
        top.add(middle);
        top.add(right);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(top, BorderLayout.CENTER);
        root.add(warningLabel, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addListeners() {
        // Live fee: update whenever a selection changes
        workshopBox.addActionListener(e -> updateFee());
        kitCheck.addActionListener(e -> updateFee());

        confirmButton.addActionListener(e -> confirmRegistration());
        clearButton.addActionListener(e -> clearForm());
    }

    private int calculateFee() {
        int index = workshopBox.getSelectedIndex();
        if (index < 0) {
            return 0; // 0 TL until a workshop is selected
        }
        int total = PRICES[index];
        if (kitCheck.isSelected()) {
            total += KIT_PRICE;
        }
        return total;
    }

    private void updateFee() {
        totalLabel.setText(calculateFee() + " TL");
    }

    private void confirmRegistration() {
        String name = nameField.getText().trim();

        // Validate: show a field-specific warning, keep all inputs
        if (name.isEmpty()) {
            showWarning("Enter a participant name.");
            return;
        }
        if (workshopBox.getSelectedIndex() < 0) {
            showWarning("Select a workshop.");
            return;
        }
        if (!morningRadio.isSelected() && !afternoonRadio.isSelected()) {
            showWarning("Select a session.");
            return;
        }

        // Valid registration: clear warning, show summary
        warningLabel.setText(" ");
        String session = morningRadio.isSelected() ? "Morning" : "Afternoon";
        summaryArea.setText(
                "Name: " + name + "\n" +
                "Workshop: " + WORKSHOPS[workshopBox.getSelectedIndex()] + "\n" +
                "Session: " + session + "\n" +
                "Materials kit: " + (kitCheck.isSelected() ? "Yes" : "No") + "\n" +
                "Total fee: " + calculateFee() + " TL");
    }

    private void showWarning(String message) {
        warningLabel.setText(message);
    }

    private void clearForm() {
        nameField.setText("");
        workshopBox.setSelectedIndex(-1);
        sessionGroup.clearSelection();
        kitCheck.setSelected(false);
        warningLabel.setText(" ");
        summaryArea.setText("");
        updateFee(); // back to 0 TL
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WorkshopRegistrationForm().setVisible(true));
    }
}