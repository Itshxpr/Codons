import java.util.concurrent.ConcurrentHashMap;

public class Sequence {
    private ConcurrentHashMap<CODON, Integer> frequency = new ConcurrentHashMap<>();


    public void countCodon(CODON codon) {
        frequency.merge(codon, 1, Integer::sum);
    }

    public ConcurrentHashMap<CODON, Integer> getFrequency() {
        return frequency;
    }

    @Override
    public String toString() {
        return "Sequence with " + frequency.size() + " unique codons counted";
    }

    public int getCount(CODON codon){
        return frequency.getOrDefault(codon, 0);
    }

    public int getTotalForAcid(ACID acid){
        int total = 0;
        for(CODON c : CODON.values()){
            if(c.aminoAcid == acid)
                total += getCount(c);
        }
        return total;
    }

    public double getRSCU(CODON codon){
        int observe = getCount(codon);
        int total = getTotalForAcid(codon.aminoAcid);
        int synonyms = codon.getSynonymCount();

        if(total == 0)
            return 0.0;

        double expected = (double) total / synonyms;
        return observe / expected;
    }
}