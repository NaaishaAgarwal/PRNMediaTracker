package gui;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import model.Media;
import service.Library;

/** Displays and searches sorted completed media. */
public final class LibraryView extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient Library library;
    private final JTextField query = new JTextField(15);
    private final JComboBox<String> sort = new JComboBox<>(
        new String[] {"Title", "Genre", "Year", "Status", "Type", "Rating"});
    private final JTextArea results = new JTextArea();

    /**
     * Creates the completed media view.
     * @param library the shared library
     */
    public LibraryView(Library library) {
        super(new BorderLayout());
        this.library = library;
        JPanel controls = new JPanel();
        JButton search = new JButton("Search");
        controls.add(new JLabel("Title contains:"));
        controls.add(query);
        controls.add(search);
        controls.add(new JLabel("Sort by:"));
        controls.add(sort);
        add(controls, BorderLayout.NORTH);
        results.setEditable(false);
        add(new JScrollPane(results), BorderLayout.CENTER);
        search.addActionListener(event -> refresh());
        query.addActionListener(event -> refresh());
        sort.addActionListener(event -> refresh());
        refresh();
    }

    /** Refreshes the sorted results using the current title search. */
    public void refresh() {
        List<Media> sorted;
        switch (sort.getSelectedIndex()) {
            case 1: sorted = library.sortByGenre(); break;
            case 2: sorted = library.sortByYear(); break;
            case 3: sorted = library.sortByStatus(); break;
            case 4: sorted = library.sortByType(); break;
            case 5: sorted = library.sortByRating(); break;
            default: sorted = library.sortByTitle(); break;
        }
        sorted.retainAll(library.searchTitles(query.getText()));
        StringBuilder text = new StringBuilder();
        for (Media item : sorted) {
            text.append(item.displaySummary()).append("\n\n");
        }
        results.setText(text.length() == 0 ? "No completed media found." : text.toString());
        results.setCaretPosition(0);
    }
}
