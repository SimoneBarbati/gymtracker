package tracker;

import java.awt.Window;

public class App {
  public static void main(String[] args) throws Exception {
    DbManager.Initialize();
    WindowManager wm = new WindowManager();
    System.out.println("Welcome!");
  }

  public static void Close() {
    try {
      DbManager.Terminate();
    } catch (Exception e) {
      System.out.println("Error While Saving");
    }

    System.out.println("Goodbye!");
    System.exit(0);
  }
}
