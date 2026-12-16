package common;

import task1.Lab1Panel;
import task2.Lab2Panel;
import task3.Lab3Panel;
import task4.Lab4Panel;

import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;

public class MainFrame extends JFrame {
    public MainFrame() {
        super("Курсовая работа");

        DefaultListModel<Task> tasks = new DefaultListModel<>();
        tasks.addElement(new Task("1. Перемещение героя", "lab1"));
        tasks.addElement(new Task("2. Аннотации и рефлексия", "lab2"));
        tasks.addElement(new Task("3. Переводчик", "lab3"));
        tasks.addElement(new Task("4. Stream API", "lab4"));

        JList<Task> list = new JList<>(tasks);
        list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellHeight(36);

        JScrollPane listScroll = new JScrollPane(list);
        listScroll.setBorder(new TitledBorder("Задания"));
        listScroll.setPreferredSize(new Dimension(260, 0));

        CardLayout cards = new CardLayout();
        JPanel cardPanel = new JPanel(cards);
        cardPanel.setBorder(new EmptyBorder(0, 8, 0, 0));
        cardPanel.add(new Lab1Panel(), "lab1");
        cardPanel.add(new Lab2Panel(), "lab2");
        cardPanel.add(new Lab3Panel(), "lab3");
        cardPanel.add(new Lab4Panel(), "lab4");

        list.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && list.getSelectedValue() != null) {
                cards.show(cardPanel, list.getSelectedValue().card());
            }
        });
        list.setSelectedIndex(0);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScroll, cardPanel);
        split.setDividerLocation(260);
        split.setResizeWeight(0);

        JLabel title = new JLabel("Приложения для заданий 1-4");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setBorder(new EmptyBorder(4, 4, 8, 4));

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        root.add(title, BorderLayout.NORTH);
        root.add(split, BorderLayout.CENTER);

        setContentPane(root);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(860, 560));
        setSize(1040, 720);
        setLocationRelativeTo(null);
    }

    private record Task(String title, String card) {
        @Override
        public String toString() {
            return title;
        }
    }
}
