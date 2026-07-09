import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class StudentUI extends JFrame {
    private JTextField txtName, txtRollNo, txtCourse, txtMarks;
    private JTable tblStudents;
    private DefaultTableModel tableModel;
    private DatabaseHandler dbHandler;
    private int selectedStudentId = -1; // -1 means no selection

    public StudentUI() {
        dbHandler = new DatabaseHandler();
        initComponents();
        loadStudentData();
    }

    private void initComponents() {
        // Set Look and Feel to System Native
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set system Look and Feel: " + e.getMessage());
        }

        setTitle("Cognetix Student Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Colors & Fonts
        Color primaryColor = new Color(41, 128, 185); // Professional blue
        Color bgColor = new Color(245, 247, 250);     // Light gray-blue background
        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        Font titleFont = new Font("Segoe UI", Font.BOLD, 22);

        getContentPane().setBackground(bgColor);

        // --- 1. TOP PANEL: Title Banner ---
        JPanel pnlTitle = new JPanel();
        pnlTitle.setBackground(primaryColor);
        pnlTitle.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 15));
        JLabel lblTitle = new JLabel("STUDENT MANAGEMENT SYSTEM");
        lblTitle.setFont(titleFont);
        lblTitle.setForeground(Color.WHITE);
        pnlTitle.add(lblTitle);
        add(pnlTitle, BorderLayout.NORTH);

        // --- 2. LEFT PANEL: Input Form ---
        JPanel pnlFormWrapper = new JPanel(new BorderLayout());
        pnlFormWrapper.setBackground(bgColor);
        pnlFormWrapper.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 10));

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);

        // Form Fields
        JLabel lblName = new JLabel("Full Name:");
        lblName.setFont(labelFont);
        txtName = new JTextField(15);
        txtName.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblRollNo = new JLabel("Roll Number:");
        lblRollNo.setFont(labelFont);
        txtRollNo = new JTextField(15);
        txtRollNo.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblCourse = new JLabel("Course:");
        lblCourse.setFont(labelFont);
        txtCourse = new JTextField(15);
        txtCourse.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblMarks = new JLabel("Marks (0-100):");
        lblMarks.setFont(labelFont);
        txtMarks = new JTextField(15);
        txtMarks.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Add elements to Form Panel
        gbc.gridx = 0; gbc.gridy = 0; pnlForm.add(lblName, gbc);
        gbc.gridx = 1; pnlForm.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 1; pnlForm.add(lblRollNo, gbc);
        gbc.gridx = 1; pnlForm.add(txtRollNo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; pnlForm.add(lblCourse, gbc);
        gbc.gridx = 1; pnlForm.add(txtCourse, gbc);

        gbc.gridx = 0; gbc.gridy = 3; pnlForm.add(lblMarks, gbc);
        gbc.gridx = 1; pnlForm.add(txtMarks, gbc);

        pnlFormWrapper.add(pnlForm, BorderLayout.CENTER);
        add(pnlFormWrapper, BorderLayout.WEST);

        // --- 3. RIGHT PANEL: Student JTable View ---
        JPanel pnlTableWrapper = new JPanel(new BorderLayout());
        pnlTableWrapper.setBackground(bgColor);
        pnlTableWrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 20));

        String[] columns = {"ID", "Roll Number", "Name", "Course", "Marks"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table is read-only
            }
        };

        tblStudents = new JTable(tableModel);
        tblStudents.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tblStudents.setRowHeight(25);
        tblStudents.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblStudents.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tblStudents.getTableHeader().setReorderingAllowed(false);

        // Enable sorting
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        tblStudents.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(tblStudents);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230), 1));
        pnlTableWrapper.add(scrollPane, BorderLayout.CENTER);
        add(pnlTableWrapper, BorderLayout.CENTER);

        // Add Selection Listener to Table Rows
        tblStudents.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = tblStudents.getSelectedRow();
                if (selectedRow != -1) {
                    // Convert row index in case table is sorted
                    int modelRow = tblStudents.convertRowIndexToModel(selectedRow);
                    
                    selectedStudentId = (int) tableModel.getValueAt(modelRow, 0);
                    txtRollNo.setText((String) tableModel.getValueAt(modelRow, 1));
                    txtName.setText((String) tableModel.getValueAt(modelRow, 2));
                    txtCourse.setText((String) tableModel.getValueAt(modelRow, 3));
                    txtMarks.setText(String.valueOf(tableModel.getValueAt(modelRow, 4)));

                    // Disable editing of Roll Number during update to ensure uniqueness stability
                    txtRollNo.setEditable(false);
                    txtRollNo.setBackground(new Color(240, 240, 240));
                }
            }
        });

        // --- 4. BOTTOM PANEL: Operations Buttons ---
        JPanel pnlButtons = new JPanel();
        pnlButtons.setBackground(bgColor);
        pnlButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 15));
        pnlButtons.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JButton btnAdd = new JButton("Add Student");
        JButton btnUpdate = new JButton("Update Student");
        JButton btnDelete = new JButton("Delete Student");
        JButton btnClear = new JButton("Clear / Reset");

        // Styling Buttons
        styleButton(btnAdd, new Color(46, 204, 113));    // Green
        styleButton(btnUpdate, new Color(52, 152, 219)); // Blue
        styleButton(btnDelete, new Color(231, 76, 60));  // Red
        styleButton(btnClear, new Color(149, 165, 166)); // Gray

        pnlButtons.add(btnAdd);
        pnlButtons.add(btnUpdate);
        pnlButtons.add(btnDelete);
        pnlButtons.add(btnClear);
        add(pnlButtons, BorderLayout.SOUTH);

        // --- Button Listeners ---

        btnAdd.addActionListener(e -> addStudentAction());
        btnUpdate.addActionListener(e -> updateStudentAction());
        btnDelete.addActionListener(e -> deleteStudentAction());
        btnClear.addActionListener(e -> clearFields());
    }

    private void styleButton(JButton btn, Color color) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void loadStudentData() {
        tableModel.setRowCount(0);
        List<Student> students = dbHandler.getAllStudents();
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getId(),
                    s.getRollNo(),
                    s.getName(),
                    s.getCourse(),
                    s.getMarks()
            });
        }
    }

    private void addStudentAction() {
        String name = txtName.getText().trim();
        String rollNo = txtRollNo.getText().trim();
        String course = txtCourse.getText().trim();
        String marksText = txtMarks.getText().trim();

        if (name.isEmpty() || rollNo.isEmpty() || course.isEmpty() || marksText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (dbHandler.checkDuplicateRollNo(rollNo, -1)) {
            JOptionPane.showMessageDialog(this, "Roll Number already exists.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int marks;
        try {
            marks = Integer.parseInt(marksText);
            if (marks < 0 || marks > 100) {
                JOptionPane.showMessageDialog(this, "Please Enter Valid Marks (0-100).", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Marks must be numeric.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Student s = new Student(rollNo, name, course, marks);
        if (dbHandler.insertStudent(s)) {
            JOptionPane.showMessageDialog(this, "Record Added Successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadStudentData();
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Database Error!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStudentAction() {
        if (selectedStudentId == -1) {
            JOptionPane.showMessageDialog(this, "No Student Selected", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = txtName.getText().trim();
        String rollNo = txtRollNo.getText().trim();
        String course = txtCourse.getText().trim();
        String marksText = txtMarks.getText().trim();

        if (name.isEmpty() || rollNo.isEmpty() || course.isEmpty() || marksText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (dbHandler.checkDuplicateRollNo(rollNo, selectedStudentId)) {
            JOptionPane.showMessageDialog(this, "Roll Number already exists.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int marks;
        try {
            marks = Integer.parseInt(marksText);
            if (marks < 0 || marks > 100) {
                JOptionPane.showMessageDialog(this, "Please Enter Valid Marks (0-100).", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Marks must be numeric.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Student s = new Student(selectedStudentId, rollNo, name, course, marks);
        if (dbHandler.updateStudent(s)) {
            JOptionPane.showMessageDialog(this, "Record Updated Successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadStudentData();
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Database Error!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteStudentAction() {
        if (selectedStudentId == -1) {
            JOptionPane.showMessageDialog(this, "No Student Selected", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this record?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            if (dbHandler.deleteStudent(selectedStudentId)) {
                JOptionPane.showMessageDialog(this, "Record Deleted Successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadStudentData();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Database Error!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearFields() {
        txtName.setText("");
        txtRollNo.setText("");
        txtCourse.setText("");
        txtMarks.setText("");
        selectedStudentId = -1;
        
        // Re-enable Roll Number field for fresh additions
        txtRollNo.setEditable(true);
        txtRollNo.setBackground(Color.WHITE);
        
        tblStudents.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudentUI ui = new StudentUI();
            ui.setVisible(true);
        });
    }
}
