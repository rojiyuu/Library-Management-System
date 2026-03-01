import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PublicLibraryBookTracker extends JFrame {

    // Define a Book class that is Serializable for file storage
    static class Book implements Serializable {
        String title;
        String author;
        String category;
        int year;

        // Constructor for a new book
        public Book(String title, String author, String category, int year) {
            this.title = title;
            this.author = author;
            this.category = category;
            this.year = year;
        }

        // Override toString to display in JComboBoxs
        @Override
        public String toString() {
            return String.format("Title: %s, Author: %s, Category: %s, Year: %s",
                    title, author, category, year);
        }
    }

    // Data struct for books: now stores Book objects
    static ArrayList<Book> booksData = new ArrayList<>();
    // Data struct for issued books: [bookTitle, bookAuthor, studentName, borrowDate, returnDate]
    static ArrayList<String[]> issuedBooksData = new ArrayList<>();
    // Date format for consistent date display (YYYY-MM-DD)
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-DD");
    // File paths for data persistence (using .dat for serialized objects, now with absolute path)
    private static final String BASE_PATH = "C:/Users/Roji Yu/eclipse-workspace/FinalsPT/";
    private static final String BOOKS_FILE = BASE_PATH + "books.dat";
    private static final String ISSUED_BOOKS_FILE = BASE_PATH + "issued_books.dat";
    // Main panel with CardLayout for switching views
    private JPanel cardPanel;
    private CardLayout cardLayout;
    // UI Components for various menus and displays
    private JPanel mainMenuPanel, librarianMenuPanel, studentMenuPanel;
    // Dedicated display components for Librarian Menu
    private JTextArea librarianBookDisplayArea;
    private JScrollPane librarianScrollPane;
    // Dedicated display components for Student Menu
    private JTextArea studentBookDisplayArea;
    private JScrollPane studentScrollPane;

    public PublicLibraryBookTracker() {
        // Set up the main JFrame properties
        setTitle("Public Library Book System");
        setSize(1000, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Initialize CardLayout and main panel
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // Load data when the application starts
        loadData();
        // Initialize and add menu panels AFTER loading data
        setupMainMenu();
        setupLibrarianMenu();
        setupStudentMenu();
        cardPanel.add(mainMenuPanel, "MainMenu");
        cardPanel.add(librarianMenuPanel, "LibrarianMenu");
        cardPanel.add(studentMenuPanel, "StudentMenu");

        add(cardPanel);

        // Show the main menu initially
        cardLayout.show(cardPanel, "MainMenu");
        // Add a WindowListener to save data when the window is closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveData();
                System.out.println("Data saved successfully on window close.");
            }

        });
    }

    /**
     * Saves the current booksData (ArrayList<Book>) and issuedBooksData (ArrayList<String[]>) to files using serialization.
     */
    private void saveData() {
        // Ensure the base directory exists for absolute paths
        File baseDir = new File(BASE_PATH);
        if (!baseDir.exists()) {
            baseDir.mkdirs();
        }

        // Save books data
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(BOOKS_FILE))) {
            oos.writeObject(booksData);
        } catch (IOException e) {
            System.err.println("Error saving books data: " + e.getMessage());
        }

        // Save issued books data
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ISSUED_BOOKS_FILE))) {
            oos.writeObject(issuedBooksData);
        } catch (IOException e) {
            System.err.println("Error saving issued books data: " + e.getMessage());
        }
    }

    
    
    //Loads booksData and issuedBooksData from files using deserialization.
    @SuppressWarnings("unchecked") // Suppress unchecked cast warnings for deserialization
    private void loadData() {
        // Load books data
        File booksFile = new File(BOOKS_FILE);
        if (booksFile.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(booksFile))) {
                booksData = (ArrayList<Book>) ois.readObject();
            } catch (FileNotFoundException e) {
                System.err.println("Books file not found during load (first run?): " + e.getMessage());
                booksData = new ArrayList<>();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error loading books data: " + e.getMessage());
                booksData = new ArrayList<>();
            }
        } else {
            booksData = new ArrayList<>();
        }

        // Load issued books data 
        File issuedBooksFile = new File(ISSUED_BOOKS_FILE);
        if (issuedBooksFile.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(issuedBooksFile))) {
                issuedBooksData = (ArrayList<String[]>) ois.readObject();
            } catch (FileNotFoundException e) {
                System.err.println("Issued books file not found during load (first run?): " + e.getMessage());
                issuedBooksData = new ArrayList<>();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error loading issued books data: " + e.getMessage());
                issuedBooksData = new ArrayList<>();
            }
        } else {
            issuedBooksData = new ArrayList<>();
        }
    }

  
    private void setupMainMenu() {
        mainMenuPanel = new JPanel(new GridBagLayout());
        mainMenuPanel.setBackground(new Color(240, 248, 255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        JLabel welcomeLabel = new JLabel("Welcome to the Library System", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Inter", Font.BOLD, 36));
        welcomeLabel.setForeground(new Color(60, 179, 113));
        gbc.gridy = 0;
        mainMenuPanel.add(welcomeLabel, gbc);

        JButton librarianButton = createStyledButton("Librarian");
        librarianButton.addActionListener(e -> {
            cardLayout.show(cardPanel, "LibrarianMenu");
            viewAllBooks(); 
            cardPanel.revalidate();
            cardPanel.repaint();
            this.revalidate();
            this.repaint();
        });
        gbc.gridy = 1;
        mainMenuPanel.add(librarianButton, gbc);

        JButton studentButton = createStyledButton("Student");
        studentButton.addActionListener(e -> {
            cardLayout.show(cardPanel, "StudentMenu");
            viewAvailableBooks(); 
            cardPanel.revalidate();
            cardPanel.repaint();
            this.revalidate();
            this.repaint();
        });
        gbc.gridy = 2;
        mainMenuPanel.add(studentButton, gbc);

        JButton exitButton = createStyledButton("Exit");
        exitButton.addActionListener(e -> {
            saveData();
            System.out.println("Data saved explicitly by Exit button.");
            System.exit(0);
        });
        gbc.gridy = 3;
        mainMenuPanel.add(exitButton, gbc);
    }

    
      //Sets the librarian menu panel with options for managing books.
     
    private void setupLibrarianMenu() {
        librarianMenuPanel = new JPanel(new BorderLayout(20, 20));
        librarianMenuPanel.setBackground(new Color(240, 255, 240));
        librarianMenuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Librarian Menu", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Inter", Font.BOLD, 32));
        titleLabel.setForeground(new Color(46, 139, 87));
        librarianMenuPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(0, 1, 15, 15));
        buttonPanel.setBackground(new Color(240, 255, 240));
        buttonPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(46, 139, 87), 2),
                "Book Management",
                0, 0,
                new Font("Inter", Font.BOLD, 16),
                new Color(46, 139, 87)

        ));

        JButton addBookBtn = createStyledButton("Add a Book");
        addBookBtn.addActionListener(e -> addBook());
        buttonPanel.add(addBookBtn);

        JButton updateBookBtn = createStyledButton("Update Book");
        updateBookBtn.addActionListener(e -> updateBook());
        buttonPanel.add(updateBookBtn);
        JButton deleteBookBtn = createStyledButton("Delete Book");
        deleteBookBtn.addActionListener(e -> deleteBook());
        buttonPanel.add(deleteBookBtn);

        JButton viewBooksBtn = createStyledButton("View All Books");
        viewBooksBtn.addActionListener(e -> viewAllBooks());
        buttonPanel.add(viewBooksBtn);
        JButton viewIssuedBooksBtn = createStyledButton("View Issued Books");
        viewIssuedBooksBtn.addActionListener(e -> viewIssuedBooks());
        buttonPanel.add(viewIssuedBooksBtn);

        JButton backBtn = createStyledButton("Back to Main Menu");
        backBtn.addActionListener(e -> {
            cardLayout.show(cardPanel, "MainMenu");
            cardPanel.revalidate();
            cardPanel.repaint();
            this.revalidate();
            this.repaint();
        });
        buttonPanel.add(backBtn);

        librarianMenuPanel.add(buttonPanel, BorderLayout.WEST);

        // Main content panel for the center and right
        JPanel contentPanel = new JPanel(new GridLayout(1, 1, 20, 20));
        contentPanel.setBackground(new Color(240, 255, 240));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        //  Added JTextArea with default dimensions
        librarianBookDisplayArea = new JTextArea(20, 80);
        librarianBookDisplayArea.setEditable(false);
        librarianBookDisplayArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        librarianBookDisplayArea.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        librarianBookDisplayArea.setBackground(new Color(255, 255, 240));
        librarianScrollPane = new JScrollPane(librarianBookDisplayArea);
        librarianScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(46, 139, 87), 2),
                "Book List",
                0, 0,
                new Font("Inter", Font.BOLD, 16),
                new Color(46, 139, 87)

        ));
        contentPanel.add(librarianScrollPane);

        librarianMenuPanel.add(contentPanel, BorderLayout.CENTER);
    }

    
      //Sets the student menu panel with options for viewing and issuing books.
     
    private void setupStudentMenu() {
        studentMenuPanel = new JPanel(new BorderLayout(20, 20));
        studentMenuPanel.setBackground(new Color(255, 240, 245));
        studentMenuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Student Menu", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Inter", Font.BOLD, 32));
        titleLabel.setForeground(new Color(139, 69, 19));
        studentMenuPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 15, 15));
        buttonPanel.setBackground(new Color(255, 240, 245));
        buttonPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(139, 69, 19), 2),
                "Student Actions",
                0, 0,
                new Font("Inter", Font.BOLD, 16),
                new Color(139, 69, 19)

        ));

        JButton viewAvailableBtn = createStyledButton("View Available Books");
        viewAvailableBtn.addActionListener(e -> viewAvailableBooks());
        buttonPanel.add(viewAvailableBtn);

        JButton issueBookBtn = createStyledButton("Issue a Book");
        issueBookBtn.addActionListener(e -> issueBook());
        buttonPanel.add(issueBookBtn);

        JButton backBtn = createStyledButton("Back to Main Menu");
        backBtn.addActionListener(e -> {
            cardLayout.show(cardPanel, "MainMenu");
            cardPanel.revalidate();
            cardPanel.repaint();
            this.revalidate();
            this.repaint();
        });
        buttonPanel.add(backBtn);

        studentMenuPanel.add(buttonPanel, BorderLayout.WEST);

        // Main content panel for the center and right in student menu
        JPanel contentPanel = new JPanel(new GridLayout(1, 1, 20, 20));
        contentPanel.setBackground(new Color(255, 240, 245));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        // JText Area design
        studentBookDisplayArea = new JTextArea(20, 80);
        studentBookDisplayArea.setEditable(false);
        studentBookDisplayArea.setFont(new Font("Monospaced", Font.PLAIN, 14)); // font size and style
        studentBookDisplayArea.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1)); // light gray line border
        studentBookDisplayArea.setBackground(new Color(255, 255, 240));
        studentScrollPane = new JScrollPane(studentBookDisplayArea);
        studentScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(139, 69, 19), 2),
                "Available Books",
                0, 0,
                new Font("Inter", Font.BOLD, 16),
                new Color(139, 69, 19)

        ));
        contentPanel.add(studentScrollPane);

        studentMenuPanel.add(contentPanel, BorderLayout.CENTER);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Inter", Font.BOLD, 18));
        button.setBackground(new Color(100, 149, 237));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 105, 225), 2),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setRolloverEnabled(true);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(65, 105, 225));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(100, 149, 237));
            }

        });
        return button;
    }

    private String formatBookData(Book book) {
        if (book == null) return "Invalid Book Data";
        return String.format("Title: %s, Author: %s, Category: %s, Year: %s",
                book.title, book.author, book.category, book.year);
    }
    private String formatIssuedRecord(String[] record) {
        if (record == null || record.length < 5) return "Invalid Issued Record Data";
        return String.format("Book: '%s' (by %s), Issued to: %s, Borrowed: %s, Due: %s",
                record[0], record[1], record[2], record[3], record[4]);
        //return Formatted String for display.

    }

 
     // Checks if a book (by title) is currently issued.
    private boolean isBookIssued(String bookTitle) {
        for (String[] issuedRecord : issuedBooksData) {
            if (issuedRecord[0].equalsIgnoreCase(bookTitle)) {
                return true;
            }
        }
        return false;
    }

    //Custom Dialogs for Input and Selections
    private String[] showBookInputDialog(String dialogTitle, Book initialBook) {
        JDialog dialog = new JDialog(this, dialogTitle, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(450, 300);
        dialog.setLocationRelativeTo(this);

        JTextField titleField = new JTextField(initialBook != null ? initialBook.title : "", 25);
        JTextField authorField = new JTextField(initialBook != null ? initialBook.author : "", 25);
        JTextField categoryField = new JTextField(initialBook != null ? initialBook.category : "", 25);
        JTextField yearField = new JTextField(initialBook != null ? String.valueOf(initialBook.year) : "", 5);
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        inputPanel.add(new JLabel("Book Title:"));
        inputPanel.add(titleField);
        inputPanel.add(new JLabel("Author Name:"));
        inputPanel.add(authorField);
        inputPanel.add(new JLabel("Category:"));
        inputPanel.add(categoryField);
        inputPanel.add(new JLabel("Publication Year:"));
        inputPanel.add(yearField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okButton = createStyledButton("OK");
        JButton cancelButton = createStyledButton("Cancel");

        final String[][] resultData = {null};
        okButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String category = categoryField.getText().trim();
            String yearText = yearField.getText().trim();

            if (title.isEmpty() || author.isEmpty() || category.isEmpty() || yearText.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields must be filled out.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!yearText.matches("\\d+")) { // Check if yearText contains only digits
                JOptionPane.showMessageDialog(dialog, "Publication Year must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int publicationYear = Integer.parseInt(yearText);
            if (publicationYear <= 0 || publicationYear > LocalDate.now().getYear() + 1) {
                JOptionPane.showMessageDialog(dialog, "Invalid publication year (e.g., must be > 0 and not in future).", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            resultData[0] = new String[]{title, author, category, String.valueOf(publicationYear)};
            dialog.dispose();
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        dialog.add(inputPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
        return resultData[0];
    }

    
    private String[] showIssueBookDialog(String bookTitle) {
        JDialog dialog = new JDialog(this, "Issue Book: " + bookTitle, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(450, 280);
        dialog.setLocationRelativeTo(this);

        JTextField studentNameField = new JTextField(25);
        JTextField borrowDateField = new JTextField(LocalDate.now().format(DATE_FORMATTER), 15);
        JTextField returnDateField = new JTextField(LocalDate.now().plusWeeks(2).format(DATE_FORMATTER), 15);

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        inputPanel.add(new JLabel("Student Name:"));
        inputPanel.add(studentNameField);
        inputPanel.add(new JLabel("Borrow Date (YYYY-MM-DD):"));
        inputPanel.add(borrowDateField);
        inputPanel.add(new JLabel("Return Date (YYYY-MM-DD):"));
        inputPanel.add(returnDateField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okButton = createStyledButton("Issue");
        JButton cancelButton = createStyledButton("Cancel");

        final String[][] resultData = {null};
        okButton.addActionListener(e -> {
            String studentName = studentNameField.getText().trim();
            String borrowDateStr = borrowDateField.getText().trim();
            String returnDateStr = returnDateField.getText().trim();

            if (studentName.isEmpty() || borrowDateStr.isEmpty() || returnDateStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields must be filled out.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            //  try-catch for DateTimeParseException for date parsing
            try {
                LocalDate borrowDate = LocalDate.parse(borrowDateStr, DATE_FORMATTER);
                LocalDate returnDate = LocalDate.parse(returnDateStr, DATE_FORMATTER);

                if (returnDate.isBefore(borrowDate)) {
                    JOptionPane.showMessageDialog(dialog, "Return date cannot be before borrow date.", "Date Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                resultData[0] = new String[]{studentName, borrowDate.format(DATE_FORMATTER), returnDate.format(DATE_FORMATTER)};
                dialog.dispose();
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid date format. Please use YYYY-MM-DD.", "Date Format Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        dialog.add(inputPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
        return resultData[0];
    }

   
    private boolean showConfirmationDialog(String message, String title) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 180);
        dialog.setLocationRelativeTo(this);

        JLabel messageLabel = new JLabel(message, SwingConstants.CENTER);
        messageLabel.setFont(new Font("Inter", Font.PLAIN, 16));
        dialog.add(messageLabel, BorderLayout.CENTER);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton yesButton = createStyledButton("Yes");
        JButton noButton = createStyledButton("No");

        final boolean[] result = {false};
        yesButton.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });
        noButton.addActionListener(e -> {
            result[0] = false;
            dialog.dispose();
        });
        buttonPanel.add(yesButton);
        buttonPanel.add(noButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);

        return result[0]; // return true if the user clicks "Yes", false if not.

    }
    private String showSearchDialog(String dialogTitle, String prompt) {
        JDialog dialog = new JDialog(this, dialogTitle, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);

        JTextField searchField = new JTextField(20);
        searchField.setPreferredSize(new Dimension(250, 30));

        String[] filterOptions = {"Title"};
        JComboBox<String> filterComboBox = new JComboBox<>(filterOptions);
        filterComboBox.setPreferredSize(new Dimension(100, 30));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel(prompt), gbc);
        gbc.gridx = 1;
        gbc.gridy = 0;
        inputPanel.add(searchField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        inputPanel.add(new JLabel("Filter by:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 1;
        inputPanel.add(filterComboBox, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton searchButton = createStyledButton("Search");
        JButton cancelButton = createStyledButton("Cancel");

        final String[] result = {null};
        searchButton.addActionListener(e -> {
            result[0] = searchField.getText().trim();
            dialog.dispose();
        });
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(searchButton);
        buttonPanel.add(cancelButton);

        dialog.add(inputPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
        return result[0]; //returns the entered search string, or null if cancelled.
    }

 
    private String showSelectionDialog(String dialogTitle, String message, String[] options) {

    	JDialog dialog = new JDialog(this, dialogTitle, true); // Title of the dialog
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 250);
        dialog.setLocationRelativeTo(this);

        JLabel messageLabel = new JLabel(message, SwingConstants.CENTER);
        messageLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JComboBox<String> comboBox = new JComboBox<>(options);
        comboBox.setPreferredSize(new Dimension(400, 30));

        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        selectionPanel.add(messageLabel);
        selectionPanel.add(comboBox);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton selectButton = createStyledButton("Select");
        JButton cancelButton = createStyledButton("Cancel");

        final String[] result = {null};
        selectButton.addActionListener(e -> {
            result[0] = (String) comboBox.getSelectedItem();
            dialog.dispose();
        });
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(selectButton);
        buttonPanel.add(cancelButton);

        dialog.add(selectionPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
        return result[0]; //  returns the selected string, or null if canceled.
    }

 
    private boolean showIntegratedUpdateBookDialog() {
        JDialog dialog = new JDialog(this, "Update Book Details", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(550, 400);
        dialog.setLocationRelativeTo(this);

        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        selectionPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        selectionPanel.add(new JLabel("Select a book to update:"));

        String[] bookOptions = booksData.stream()
                .map(this::formatBookData)
                .toArray(String[]::new);
        JComboBox<String> bookComboBox = new JComboBox<>(bookOptions);
        bookComboBox.setPreferredSize(new Dimension(300, 30));
        selectionPanel.add(bookComboBox);

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JTextField newTitleField = new JTextField(25);
        JTextField newAuthorField = new JTextField(25);
        JTextField newCategoryField = new JTextField(25);
        JTextField newYearField = new JTextField(5);

        inputPanel.add(new JLabel("New Title (leave blank to keep current):"));
        inputPanel.add(newTitleField);
        inputPanel.add(new JLabel("New Author (leave blank to keep current):"));
        inputPanel.add(newAuthorField);
        inputPanel.add(new JLabel("New Category (leave blank to keep current):"));
        inputPanel.add(newCategoryField);
        inputPanel.add(new JLabel("New Publication Year (leave blank to keep current):"));
        inputPanel.add(newYearField);
        bookComboBox.addActionListener(e -> {
            int selectedIndex = bookComboBox.getSelectedIndex();
            if (selectedIndex != -1) {
                Book selectedBook = booksData.get(selectedIndex);
                newTitleField.setText(selectedBook.title);
                newAuthorField.setText(selectedBook.author);
                newCategoryField.setText(selectedBook.category);
                newYearField.setText(String.valueOf(selectedBook.year));
            } else {
                newTitleField.setText("");
                newAuthorField.setText("");
                newCategoryField.setText("");
                newYearField.setText("");
            }
        });
        if (!booksData.isEmpty()) {
            bookComboBox.setSelectedIndex(0);
            Book firstBook = booksData.get(0);
            newTitleField.setText(firstBook.title);
            newAuthorField.setText(firstBook.author);
            newCategoryField.setText(firstBook.category);
            newYearField.setText(String.valueOf(firstBook.year));
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okButton = createStyledButton("OK");
        JButton cancelButton = createStyledButton("Cancel");

        final boolean[] updatedSuccessfully = {false};
        okButton.addActionListener(e -> {
            int selectedIndex = bookComboBox.getSelectedIndex();
            if (selectedIndex == -1) {
                JOptionPane.showMessageDialog(dialog, "Please select a book to update.", "Selection Error", JOptionPane.ERROR_MESSAGE);
                return; //  returns true if a book was successfully updated if not false.

            }

            Book bookToUpdate = booksData.get(selectedIndex);
            String oldTitle = bookToUpdate.title;

            String newTitle = newTitleField.getText().trim();
            String newAuthor = newAuthorField.getText().trim();
            String newCategory = newCategoryField.getText().trim();
            String newYearText = newYearField.getText().trim();

            if (!newTitle.isEmpty()) bookToUpdate.title = newTitle;
            if (!newAuthor.isEmpty()) bookToUpdate.author = newAuthor;
            if (!newCategory.isEmpty()) bookToUpdate.category = newCategory;

            if (!newYearText.isEmpty()) {
                // Replacing try-catch with if-else for NumberFormatException
                if (!newYearText.matches("\\d+")) {
                    JOptionPane.showMessageDialog(dialog, "New Publication Year must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                int newPublicationYear = Integer.parseInt(newYearText);
                if (newPublicationYear <= 0 || newPublicationYear > LocalDate.now().getYear() + 1) {
                    JOptionPane.showMessageDialog(dialog, "Invalid publication year (e.g., must be > 0 and not in future).", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                bookToUpdate.year = newPublicationYear;
            }

            // Update issued records if the title of the book has changed
            if (!oldTitle.equalsIgnoreCase(bookToUpdate.title)) {
                for (String[] record : issuedBooksData) {
                    if (record[0].equalsIgnoreCase(oldTitle)) {
                        record[0] = bookToUpdate.title;
                        record[1] = bookToUpdate.author;
                    }
                }
            }
            updatedSuccessfully[0] = true;
            dialog.dispose();
        });
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        dialog.add(selectionPanel, BorderLayout.NORTH);
        dialog.add(inputPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
        return updatedSuccessfully[0];
    }

    
     
    private String showIntegratedDeleteBookDialog() {
        //This dialog allows users selecting a book from a dropdown and then confirming the deletion.
        JDialog dialog = new JDialog(this, "Delete Book", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(500, 200);
        dialog.setLocationRelativeTo(this);

        //Displays a custom dialog for deleting a book.
        JPanel contentPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        JLabel messageLabel = new JLabel("Select a book to delete:");
        contentPanel.add(messageLabel);
        String[] bookOptions = booksData.stream()
                .map(this::formatBookData)
                .toArray(String[]::new);
        JComboBox<String> bookComboBox = new JComboBox<>(bookOptions);
        bookComboBox.setPreferredSize(new Dimension(300, 30));
        contentPanel.add(bookComboBox);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okButton = createStyledButton("OK");
        JButton cancelButton = createStyledButton("Cancel");

        final String[] selectedBookString = {null};
        okButton.addActionListener(e -> {
            if (bookComboBox.getSelectedItem() != null) {
                selectedBookString[0] = (String) bookComboBox.getSelectedItem();
            }
            dialog.dispose();
        });
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        dialog.add(contentPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
        return selectedBookString[0];     // returns The selected string, or null if cancelled.

    }

    

    
     //Prompts the user for book details (title, author, category, publication year).
     // adds a new book entry to the library's collection.

    // Library Functions
    private void addBook() {
        String[] bookDetails = showBookInputDialog("Add New Book", null);
        if (bookDetails != null) {
            String title = bookDetails[0];
            String author = bookDetails[1];
            String category = bookDetails[2];
            int year = Integer.parseInt(bookDetails[3]);

            boolean exists = booksData.stream().anyMatch(b -> b.title.equalsIgnoreCase(title));
            if (exists) {
                JOptionPane.showMessageDialog(this, "A book with this title already exists.", "Duplicate Book", JOptionPane.WARNING_MESSAGE);
                return;
            }

            booksData.add(new Book(title, author, category, year));
            saveData();
            JOptionPane.showMessageDialog(this, "Book added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            viewAllBooks();
        }
    }

    // Prompts the user to select an existing book and then update its details.
     
    private void updateBook() {
        if (booksData.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No books to update.", "No Books", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        boolean updated = showIntegratedUpdateBookDialog();
        if (updated) {
            saveData();
            JOptionPane.showMessageDialog(this, "Book updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            viewAllBooks();
        }
    }

    //// Opens a Prompts the user to select a book to delete and removes it from the collection.
    /// Also removes any associated issued book records.
    
    private void deleteBook() {
        if (booksData.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No books to delete.", "No Books", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String selectedBookString = showIntegratedDeleteBookDialog();
        if (selectedBookString == null) {
            return;
        }

        Book bookToDelete = null;
        for (Book b : booksData) {
            if (formatBookData(b).equals(selectedBookString)) {
                bookToDelete = b;
                break;
            }
        }

        if (bookToDelete != null) {
            if (showConfirmationDialog("Are you sure you want to delete '" + bookToDelete.title + "'? This will also remove any issued records for this book.", "Confirm Delete")) {
                booksData.remove(bookToDelete);
                // Fix for lambda error: Capture bookToDelete.title in a final variable
                final String titleToDelete = bookToDelete.title;
                issuedBooksData.removeIf(record -> record[0].equalsIgnoreCase(titleToDelete));
                saveData();
                JOptionPane.showMessageDialog(this, "Book and its issued records deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                viewAllBooks();
            }
        }
    }

    /**
     * Displays all books currently in the library's collection in the text area.
     */
    private void viewAllBooks() {
        StringBuilder sb = new StringBuilder();
        if (booksData.isEmpty()) {
            sb.append("No books in the library.");
        } else {
            sb.append("All Books:\n");
            sb.append("---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n");
            sb.append(String.format("%-50s %-30s %-20s %-10s %-15s\n", "Title", "Author", "Category", "Year", "Availability"));
            sb.append("---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n");
            booksData.sort((b1, b2) -> b1.title.compareToIgnoreCase(b2.title));
            for (Book book : booksData) {
                String availability = isBookIssued(book.title) ?
                        "Issued" : "Available";
                sb.append(String.format("%-50s %-30s %-20s %-10s %-15s\n",
                        book.title, book.author, book.category, book.year, availability));
            }
            sb.append("---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n");
        }
        librarianBookDisplayArea.setText(sb.toString());
        librarianBookDisplayArea.setCaretPosition(0);
        librarianBookDisplayArea.revalidate();
        librarianBookDisplayArea.repaint();
        librarianScrollPane.revalidate();
        librarianScrollPane.repaint();
    }

    /**
     * Displays all currently issued books in the text area.
     */
    private void viewIssuedBooks() {
        StringBuilder sb = new StringBuilder();
        if (issuedBooksData.isEmpty()) {
            sb.append("No books currently issued.");
        } else {
            sb.append("Issued Books:\n");
            sb.append("---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n");
            sb.append(String.format("%-50s %-30s %-30s %-15s %-15s\n", "Book Title", "Author", "Issued To", "Borrow Date", "Return Date"));
            sb.append("---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n");
            for (String[] record : issuedBooksData) {
                sb.append(String.format("%-50s %-30s %-30s %-15s %-15s\n",
                        record[0], record[1], record[2], record[3], record[4]));
            }
            sb.append("---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n");
        }
        librarianBookDisplayArea.setText(sb.toString());
        librarianBookDisplayArea.setCaretPosition(0);
        librarianBookDisplayArea.revalidate();
        librarianBookDisplayArea.repaint();
        librarianScrollPane.revalidate();
        librarianScrollPane.repaint();
    }


    // --- Student Actions ---

    /**
     * Displays only available books (not currently issued) in the text area for students.
     */
    private void viewAvailableBooks() {
        StringBuilder sb = new StringBuilder();
        List<Book> availableBooks = booksData.stream()
                .filter(book -> !isBookIssued(book.title))
                .collect(Collectors.toList());
        if (availableBooks.isEmpty()) {
            sb.append("No books currently available for borrowing.");
        } else {
            sb.append("Available Books:\n");
            sb.append("---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n");
            sb.append(String.format("%-50s %-30s %-20s %-10s\n", "Title", "Author", "Category", "Year"));
            sb.append("---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n");
            availableBooks.sort((b1, b2) -> b1.title.compareToIgnoreCase(b2.title));
            for (Book book : availableBooks) {
                sb.append(String.format("%-50s %-30s %-20s %-10s\n",
                        book.title, book.author, book.category, book.year));
            }
            sb.append("---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n");
        }
        studentBookDisplayArea.setText(sb.toString());
        studentBookDisplayArea.setCaretPosition(0);
        studentBookDisplayArea.revalidate();
        studentBookDisplayArea.repaint();
        studentScrollPane.revalidate();
        studentScrollPane.repaint();
    }


    /**
     * Allows a student to issue an available book.
     */
    private void issueBook() {
        List<Book> availableBooks = booksData.stream()
                .filter(book -> !isBookIssued(book.title))
                .collect(Collectors.toList());
        if (availableBooks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No books currently available to issue.", "No Books Available", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] bookOptions = availableBooks.stream()
                .map(this::formatBookData)
                .toArray(String[]::new);
        String selectedBookString = showSelectionDialog("Issue a Book", "Select a book to issue:", bookOptions);
        if (selectedBookString == null) {
            return;
        }

        Book bookToIssueData = null;
        for (Book b : availableBooks) {
            if (formatBookData(b).equals(selectedBookString)) {
                bookToIssueData = b;
                break;
            }
        }

        if (bookToIssueData != null) {
            String[] studentDetails = showIssueBookDialog(bookToIssueData.title);
            if (studentDetails != null) {
                String[] newIssuedRecord = {
                        bookToIssueData.title,
                        bookToIssueData.author,
                        studentDetails[0],
                        studentDetails[1],
                        studentDetails[2]
                };
                issuedBooksData.add(newIssuedRecord);
                saveData();
                JOptionPane.showMessageDialog(this, "Book issued successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                viewAvailableBooks();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new PublicLibraryBookTracker().setVisible(true);
        });
    }
}