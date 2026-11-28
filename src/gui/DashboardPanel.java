package gui;

import gui.Theme.GlassCardPanel;
import gui.Theme.GradientPillButton;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

// The dashboard provides the welcome message and navigation required by the lab.
public class DashboardPanel extends JPanel {
    private final MainFrame mainFrame;

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        GlassCardPanel welcome = new GlassCardPanel(24);
        welcome.setLayout(new BorderLayout(0, 8));
        welcome.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel heading = new JLabel("Welcome, Administrator!");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 19));
        heading.setForeground(Theme.TEXT_PRIMARY);
        JLabel description = new JLabel("Manage employees, salaries and departments.");
        description.setForeground(Theme.TEXT_MUTED);
        welcome.add(heading, BorderLayout.NORTH);
        welcome.add(description, BorderLayout.CENTER);
        add(welcome, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 2, 12, 0));
        cards.setOpaque(false);
        cards.add(createNavigationCard("Employees", "Add, view, update, delete and search employees.",
                MainFrame.CARD_EMPLOYEES));
        cards.add(createNavigationCard("Departments", "View departments and add or delete them.",
                MainFrame.CARD_DEPARTMENTS));
        add(cards, BorderLayout.CENTER);
    }

    private GlassCardPanel createNavigationCard(String title, String description, String destination) {
        GlassCardPanel card = new GlassCardPanel(24);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        JPanel text = new JPanel(new BorderLayout(0, 10));
        text.setOpaque(false);
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(Theme.TEXT_PRIMARY);
        JLabel details = new JLabel("<html>" + description + "</html>");
        details.setForeground(Theme.TEXT_MUTED);
        text.add(heading, BorderLayout.NORTH);
        text.add(details, BorderLayout.CENTER);
        card.add(text, BorderLayout.NORTH);
        GradientPillButton open = new GradientPillButton("Open " + title, true);
        open.addActionListener(e -> mainFrame.showCard(destination));
        card.add(open, BorderLayout.SOUTH);
        return card;
    }
}
