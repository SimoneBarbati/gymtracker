package tracker;

import java.util.ArrayList;

class Sessione {
  private int id;
  private String data, note;
  private int durata;

  private ArrayList<Esercizio> esercizi;

  public Sessione(String data, String note, int durata, ArrayList<Esercizio> esercizi) {
    this.id = -1;
    this.data = data;
    if (note.isEmpty()) {
      this.note = "Nessuna Nota";
    } else {
      this.note = note;
    }
    this.durata = durata;
    this.esercizi = esercizi;
  }

  public Sessione(String data, String note, int durata) {
    this.data = data;
    if (note.isEmpty()) {
      this.note = "Nessuna Nota";
    } else {
      this.note = note;
    }
    this.durata = durata;
    this.esercizi = new ArrayList<>();
  }

  public void AggiungiEsercizio(Esercizio e) {
    esercizi.add(e);
  }

  public String GetData() {
    return data;
  }

  public String GetNote() {
    return note;
  }

  public int GetDurata() {
    return durata;
  }

  public ArrayList<Esercizio> GetEsercizi() {
    return esercizi;
  }

  public String toString() {
    return "ID: " + id +
        "\nData: " + data +
        "\nDurata: " + durata;
  }
}
