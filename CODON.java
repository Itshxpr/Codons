/**
 * @author Kyl Rodgers
 * This enumeration exist to define codon types and map them to their respective amino acid as described in lab documents.
 */
public enum CODON {
    TTT(ACID.Phe), TTC(ACID.Phe), TTA(ACID.Leu), TTG(ACID.Leu),
    TCT(ACID.Ser), TCC(ACID.Ser), TCA(ACID.Ser), TCG(ACID.Ser),
    TAT(ACID.Tyr), TAC(ACID.Tyr), TAA(ACID.Stop), TAG(ACID.Stop),
    TGT(ACID.Cys), TGC(ACID.Cys), TGA(ACID.Stop), TGG(ACID.Trp),

    CTT(ACID.Leu), CTC(ACID.Leu), CTA(ACID.Leu), CTG(ACID.Leu),
    CCT(ACID.Pro), CCC(ACID.Pro), CCA(ACID.Pro), CCG(ACID.Pro),
    CAT(ACID.His), CAC(ACID.His), CAA(ACID.Gln), CAG(ACID.Gln),
    CGT(ACID.Arg), CGC(ACID.Arg), CGA(ACID.Arg), CGG(ACID.Arg),

    ATT(ACID.Ile), ATC(ACID.Ile), ATA(ACID.Ile), ATG(ACID.Met),
    ACT(ACID.Thr), ACC(ACID.Thr), ACA(ACID.Thr), ACG(ACID.Thr),
    AAT(ACID.Asn), AAC(ACID.Asn), AAA(ACID.Lys), AAG(ACID.Lys),
    AGT(ACID.Ser), AGC(ACID.Ser), AGA(ACID.Arg), AGG(ACID.Arg),

    GTT(ACID.Val), GTC(ACID.Val), GTA(ACID.Val), GTG(ACID.Val),
    GCT(ACID.Ala), GCC(ACID.Ala), GCA(ACID.Ala), GCG(ACID.Ala),
    GAT(ACID.Asp), GAC(ACID.Asp), GAA(ACID.Glu), GAG(ACID.Glu),
    GGT(ACID.Gly), GGC(ACID.Gly), GGA(ACID.Gly), GGG(ACID.Gly);

    public final ACID aminoAcid;

    CODON(ACID aminoAcid) {
        this.aminoAcid = aminoAcid;
    }

    /**
     * @author Kyl Rodgers
     * Returns the number of codons that share the same amino acids, needed for the RSCU expected value
     * @return int
     */
    public int getSynonymCount(){
        int count = 0;
        for(CODON c : CODON.values()){
            if(c.aminoAcid == this.aminoAcid)
                count++;
        }
        return count;
    }
}