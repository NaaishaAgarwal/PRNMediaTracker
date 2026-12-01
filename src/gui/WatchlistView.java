package gui;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import model.Media;
import service.Library;

/** Displays the next item in the combined planned stack. */
public final class WatchlistView extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient Library library;
    private final JTextArea next = new JTextArea();
    private final JLabel message = new JLabel(" ");
    private final JButton finish = new JButton("Mark completed");
    private final JButton remove = new JButton("Remove next");

    /**
     * Creates the planned media view.
     * @param library the shared library
     * @param onChange refreshes the application after a change
     */
    public WatchlistView(Library library, Runnable onChange) {
        super(new BorderLayout());
        this.library = library;
        add(new JLabel("Next planned item (most recently added):"), BorderLayout.NORTH);
        next.setEditable(false);
        add(new JScrollPane(next), BorderLayout.CENTER);
        JPanel controls = new JPanel();
        controls.add(finish);
        controls.add(remove);
        controls.add(message);
        add(controls, BorderLayout.SOUTH);
        finish.addActionListener(event -> {
            Media completed = library.finishFirstToConsume();
            onChange.run();
            message.setText(completed == null ? "Already in completed media." : "Completed.");
        });
        remove.addActionListener(event -> {
            library.popToConsume();
            onChange.run();
            message.setText("Removed.");
        });
        refresh();
    }

    /** Refreshes the next planned item and available actions. */
    public void refresh() {
        Media item = library.peekToConsume();
        next.setText(item == null ? "No planned media." : item.displaySummary());
        next.setCaretPosition(0);
        finish.setEnabled(item != null);
        remove.setEnabled(item != null);
        message.setText(" ");
    }
}
