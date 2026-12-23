/**
 * @author Kyl Rodgers
 * Enumeration for holding acid types realted to codons as described in lab documents.
 */
public enum ACID {
    Phe("Phenylalanine", "F"),
    Leu("Leucine",       "L"),
    Ile("Isoleucine",    "I"),
    Met("Methionine",    "M"),
    Val("Valine",        "V"),
    Ser("Serine",        "S"),
    Pro("Proline",       "P"),
    Thr("Threonine",     "T"),
    Ala("Alanine",       "A"),
    Tyr("Tyrosine",      "Y"),
    His("Histidine",     "H"),
    Gln("Glutamine",     "Q"),
    Asn("Asparagine",    "N"),
    Lys("Lysine",        "K"),
    Asp("Aspartic_Acid", "D"),
    Glu("Glutamic_Acid", "E"),
    Cys("Cysteine",      "C"),
    Trp("Tryptophan",    "W"),
    Arg("Arginine",      "R"),
    Gly("Glycine",       "G"),
    Stop("STOP",         "_");

    public final String fullName;
    public final String code;

    ACID(String fullName, String code) {
        this.fullName = fullName;
        this.code = code;
    }
}