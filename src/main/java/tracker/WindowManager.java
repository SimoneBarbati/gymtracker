package tracker;

import com.formdev.flatlaf.intellijthemes.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.event.*;
import java.awt.*;
import java.awt.TrayIcon.MessageType;

import javax.swing.plaf.FontUIResource;

import java.util.ArrayList;

class WindowManager extends JFrame {
  private JPanel centerPanel, homePane, sessionFormPanel, exerciseFormPanel, sessionVisualizerPanel;
  private JTextField dateField = null, durationField = null;
  private JTextArea notesField = null;
  private JComboBox<String> exerciseSelector = null;
  private ArrayList<Esercizio> sessionExercises = null;

  private String currentWindow = "Home";

  public WindowManager() {
    try {
      UIManager.setLookAndFeel(new FlatDarkPurpleIJTheme());
    } catch (Exception e) {
      System.out.print("Failed to Initialize LAF");
      e.printStackTrace();
    }
    FlatDarkPurpleIJTheme.setup();

    setUIFont(new FontUIResource("Fira Code", Font.PLAIN, 18));
    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent we) {
        App.Close();
      }
    });

    CreateHomePanel();
    CreateSessionFormPanel();
    CreateExerciseFormPanel();
    CreateSessionVisualizer();

    setTitle("GymTracker");
    setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
    setLocationRelativeTo(null);
    setPreferredSize(new Dimension(800, 800));

    centerPanel = new JPanel(new GridBagLayout());
    add(centerPanel);

    ChangeWindow("Home");
    setVisible(true);
  }

  public void ChangeWindow(String window) {
    currentWindow = window;
    centerPanel.removeAll();

    if (currentWindow.equals("Home")) {
      centerPanel.add(homePane);
    } else if (currentWindow.equals("FormSessione")) {
      centerPanel.add(sessionFormPanel);
    } else if (currentWindow.equals("VisualizzaSessioni")) {
      centerPanel.add(sessionVisualizerPanel);
    } else if (currentWindow.equals("FormEsercizio")) {
      centerPanel.add(exerciseFormPanel);
    }

    revalidate();

    repaint();

  }

  private void CreateHomePanel() {
    homePane = new JPanel();

    JPanel buttonDisplay = new JPanel(new GridLayout(2, 1));
    buttonDisplay.setPreferredSize(new Dimension(400, 300));
    JPanel bottom = new JPanel(new GridLayout(1, 2));

    JButton newSession = new JButton("Nuova Sessione");
    newSession.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        ChangeWindow("FormSessione");
      }
    });
    JButton viewHistory = new JButton("Visualizza Storico");
    viewHistory.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent aEvent) {
        ChangeWindow("VisualizzaSessioni");
      }
    });

    JButton otherActions = new JButton("Altre Azioni");
    JPopupMenu menu = new JPopupMenu();

    JMenuItem addExercise = new JMenuItem("Aggiungi Esercizio");
    addExercise.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent aEvent) {
        ChangeWindow("FormEsercizio");
      }
    });

    JMenuItem clearDatabase = new JMenuItem("Pulisci Database");
    clearDatabase.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent aEvent) {
        DbManager.ClearDatabase();
        RefreshPanels();
      }
    });

    menu.add(addExercise);
    menu.add(clearDatabase);

    otherActions.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        menu.show(otherActions, 0, otherActions.getHeight());
      }
    });

    buttonDisplay.add(newSession);

    bottom.add(viewHistory);
    bottom.add(otherActions);
    buttonDisplay.add(bottom);

    homePane.add(buttonDisplay);
  }

  private void RefreshPanels() {
    CreateHomePanel();
    CreateSessionFormPanel();
    CreateExerciseFormPanel();
    CreateSessionVisualizer();
  }

  private void CreateSessionFormPanel() {
    sessionExercises = new ArrayList<>();

    sessionFormPanel = new JPanel();
    BoxLayout layout = new BoxLayout(sessionFormPanel, BoxLayout.Y_AXIS);
    sessionFormPanel.setLayout(layout);

    JPanel exerciseTextPanel = CreateExerciseTextPanel();
    sessionFormPanel.add(exerciseTextPanel);
    JPanel exerciseAdderPanel = CreateExerciseAdderPanel();
    sessionFormPanel.add(exerciseAdderPanel);

    JPanel pulsantiControllo = new JPanel(new BorderLayout());
    pulsantiControllo.setPreferredSize(new Dimension(300, 60));
    pulsantiControllo.setMaximumSize(new Dimension(300, 60));

    JButton indietro = new JButton("Indietro");
    indietro.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent ae) {
        ChangeWindow("Home");
      }
    });
    pulsantiControllo.add(indietro, BorderLayout.WEST);
    JButton conferma = new JButton("Conferma");
    conferma.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent ae) {
        String data = dateField.getText();
        String note = notesField.getText();
        int durata = Integer.parseInt(durationField.getText());
        Sessione s = new Sessione(data, note, durata, sessionExercises);
        for (Esercizio e : s.GetEsercizi()) {
          System.out.println(e);
        }
        DbManager.InsertSessione(s);
        CreateSessionFormPanel();
        RefreshPanels();
        ChangeWindow("Home");
      }
    });
    pulsantiControllo.add(conferma, BorderLayout.EAST);

    sessionFormPanel.add(pulsantiControllo);
    sessionFormPanel.validate();
  }

  private JPanel CreateExerciseTextPanel() {
    JPanel textSection = new JPanel(new GridBagLayout());
    textSection.setPreferredSize(new Dimension(800, 200));
    GridBagConstraints c = new GridBagConstraints();

    c.insets = new Insets(5, 5, 5, 5);
    c.weightx = 1.0;

    c.gridx = 0;
    c.gridy = 0;
    c.gridwidth = 1;
    c.gridheight = 1;

    JPanel date = new JPanel();
    date.setPreferredSize(new Dimension(200, 100));
    JLabel dateLabel = new JLabel("Data Sessione");
    date.add(dateLabel);

    dateField = new JTextField(10);
    c.gridx = 0;
    c.gridy = 1;
    c.weightx = 1.0;
    date.add(dateField);
    textSection.add(date);

    JPanel duration = new JPanel();
    duration.setPreferredSize(new Dimension(200, 100));
    JLabel durataLabel = new JLabel("Durata Sessione");
    c.fill = GridBagConstraints.NONE;
    c.gridx = 1;
    c.gridy = 0;
    duration.add(durataLabel);

    durationField = new JTextField(10);
    c.gridx = 1;
    c.gridy = 1;
    c.gridheight = 1;
    duration.add(durationField);
    textSection.add(duration);

    JPanel notes = new JPanel();
    notes.setPreferredSize(new Dimension(250, 200));
    JLabel notesLabel = new JLabel("Note Sessione");
    c.gridx = 2;
    c.gridy = 0;
    notes.add(notesLabel);

    notesField = new JTextArea();
    JScrollPane scroll = new JScrollPane(notesField);
    notesField.setWrapStyleWord(true);
    notesField.setLineWrap(true);
    notesField.setPreferredSize(new Dimension(200, 150));
    c.fill = GridBagConstraints.BOTH;
    c.gridx = 2;
    c.gridy = 1;
    c.weighty = 1.0;
    notes.add(scroll);
    textSection.add(notes);

    return textSection;
  }

  private JPanel CreateExerciseAdderPanel() {
    JPanel exercisePanel = new JPanel(new GridBagLayout());
    JPanel sessionExercisesList = new JPanel();
    sessionExercisesList.setLayout(new BoxLayout(sessionExercisesList, BoxLayout.Y_AXIS));
    JScrollPane sessionExercisesListPanel = new JScrollPane(sessionExercisesList);
    sessionExercisesListPanel.setPreferredSize(new Dimension(800, 200));

    // Exercise Adder -
    GridBagConstraints eaConstraints = new GridBagConstraints();
    JPanel exerciseAdder = new JPanel(new GridBagLayout());
    eaConstraints.fill = GridBagConstraints.BOTH;
    eaConstraints.weightx = 1.0;
    eaConstraints.gridx = 0;
    exerciseSelector = CreateExerciseDropdown();
    exerciseAdder.add(exerciseSelector, eaConstraints);

    eaConstraints.gridx = 1;
    JButton adderButton = new JButton("Aggiungi");
    adderButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent ae) {
        String exercise = exerciseSelector.getItemAt(exerciseSelector.getSelectedIndex());
        if (exercise == null || exercise.isEmpty()) {
          return;
        } else if (exercise.equals("+ Aggiungi Esercizio +")) {
          ChangeWindow("FormEsercizio");
          return;
        }

        JTextField repsField = new JTextField();
        JTextField weightField = new JTextField();
        JPanel dialogPanel = new JPanel(new GridLayout(2, 2));

        dialogPanel.add(new JLabel("Ripetizioni"));
        dialogPanel.add(new JLabel("Peso"));
        dialogPanel.add(repsField);
        dialogPanel.add(weightField);

        int result = JOptionPane.showConfirmDialog(WindowManager.this, dialogPanel, "Aggiungi Esercizio",
            JOptionPane.CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
          return;
        }
        try {
          int reps = Integer.parseInt(
              repsField.getText());

          int weight = Integer.parseInt(
              weightField.getText());

          Esercizio es = new Esercizio(
              "",
              exercise,
              weight,
              reps);

          sessionExercises.add(es);

          JPanel row = new JPanel();
          row.add(CreateExercisePanel(es.GetNome(), es.GetRipetizioni(), es.GetPeso()));

          JButton eliminaQuesto = new JButton("Elimina");
          eliminaQuesto.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent aevent) {
              sessionExercises.remove(es);
              sessionExercisesList.remove(row);
              sessionExercisesList.revalidate();
              sessionExercisesList.repaint();
            }
          });
          row.add(eliminaQuesto);

          sessionExercisesList.add(row);

          sessionExercisesList.revalidate();
          sessionExercisesList.repaint();

        } catch (NumberFormatException ex) {

          JOptionPane.showMessageDialog(
              WindowManager.this,
              "Inserisci numeri validi",
              "Errore",
              JOptionPane.ERROR_MESSAGE);
        }
      }
    });
    exerciseAdder.add(adderButton, eaConstraints);
    // - Exercise Adder

    GridBagConstraints epConstraints = new GridBagConstraints();
    epConstraints.insets = new Insets(10, 0, 10, 0);
    epConstraints.fill = GridBagConstraints.BOTH;
    epConstraints.weightx = 1.0;
    epConstraints.gridy = 0;
    exercisePanel.add(exerciseAdder, epConstraints);

    epConstraints.gridy = 1;
    exercisePanel.add(sessionExercisesListPanel, epConstraints);

    return exercisePanel;
  }

  private JComboBox<String> CreateExerciseDropdown() {
    JComboBox<String> result = new JComboBox<String>();
    result.addItem("+ Aggiungi Esercizio +");

    ArrayList<String> es = DbManager.RetrieveEsercizi();
    if (es != null) {
      for (String e : es) {
        result.addItem(e);
      }
    }
    return result;
  }

  private void RefreshExerciseDropdown() {
    exerciseSelector.removeAllItems();
    exerciseSelector.addItem("+ Aggiungi Esercizio +");

    ArrayList<String> es = DbManager.RetrieveEsercizi();
    if (es != null) {
      for (String e : es) {
        exerciseSelector.addItem(e);
      }
    }
    exerciseSelector.revalidate();
    exerciseSelector.repaint();
  }

  private JPanel CreateExercisePanel(String e, int reps, int weight) {
    JPanel pannello = new JPanel(new BorderLayout());
    pannello.setPreferredSize(new Dimension(500, 50));
    pannello.setMaximumSize(new Dimension(500, 50));

    JLabel scritta = new JLabel(e);
    pannello.add(scritta, BorderLayout.WEST);

    JPanel fields = new JPanel(new BorderLayout());

    JPanel left = new JPanel();
    left.add(new JLabel("Rip"));
    JTextField ripField = new JTextField(3);
    ripField.setText(String.valueOf(reps));
    ripField.setEditable(false);
    ripField.setFocusable(false);
    left.add(ripField);

    JPanel right = new JPanel();
    right.add(new JLabel("Peso"));
    JTextField pesoField = new JTextField(3);
    pesoField.setText(String.valueOf(weight));
    pesoField.setEditable(false);
    pesoField.setFocusable(false);
    right.add(pesoField);

    fields.add(left, BorderLayout.WEST);
    fields.add(right, BorderLayout.EAST);

    pannello.add(fields, BorderLayout.EAST);
    return pannello;
  }

  private void CreateExerciseFormPanel() {
    exerciseFormPanel = new JPanel();
    exerciseFormPanel.setPreferredSize(new Dimension(600, 400));

    JPanel textSection = new JPanel();
    BoxLayout b = new BoxLayout(textSection, BoxLayout.Y_AXIS);
    textSection.setLayout(b);

    JPanel muscleGroup = new JPanel(new BorderLayout());
    muscleGroup.setPreferredSize(new Dimension(400, 40));
    muscleGroup.add(new JLabel("Gruppo Muscolare"), BorderLayout.WEST);
    JTextField muscleGroupField = new JTextField(10);
    muscleGroup.add(muscleGroupField, BorderLayout.EAST);

    JPanel exerciseName = new JPanel(new BorderLayout());
    exerciseName.setPreferredSize(new Dimension(400, 40));
    exerciseName.add(new JLabel("Nome Esercizio"), BorderLayout.WEST);
    JTextField exerciseNameField = new JTextField(10);
    exerciseName.add(exerciseNameField, BorderLayout.EAST);

    textSection.add(muscleGroup);
    textSection.add(exerciseName);

    JPanel pulsantiControllo = new JPanel(new BorderLayout());
    pulsantiControllo.setPreferredSize(new Dimension(300, 60));
    pulsantiControllo.setMaximumSize(new Dimension(300, 60));

    JButton indietro = new JButton("Indietro");
    indietro.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent ae) {
        ChangeWindow("Home");
      }
    });
    pulsantiControllo.add(indietro, BorderLayout.WEST);
    JButton conferma = new JButton("Conferma");
    conferma.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent ae) {
        String group = muscleGroupField.getText();
        String name = exerciseNameField.getText();
        Esercizio e = new Esercizio(group, name);
        DbManager.InsertEsercizio(e);
        CreateExerciseFormPanel();
        RefreshExerciseDropdown();
        ChangeWindow("Home");
      }
    });
    pulsantiControllo.add(conferma, BorderLayout.EAST);

    exerciseFormPanel.add(textSection);
    exerciseFormPanel.add(pulsantiControllo);
  }

  private void CreateSessionVisualizer() {
    sessionVisualizerPanel = new JPanel();
    sessionVisualizerPanel.setPreferredSize(new Dimension(700, 600));
    JPanel sessionList = new JPanel();
    BoxLayout bd = new BoxLayout(sessionList, BoxLayout.Y_AXIS);
    sessionList.setLayout(bd);
    JScrollPane sessionScroller = new JScrollPane(sessionList, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    sessionScroller.setPreferredSize(new Dimension(700, 500));
    sessionScroller.setWheelScrollingEnabled(true);
    sessionScroller.getVerticalScrollBar().setUnitIncrement(20);

    ArrayList<Sessione> sessions = DbManager.RetrieveSessioni();

    if (sessions != null) {
      for (Sessione s : sessions) {
        sessionList.add(CreateSessionRow(s));
      }
      sessionVisualizerPanel.add(sessionScroller);
    }

    JPanel pulsantiControllo = new JPanel(new BorderLayout(20, 20));
    pulsantiControllo.setPreferredSize(new Dimension(300, 60));
    pulsantiControllo.setMaximumSize(new Dimension(300, 60));

    JButton indietro = new JButton("Indietro");
    indietro.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent ae) {
        ChangeWindow("Home");
      }
    });
    pulsantiControllo.add(indietro, BorderLayout.CENTER);

    sessionVisualizerPanel.add(pulsantiControllo);
  }

  private JPanel CreateSessionRow(Sessione s) {
    JPanel panel = new JPanel();
    panel.setLayout(new BorderLayout(50, 0));
    CompoundBorder outsideBorder = BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(30, 10, 10, 10),
        BorderFactory.createLineBorder(Color.WHITE, 2, true));
    EmptyBorder insideBorder = new EmptyBorder(5, 10, 5, 10);
    CompoundBorder totalBorder = new CompoundBorder(outsideBorder, insideBorder);
    panel.setBorder(totalBorder);

    panel.setMaximumSize(new Dimension(600, 200));

    JPanel text = new JPanel();
    text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
    text.setPreferredSize(new Dimension(400, 200));

    JPanel date = new JPanel(new BorderLayout());
    date.add(new JLabel("Data"), BorderLayout.WEST);
    date.add(new JLabel(s.GetData()), BorderLayout.EAST);

    JPanel duration = new JPanel(new BorderLayout());
    duration.add(new JLabel("Durata"), BorderLayout.WEST);
    duration.add(new JLabel(String.valueOf(s.GetDurata()) + " min"),
        BorderLayout.EAST);

    JPanel notes = new JPanel(new BorderLayout());
    notes.add(new JLabel("Note"), BorderLayout.NORTH);

    JTextArea notesArea = new JTextArea(s.GetNote());
    notesArea.setLineWrap(true);
    notesArea.setWrapStyleWord(true);
    notesArea.setOpaque(false);
    notesArea.setEditable(false);
    notesArea.setFocusable(false);
    notesArea.setBackground(panel.getBackground());
    notesArea.setCursor(null);
    notesArea.addMouseWheelListener(e -> {
      e.consume();
    });

    JScrollPane scroll = new JScrollPane(notesArea);
    scroll.setPreferredSize(new Dimension(400, 80));

    notes.add(scroll, BorderLayout.CENTER);

    text.add(date);
    text.add(Box.createVerticalStrut(10));

    text.add(duration);
    text.add(Box.createVerticalStrut(10));

    text.add(notes);
    text.add(Box.createVerticalStrut(10));

    panel.add(text, BorderLayout.CENTER);

    JPanel moreDetailsPanel = new JPanel(new GridBagLayout());

    JButton moreDetailsButton = new JButton("+");
    // moreDetailsButton.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    moreDetailsButton.setPreferredSize(new Dimension(60, 60));
    moreDetailsButton.setFont(new Font("Fira Code", Font.BOLD, 40));
    moreDetailsButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent ae) {
        JOptionPane.showMessageDialog(null, CreateSessionPanel(s));
      }
    });
    moreDetailsPanel.add(moreDetailsButton);

    panel.add(moreDetailsPanel, BorderLayout.EAST);

    return panel;
  }

  private JPanel CreateSessionPanel(Sessione s) {
    JPanel panel = new JPanel();
    panel.setPreferredSize(600, 600);
  }

  public static void setUIFont(javax.swing.plaf.FontUIResource f) {
    java.util.Enumeration keys = UIManager.getDefaults().keys();
    while (keys.hasMoreElements()) {
      Object key = keys.nextElement();
      Object value = UIManager.get(key);
      if (value instanceof javax.swing.plaf.FontUIResource)
        UIManager.put(key, f);
    }
  }
}
