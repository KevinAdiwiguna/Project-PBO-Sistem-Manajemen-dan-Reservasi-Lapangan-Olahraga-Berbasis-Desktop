package sportcenter.service;

/** Dilempar ketika slot yang dipilih sudah terisi atau tidak valid. */
public class SlotTidakTersediaException extends Exception {

    public SlotTidakTersediaException(String pesan) {
        super(pesan);
    }
}
