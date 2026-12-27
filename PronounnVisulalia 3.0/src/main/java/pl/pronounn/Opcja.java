package pl.pronounn;

public enum Opcja {
    ZNAK("HUD", "Logo", 1), FPS("HUD", "FPS", 1), PING("HUD", "Ping", 1), XYZ("HUD", "XYZ", 1),
    KIERUNEK("HUD", "Kierunek", 1), KLAWISZE("HUD", "Klawisze", 1), ZBROJA("HUD", "Zbroja", 1), ZEGAR("HUD", "Zegar", 0), CEL_INFO("HUD", "Info o celu", 1),
    FOV("Widok", "FOV", 6, "30","40","50","60","70","80","90","100","110","120","130","140","150","160","170"),
    ZOOM("Widok", "Zoom", 1, "x2","x4","x6","x8"),
    FILTR("Widok", "Filtr", 0, "brak","ciepły","zimny","fiolet","różowy","zielony","czerwony","noc"),
    MOC("Widok", "Moc filtra", 1, "lekki","średni","mocny"),
    JASNOSC("Widok", "Jasność", 5, "50%","60%","70%","80%","90%","100%","110%","120%","130%","140%","150%"),
    KONTRAST("Widok", "Kontrast", 5, "50%","60%","70%","80%","90%","100%","110%","120%","130%","140%","150%"),
    NASYCENIE("Widok", "Nasycenie", 5, "0%","20%","40%","60%","80%","100%","120%","140%","160%","180%","200%"),
    SKOK("Efekty", "Kręgi skoku", 1), SMUGA("Efekty", "Smuga", 1), KAPELUSZ("Efekty", "Kapelusz", 1),
    WYBUCH("Efekty", "Wybuch", 2, "brak","iskry","gwiazdki","serca"), ZABICIE("Efekty", "Po zabiciu", 1),
    SWIETLIKI("Efekty", "Świetliki", 1), SKRZYDLA("Efekty", "Skrzydła", 1),
    REKA_X("Ręka", "Bok", 5, "-5","-4","-3","-2","-1","0","1","2","3","4","5"),
    REKA_Y("Ręka", "Wysokość", 5, "-5","-4","-3","-2","-1","0","1","2","3","4","5"),
    REKA_Z("Ręka", "Oddalenie", 3, "-3","-2","-1","0","1","2","3","4","5","6","7","8"),
    ITEM("Ręka", "Rozmiar", 3, "25%","50%","75%","100%","125%","150%"),
    KOLOR("Styl", "Kolor", 0, "różowy","fiolet","niebieski","błękit","zielony","żółty","czerwony","biały","tęcza","róż-fiolet","ocean"),
    TLO("Styl", "Tło HUD", 1),
    CELOWNIK("Styl", "Celownik", 0, "zwykły","plus","kropka","ramka"),
    CEL_ROZMIAR("Styl", "Rozmiar cel.", 1, "2","4","6","8"),
    AUREOLA("Efekty", "Aureola", 1), CZASTKI("Efekty", "Cząsteczki", 1),
    ROGI("Styl", "Rogi", 1, "lekkie","duże","max"),
    EKRAN("Styl", "Ekran start", 1),
    CZCIONKA("Styl", "Czcionka", 1, "zwykła","okrągła"),
    DZWIEK("Styl", "Dźwięk", 0, "brak","szkło","pop","exp","dzwonek","kowadło","kryształ","drewno");

    public final String grupa, nazwa;
    public final String[] wartosci;
    public int i;

    Opcja(String grupa, String nazwa, int domyslna, String... wartosci) {
        this.grupa = grupa;
        this.nazwa = nazwa;
        this.i = domyslna;
        this.wartosci = wartosci.length > 0 ? wartosci : new String[]{"OFF", "ON"};
    }

    public boolean on() { return i > 0; }
    public String wartosc() { return wartosci[i]; }
    public void zmien(int o) { i = Math.floorMod(i + o, wartosci.length); }
}
