package sportcenter.model;

/** Kategori arena, dipakai untuk label dan pengelompokan di antarmuka. */
public enum KategoriFasilitas {

    INDOOR("INDOOR"),
    OUTDOOR("OUTDOOR"),
    AIR("AIR");

    private final String label;

    KategoriFasilitas(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
