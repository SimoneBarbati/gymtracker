package tracker;

import java.util.ArrayList;

import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.awt.Taskbar.State;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.DriverManager;

class DbManager {
  private static Connection connection;
  private static final String insertEsegue = "INSERT INTO esegue (Id_Sessione, Id_Esercizio, Ripetizioni, Peso) VALUES (?, ?, ?, ?)";
  private static final String selectSessioni = "SELECT Cod_S, Data, Durata, Note FROM sessioni";
  private static final String selectEsercizi = "SELECT Cod_E, Nome FROM esercizi";

  public static void Initialize() throws Exception {
    connection = DriverManager.getConnection("jdbc:hsqldb:file:./data/mydb", "SA", "");
    // connection.setAutoCommit(false);
    System.out.println("Connection Made!");

    Statement stmt = connection.createStatement();
    String sessioniCreate = "CREATE TABLE IF NOT EXISTS sessioni (" +
        "Cod_S INTEGER IDENTITY PRIMARY KEY, " +
        "Data DATE NOT NULL," +
        "Durata INTEGER, " +
        "Note VARCHAR(200))";
    stmt.executeUpdate(sessioniCreate);

    String eserciziCreate = "CREATE TABLE IF NOT EXISTS esercizi (" +
        "Cod_E INTEGER IDENTITY PRIMARY KEY, " +
        "Gruppo VARCHAR(50) NOT NULL, " +
        "Nome VARCHAR(50) NOT NULL)";
    stmt.executeUpdate(eserciziCreate);
    String constraintEsercizio = "ALTER TABLE esercizi ADD CONSTRAINT IF NOT EXISTS esercizio_univoco UNIQUE (Nome)";
    stmt.execute(constraintEsercizio);

    String esegueCreate = "CREATE TABLE IF NOT EXISTS esegue (" +
        "Cod_ES INTEGER IDENTITY PRIMARY KEY, " +
        "Id_Sessione INTEGER," +
        "Id_Esercizio INTEGER," +
        "Ripetizioni INTEGER NOT NULL," +
        "Peso INTEGER NOT NULL," +
        "FOREIGN KEY (Id_Sessione) REFERENCES sessioni(Cod_S)," +
        "FOREIGN KEY (Id_Esercizio) REFERENCES esercizi(Cod_E))";
    stmt.executeUpdate(esegueCreate);

    // String constraintEsegue = "ALTER TABLE esegue ADD CONSTRAINT IF NOT EXISTS
    // esercizio_sessione_univoco UNIQUE (Id_Sessione, Id_Esercizio)";
    // stmt.execute(constraintEsegue);

    stmt.close();
  }

  public static void InsertEsercizio(Esercizio e) {
    try {
      String insertEsercizio = "INSERT INTO esercizi (Gruppo, Nome) VALUES (?, ?)";
      PreparedStatement psEsercizio = connection.prepareStatement(insertEsercizio);
      psEsercizio.setString(1, e.GetGruppoMuscolare());
      psEsercizio.setString(2, e.GetNome());
      psEsercizio.executeUpdate();
    } catch (SQLException se) {
      se.printStackTrace();
    }
  }

