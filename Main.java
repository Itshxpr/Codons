import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;


public class Main {
    public static void main(String[] args) throws IOException {
        Sequence seq = generateSequenceFromFile("replicase.fasta");
        Sequence spikeSeq = generateSequenceFromFile("spike.fasta");
        for (Map.Entry<CODON, Integer> e : seq.getFrequency().entrySet())
            System.out.println(e.getKey() + " (" + e.getKey().aminoAcid + "): " + e.getValue());

        writeRegionCSV(seq, "replicase_rscu.csv");
        writeRegionCSV(spikeSeq, "spike_rscu.csv");
        writeComparisonCSV(seq, spikeSeq, "rscu_comparison.csv");
        writeSpikeFavoredReport(seq, spikeSeq, "spike_favored.txt");

    }

    /**
     * @author Kyl Rodgers
     * @param file .fasta file to be provided as String URL
     * @return Sequence object derived from fasta file
     * @throws IOException On loading an invalid file IOException is thrown
     */
    public static Sequence generateSequenceFromFile(String file) throws IOException {
        File f = new File(file);
        if (!f.exists()) throw new IOException();
        BufferedReader br = new BufferedReader(new FileReader(f));

        StringBuilder sb = new StringBuilder();
        String line;
        boolean readStart = false;
        while ((line = br.readLine()) != null) {
            if (!readStart) {
                if (line.contains("ATG") && !line.contains(" ATG ")) {
                    readStart = true;
                } else continue;
            }
            sb.append(line.trim().toUpperCase());
        }
        br.close();
        Sequence seq = new Sequence();
        String seqString = sb.toString();
        for (int i = 0; i + 2 < seqString.length(); i += 3) {
            String codStr = seqString.substring(i, i + 3);
            try {
                CODON codon = CODON.valueOf(codStr);
                seq.countCodon(codon);
            } catch (IllegalArgumentException ignored) {}
        }
        return seq;
    }

    /**
     * @author Kyl Rodgers
     * Writes RSCU analysis to CSV file.
     * Each row contains codons, info on amino acid, counts, and RSCU values.
     * @param seq the sequence obj counts for the region
     * @param filename the name of the output CSV file
     */
    public static void writeRegionCSV(Sequence seq, String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {

            pw.println("Codon,AA_Name,AA_Code,Count,Total_AA_Count,Percentage,RSCU");

            for (CODON codon : CODON.values()) {
                int count = seq.getCount(codon);
                int total = seq.getTotalForAcid(codon.aminoAcid);
                double pct = (total > 0) ? ((double) count / (double) total * 100.0) : 0.0;
                double rscu = seq.getRSCU(codon);

                pw.printf("%s,%s,%s,%d,%d,%.2f%%,%.2f%n",
                        codon.name(),
                        codon.aminoAcid.fullName,
                        codon.aminoAcid.code,
                        count, total, pct, rscu);

            }
        }catch (IOException e) {
            System.out.println("Error writing " + filename + ": " + e.getMessage());
        }
        System.out.println("Wrote " + filename);
    }

    /**
     * @author Kyl Rodgers
     * Returns RSCU label for given values
     * Catigories ranges from highly unfavored to highly favored
     * @param rscu the RSCU val to categorize
     * @return label as a String
     */
    public static String getCategory(double rscu){
        if(rscu < 0.6) return "Highly Unfavored";
        else if(rscu < 0.9) return "Unfavored";
        else if(rscu <= 1.10) return "Stable";
        else if(rscu <= 1.6) return "Favored";
        else return "Highly Favored";
    }

