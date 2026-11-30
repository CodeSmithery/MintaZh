package feladat1;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.sql.Date;
import java.util.*;

class Szemely {
    String nev;
    String telepules;
    int kor;
    int magassag;
    float suly;

    public Szemely(String nev, String telepules, int kor, int magassag, float suly) { // konstruktor a kevesebb kódíráshoz
        this.nev = nev;
        this.telepules = telepules;
        this.kor = kor;
        this.magassag = magassag;
        this.suly = suly;
    }
}

public class Feldolgoz {


    public static void main(String[] args) throws SQLException, IOException {
        String ehaSql = """
                SELECT s.Megnevezes AS szakNev,
                t.Megnevezes AS tantargyNev
                FROM hallgatok h
                INNER JOIN szakok s
                ON h.SzakId = s.Id
                INNER JOIN szaktantargy st
                ON s.Id = st.SzakId
                INNER JOIN tantargyak t
                ON st.TantargyId = t.Id
                WHERE h.EHA = ?
                ORDER BY t.Megnevezes
                """;
        String path = System.getProperty("user.dir");
        String szakNev = null;
        float legNagySuly = 0;
        float atlagKor = 0;
        float atlagMagassag = 0;
        int listaHossz = 0;
        int valasztott;
        int count = 1;
        List<Szemely> szemelyek = new ArrayList<>();
        List<String> splitLine = new ArrayList<>();
        HashMap<Integer, String> ehaKodok = new HashMap<>();

        Scanner lineReader = new Scanner(new File(path + "\\src\\main\\java\\feladat1\\data\\személyek.txt"), StandardCharsets.UTF_8);
        Scanner keyReader = new Scanner(System.in);

        Connection connection = DriverManager.getConnection("jdbc:mysql://localhost/feladat?user=root"); // MySQL adatbázis csatlakozás
        Statement st = connection.createStatement();

        // Írassa ki a Hallgatok tábla sorainak a számát!
        PreparedStatement psCount = connection.prepareStatement("SELECT COUNT(*) FROM hallgatok");

        // Adja hozzá a következő személyt a hallgató táblához preparált utasítással: { XXXXQQQ.KEFO,Ferenc, Tóth, mail@gmail.com, 1989-04-26, 1, 100 }
        PreparedStatement psInsert = connection.prepareStatement("INSERT INTO hallgatok (`EHA`, `Keresztnev`, `Vezeteknev`, `Email`, `SzuletesiDatum`, `SzakId`, `Osszkreditek`) VALUES (?, ?, ?, ?, ?, ?, ?)");
        // Törli a létezőt
        PreparedStatement psDeleteForInsert = connection.prepareStatement("DELETE FROM hallgatok WHERE `EHA` = ?");

        // Írassa ki az összes nevet ABC-sorrendben a hallgatók táblából
        PreparedStatement psNevek = connection.prepareStatement("SELECT Vezeteknev, Keresztnev FROM hallgatok ORDER BY `Vezeteknev`, `Keresztnev`");

        // Írassa ki a Hallgatok táblából azoknak az EHA-kódját és születési dátumát, akik 1990. január 1. után születtek.
        PreparedStatement psDatumUtan = connection.prepareStatement("SELECT EHA, SzuletesiDatum FROM hallgatok WHERE SzuletesiDatum > '1990-01-01'");

        // EHA kódlista lekérés
        PreparedStatement psEha = connection.prepareStatement("SELECT EHA FROM hallgatok");

        PreparedStatement psTantargy = connection.prepareStatement(ehaSql);

        // Olvassa be az adatokat a fájlból a listába.
        lineReader.nextLine(); // Fejléc skip
        while (lineReader.hasNextLine()) { // nem tudjuk előre, hogy hány sor van a fájlban.
            String line = lineReader.nextLine().trim();
            if (line.trim().isEmpty()) { // trim: A sorok végén lehetnek felesleges szóközök. isEmpty: A fájlban lehetnek felesleges üres sorok is.
                continue;
            }
            splitLine = List.of(line.split(";"));
            szemelyek.add(new Szemely(splitLine.getFirst(),
                    splitLine.get(1),
                    Integer.parseInt(splitLine.get(2)),
                    Integer.parseInt(splitLine.get(3)),
                    Float.parseFloat(splitLine.get(4))));
        }
        lineReader.close();
        listaHossz = szemelyek.size();
        // Adja még a listához a következő személy adatait:
        szemelyek.add(new Szemely("Tóth Judit", "Győr", 37, 175, 78.3F));

        for (Szemely sz : szemelyek) {
            atlagKor += sz.kor;
            atlagMagassag += sz.magassag;
            if (legNagySuly < sz.suly){
                legNagySuly = sz.suly;
            }
        }
        atlagKor /= listaHossz;
        atlagMagassag /= listaHossz;

        System.out.println("\nÍrassa ki hány személy adat van tárolva a fájlban: " + listaHossz);
        System.out.println("\nÍrassa ki a magasságok átlagát: " + atlagMagassag);
        System.out.println("\nÍrassa ki a legnagyobb súly értéket: " + legNagySuly);
        System.out.println("\nÍrassa ki az életkorok átlagát: " +  atlagKor);
        System.out.println("És írassa ki azon személyek nevét és életkorát, akik idősebbek, mint az átlag:");
        for (Szemely sz : szemelyek) {
            if (sz.kor > atlagKor) {
                System.out.println(sz.nev + " " + sz.kor);
            }
        }

        ResultSet rs = psCount.executeQuery();
        if(rs.next()) {
            System.out.println("\nÍrassa ki a Hallgatok tábla sorainak a számát: " + rs.getInt(1));
        }

        // Adja hozzá a következő személyt a hallgató táblához preparált utasítással
        psDeleteForInsert.setString(1, "XXXXQQQ.KEFO"); // Ha már van, töröljük
        psDeleteForInsert.executeUpdate();
        psInsert.setString(1, "XXXXQQQ.KEFO");
        psInsert.setString(2, "Ferenc");
        psInsert.setString(3, "Tóth");
        psInsert.setString(4, "mail@gmail.com");
        psInsert.setDate(5, Date.valueOf("1989-04-26"));
        psInsert.setInt(6, 1);
        psInsert.setInt(7, 100);
        psInsert.execute();

        System.out.println("\nÍrassa ki az összes nevet ABC-sorrendben a hallgatók táblából:");
        rs = psNevek.executeQuery();
        while(rs.next()) {
            System.out.println(rs.getString("Vezeteknev") + " " + rs.getString("Keresztnev"));
        }

        System.out.println("\nÍrassa ki a Hallgatok táblából azoknak az EHA-kódját és születési dátumát, akik 1990. január 1. után születtek: ");
        rs = psDatumUtan.executeQuery();
        while(rs.next()) {
            System.out.println(rs.getString("EHA") + " " + rs.getDate("SzuletesiDatum"));
        }

        rs = psEha.executeQuery();
        while(rs.next()) {
            ehaKodok.put(count, rs.getString("EHA"));
            count++;
        }

        System.out.println("\nVálassz egy kódot és írd be a sorszámát:");
        for (int key : ehaKodok.keySet()) {
            System.out.println(key + ". " + ehaKodok.get(key));
        }
        valasztott =  keyReader.nextInt();

        System.out.println();

        psTantargy.setString(1, ehaKodok.get(valasztott));
        rs = psTantargy.executeQuery();
        while (rs.next()) {
            if (szakNev == null) {
                szakNev = rs.getString("szakNev");

                System.out.println("Szak neve: " + szakNev);
                System.out.println("Tantárgyak:");
            }
            System.out.println("- " + rs.getString("tantargyNev"));
        }
    }
}