  public static void InsertSessione(Sessione s) {
    try {
      // 1️⃣ Insert sessione
      String insertSessione = "INSERT INTO sessioni (Data, Durata, Note) VALUES (?, ?, ?)";
      PreparedStatement psSessione = connection.prepareStatement(insertSessione, Statement.RETURN_GENERATED_KEYS);

      DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");
      LocalDate date = LocalDate.parse(s.GetData(), inputFormat);

      psSessione.setDate(1, Date.valueOf(date));
      psSessione.setInt(2, s.GetDurata());
      psSessione.setString(3, s.GetNote());

      psSessione.executeUpdate();

      ResultSet rsSessione = psSessione.getGeneratedKeys();
      rsSessione.next();
      int sessionId = rsSessione.getInt(1);

      // 2️⃣ Prepare statements
      String findEsercizio = "SELECT Cod_E FROM esercizi WHERE Nome = ?";
      PreparedStatement psFind = connection.prepareStatement(findEsercizio);

      String insertEsercizio = "INSERT INTO esercizi (Gruppo, Nome) VALUES (?, ?)";
      PreparedStatement psInsertEsercizio = connection.prepareStatement(insertEsercizio,
          Statement.RETURN_GENERATED_KEYS);

      PreparedStatement psEsegue = connection.prepareStatement(insertEsegue);

      // 3️⃣ Loop esercizi
      for (Esercizio es : s.GetEsercizi()) {
        int esercizioId;

        // Check if exists
        psFind.setString(1, es.GetNome());
        ResultSet rs = psFind.executeQuery();

        if (rs.next()) {
          esercizioId = rs.getInt("Cod_E");
        } else {
          // Insert new esercizio
          psInsertEsercizio.setString(1, es.GetGruppoMuscolare());
          psInsertEsercizio.setString(2, es.GetNome());
          psInsertEsercizio.executeUpdate();

          ResultSet rsNew = psInsertEsercizio.getGeneratedKeys();
          rsNew.next();
          esercizioId = rsNew.getInt(1);
        }

        // Insert into esegue
        psEsegue.setInt(1, sessionId);
        psEsegue.setInt(2, esercizioId);
        psEsegue.setInt(3, es.GetRipetizioni());
        psEsegue.setInt(4, es.GetPeso());

        psEsegue.executeUpdate(); // will fail if duplicate (good!)
      }

      System.out.println("Insert completed!");

    } catch (Exception e) {
      e.printStackTrace();
      System.out.println("Error while inserting Data!");
    }
  }

  public static ArrayList<Sessione> RetrieveSessioni() {
    try {
      ArrayList<Sessione> risultato = new ArrayList<>();
      Statement stmt = connection.createStatement();
      ResultSet result = stmt.executeQuery(selectSessioni);

      while (result.next()) {
        Sessione s = new Sessione(String.valueOf(result.getDate("Data")), String.valueOf(result.getString("Note")),
            result.getInt("Durata"));
        risultato.add(s);
      }
      return risultato;
    } catch (SQLException e) {
      e.printStackTrace();
      return null;
    }
  }

  public static ArrayList<Esercizio> RetrieveSessionExercises(int sessionId) {
    try {
      ArrayList<Esercizio> result = new ArrayList<>();
      String sql = "SELECT e.Gruppo, e.Nome, es.Ripetizioni, es.Peso " +
          "FROM esegue es " +
          "JOIN esercizi e ON es.Id_Esercizio = e.Cod_E " +
          "WHERE es.Id_Sessione = ?";

      PreparedStatement stmt = connection.prepareStatement(sql);
      stmt.setInt(1, sessionId);

      ResultSet rs = stmt.executeQuery();

      while (rs.next()) {
        String group = rs.getString("Gruppo");
        String name = rs.getString("nome");
        int reps = rs.getInt("Ripetizioni");
        int weight = rs.getInt("Peso");

        Esercizio esercizio = new Esercizio(group, name, weight, reps);
        result.add(esercizio);
      }

      return result;
    } catch (SQLException e) {
      e.printStackTrace();
      return null;
    }
  }

  public static ArrayList<String> RetrieveEsercizi() {
    try {
      ArrayList<String> risultato = new ArrayList<>();
      PreparedStatement stmt = connection.prepareStatement(selectEsercizi);
      ResultSet result = stmt.executeQuery();

      while (result.next()) {
        Esercizio s = new Esercizio("", result.getString("Nome"));
        risultato.add(s.toString());
      }

      return risultato;
    } catch (SQLException e) {
      System.out.println("No Exercises in Database");
      return null;
    }
  }

  public static void Terminate() throws Exception {
    connection.createStatement().execute("SHUTDOWN");
    connection.close();
    System.out.println("Connection Closed!");
  }

  public static void ClearDatabase() {
    try {
      Statement stmt = connection.createStatement();
      stmt.execute("DROP SCHEMA PUBLIC CASCADE");
      System.out.println("Database Cleared");
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }
}
