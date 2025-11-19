package id.ac.stis.pbo.projectakhirpbo;

public class Session {
    private static int loggedInPegawaiId;
    private static String namaPegawai;

    public static void login(int id, String nama) {
        loggedInPegawaiId = id;
        namaPegawai = nama;
    }

    public static int getLoggedInPegawaiId() {
        return loggedInPegawaiId;
    }

    public static String getNamaPegawai() {
        return namaPegawai;
    }

    public static void logout() {
        loggedInPegawaiId = 0;
        namaPegawai = null;
    }

    // Method untuk clear session saat logout
    public static void clearSession() {
        System.out.println("Clearing session for: " + namaPegawai);
        loggedInPegawaiId = 0;
        namaPegawai = null;
        System.out.println("Session cleared successfully");
    }
}