    /**
     * @author Kyl Rodgers
     * Writes a comparison of replicase and spike RSCU values as a CSV file
     * Includes all info and whether codons shift up or down
     * @param seq the replicase seq obj
     * @param spikeSeq the spike seq obj
     * @param filename name of output CSV file
     */
    public static void writeComparisonCSV(Sequence seq, Sequence spikeSeq, String filename) {
        List<String> categoryOrder = Arrays.asList(
                "Highly Unfavored", "Unfavored", "Stable", "Favored", "Highly Favored");
        try(PrintWriter pw = new PrintWriter(new FileWriter(filename))){
            pw.println("Codon,AA_Name,AA_Code,RSCU_Replicase,RSCU_Spike,RSCU_Diff,RSCU_Pct_Diff,Replicase_Category,Spike_Category,Category_Change");
            for(CODON codon : CODON.values()) {
                double repRSCU = seq.getRSCU(codon);
                double spikeRSCU = spikeSeq.getRSCU(codon);
                double diff = spikeRSCU - repRSCU;
                double pctDiff = (repRSCU != 0.0) ? (diff / repRSCU * 100.0) : 0.0;
                String repCat = getCategory(repRSCU);
                String spikeCat = getCategory(spikeRSCU);

                int repIdx = categoryOrder.indexOf(repCat);
                int spikeIdx = categoryOrder.indexOf(spikeCat);

                String change = "";
                if (spikeIdx > repIdx) change = "UP";
                else if (spikeIdx < repIdx) change = "DOWN";

                pw.printf("%s,%s,%s,%.2f,%.2f,%.2f,%.2f,%s,%s,%s%n",
                        codon.name(),
                        codon.aminoAcid.fullName,
                        codon.aminoAcid.code,
                        repRSCU,
                        spikeRSCU,
                        diff,
                        pctDiff,
                        repCat,
                        spikeCat,
                        change);
            }
        }catch(IOException e) {
            System.out.println("Error writing " + filename + ": " + e.getMessage());
        }
        System.out.println("Wrote " + filename);
    }

    /**
     * @author Kyl Rodgers
     * Writes all spike favored codons into txt file
     * lists all codons shifted up in favorability
     * then does all codons shifted down
     * @param seq the replicase seq obj
     * @param spikeSeq the spike seq obj
     * @param filename name of output text file
     */
    public static void writeSpikeFavoredReport(Sequence seq, Sequence spikeSeq, String filename) {
        List<String> categoryOrder = Arrays.asList(
                "Highly Unfavored", "Unfavored", "Stable", "Favored", "Highly Favored");

        ArrayList<CODON> upCodons = new ArrayList<>();
        ArrayList<CODON> downCodons = new ArrayList<>();

        for(CODON codon : CODON.values()) {
            int repIdx = categoryOrder.indexOf(getCategory(seq.getRSCU(codon)));
            int spikeIdx = categoryOrder.indexOf(getCategory(spikeSeq.getRSCU(codon)));
            if(spikeIdx > repIdx) upCodons.add(codon);
            else if(spikeIdx < repIdx) downCodons.add(codon);
        }
        try(PrintWriter pw = new PrintWriter(new FileWriter(filename))){
            pw.println();
            pw.println("  ==========================================================================  ");
            pw.println("  CODON USAGE BIAS SHIFT REPORT - Replicase vs Spike Protein  ");
            pw.println("  ==========================================================================  ");

            //UP section
            pw.println();
            pw.println("  \u25b2 INCREASED FAVORABILITY (Spike more favored than Replicase");
            pw.println("  --------------------------------------------------------------------------  ");
            pw.printf("  %-8s%-24s%-6s%-22s%-20s%n", "Codon", "Amino Acid", "AA", "Replicase Category", "Spike Category");
            pw.println("  --------------------------------------------------------------------------  ");
            for(CODON codon : upCodons) {
                pw.printf("  %-8s%-24s%-6s%-22s%-20s%n",
                    codon.name(),
                    codon.aminoAcid.fullName,
                    codon.aminoAcid.code,
                    getCategory(seq.getRSCU(codon)),
                    getCategory(spikeSeq.getRSCU(codon)));
            }
            pw.println("  --------------------------------------------------------------------------  ");
            pw.println("  Total codons shifted UP:" + upCodons.size());

            //DOWN section
            pw.println();
            pw.println("  \u25bc DECREASED FAVORABILITY (Spike less favored than Replicase)");
            pw.println("  --------------------------------------------------------------------------  ");
            pw.printf("  %-8s%-24s%-6s%-22s%-20s%n", "Codon", "Amino Acid", "AA", "Replicase Category", "Spike Category");
            pw.println("  --------------------------------------------------------------------------  ");
            for(CODON codon : downCodons) {
                pw.printf("  %-8s%-24s%-6s%-22s%-20s%n",
                        codon.name(),
                        codon.aminoAcid.fullName,
                        codon.aminoAcid.code,
                        getCategory(seq.getRSCU(codon)),
                        getCategory(spikeSeq.getRSCU(codon)));
            }
            pw.println("  --------------------------------------------------------------------------  ");
            pw.println("  Total codons shifted DOWN:" + downCodons.size());

        } catch(IOException e){
            System.out.println("Error writing " + filename + ": " + e.getMessage());
        }
        System.out.println("Wrote " + filename);
    }
}