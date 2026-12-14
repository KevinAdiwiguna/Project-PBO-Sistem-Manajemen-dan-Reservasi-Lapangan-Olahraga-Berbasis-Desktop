package sportcenter.model;

/** Satu-satunya akun pengguna pada project ini. */
public class Pengguna {

    private final String nama;
    private final String nim;
    private final String programStudi;
    private final String nomorHp;
    private final String email;

    public Pengguna(String nama, String nim, String programStudi,
                    String nomorHp, String email) {
        this.nama = nama;
        this.nim = nim;
        this.programStudi = programStudi;
        this.nomorHp = nomorHp;
        this.email = email;
    }

    public String getNama() {
        return nama;
    }

    public String getNim() {
        return nim;
    }

    public String getProgramStudi() {
        return programStudi;
    }

    public String getNomorHp() {
        return nomorHp;
    }

    public String getEmail() {
        return email;
    }

    public String getInisial() {
        String[] bagian = nama.trim().split("\\s+");
        if (bagian.length == 1) {
            return bagian[0].substring(0, 1).toUpperCase();
        }
        return (bagian[0].substring(0, 1) + bagian[bagian.length - 1].substring(0, 1))
                .toUpperCase();
    }

    public String getNamaPendek() {
        String[] bagian = nama.trim().split("\\s+");
        return bagian[0];
    }
}
