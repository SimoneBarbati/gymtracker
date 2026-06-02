package tracker;

class Esercizio {
  private int id;
  private String gruppoMuscolare;
  private String nome;
  private int peso;
  private int ripetizioni;

  public Esercizio(String gruppoMuscolare, String nome) {
    this.gruppoMuscolare = gruppoMuscolare;
    this.nome = nome;
  }

  public Esercizio(String gruppoMuscolare, String nome, int peso, int ripetizioni) {
    this.gruppoMuscolare = gruppoMuscolare;
    this.nome = nome;
    this.peso = peso;
    this.ripetizioni = ripetizioni;
  }

  public int GetId() {
    return id;
  }

  public String GetGruppoMuscolare() {
    return gruppoMuscolare;
  }

  public String GetNome() {
    return nome;
  }

  public int GetPeso() {
    return peso;
  }

  public int GetRipetizioni() {
    return ripetizioni;
  }

  public String toString() {
    return nome;
  }
}
