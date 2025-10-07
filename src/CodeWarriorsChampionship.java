import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Scanner;

public class CodeWarriorsChampionship{

    // Inner class to hold team data
    static class Team {
        String name;
        double[] scores; // length 5
        double total;
        double average;
        double range; // max - min

        Team(String name, double[] scores) {
            this.name = name;
            this.scores = scores;
            computeAggregates();
        }

        void computeAggregates() {
            double sum = 0;
            double max = Double.NEGATIVE_INFINITY;
            double min = Double.POSITIVE_INFINITY;
            // nested loop example is satisfied elsewhere; here we use a simple loop
            for (int i = 0; i < scores.length; i++) {
                sum += scores[i]; // augmented assignment
                if (scores[i] > max) max = scores[i];
                if (scores[i] < min) min = scores[i];
            }
            this.total = sum;
            this.average = sum / (double) scores.length; // type casting example
            this.range = max - min;
        }
    }

    // Main container for teams
    static ArrayList<Team> teams = new ArrayList<>();

    public static void main(String[] args) {
        inputTournamentData();
        // Display stats for each team
        for (Team t : teams) {
            displayStats(t); // overloaded method call
        }

        determineWinners();
        specialAwards();
        // Example: show predicted next score for each team
        System.out.println("\n--- Prediksi skor berikutnya untuk tiap tim (BONUS) ---");
        for (Team t : teams) {
            double pred = predictNextScore(t.scores);
            System.out.printf("%s -> Prediksi: %.2f%n", t.name, pred);
        }
    }

    // =========================
    // A. INPUT DATA TURNAMEN
    // =========================
    public static void inputTournamentData() {
        Scanner sc = new Scanner(System.in);
        int numTeams = 0;

        // Request number of teams with validation loop (must be between 3 and 10)
        while (true) {
            System.out.print("Masukkan jumlah tim (3-10): ");
            if (!sc.hasNextInt()) {
                System.out.println("Input harus angka. Coba lagi.");
                sc.next(); // discard
                continue;
            }
            numTeams = sc.nextInt();
            // short-circuit evaluation example: ensure in range
            if (numTeams >= 3 && numTeams <= 10) break;
            System.out.println("Invalid! Must be between 3-10.");
        }

        sc.nextLine(); // consume newline

        // For each team, ask name and 5 scores with validation
        for (int i = 0; i < numTeams; i++) {
            System.out.printf("\n--- Team %d ---\n", i + 1);
            System.out.print("Team name: ");
            String name = sc.nextLine().trim();
            while (name.isEmpty()) {
                System.out.println("Nama tim tidak boleh kosong. Masukkan lagi:");
                name = sc.nextLine().trim();
            }

            System.out.print("Enter 5 match scores (0-100):\n");
            double[] scores = new double[5];

            for (int j = 0; j < 5; j++) {
                while (true) {
                    System.out.printf("  Match %d: ", j + 1);
                    if (!sc.hasNextDouble()) {
                        System.out.println("Input harus angka (0-100). Coba lagi.");
                        sc.next(); // buang input yang salah
                        continue;
                    }

                    double score = sc.nextDouble();
                    if (score < 0 || score > 100) {
                        System.out.println("Nilai harus antara 0-100. Coba lagi.");
                        continue;
                    }

                    scores[j] = score;
                    break; // keluar dari while setelah input valid
                }
            }
            sc.nextLine(); // bersihkan buffer setelah input angka

            Team team = new Team(name, scores);
            teams.add(team);
        }

        System.out.println("\nData turnamen berhasil diinput.\n");
    }

    // =========================
    // B. ANALISIS STATISTIK TIM
    // =========================
    /**
     * Menghitung stats untuk satu tim — rata-rata, max, min, status performa, konsistensi.
     * Menggunakan loops (tidak menggunakan built-in streams).
     * Returns formatted string.
     */
    public static String calculateTeamStats(String teamName, double[] scores) {
        double sum = 0.0;
        double max = Double.NEGATIVE_INFINITY;
        double min = Double.POSITIVE_INFINITY;

        // nested loop requirement: we'll use nested loop in another function; but here we still use a loop.
        for (int i = 0; i < scores.length; i++) {
            sum += scores[i]; // augmented assignment
            if (scores[i] > max) max = scores[i];
            if (scores[i] < min) min = scores[i];
        }
        double average = sum / (double) scores.length; // type casting

        String performanceStatus = (average >= 85) ? "OUTSTANDING"
                : (average >= 70) ? "EXCELLENT"
                : (average >= 60) ? "GOOD"
                : "NEEDS IMPROVEMENT"; // ternary chain

        double range = max - min;
        String consistency;
        if (range <= 15) consistency = "HIGHLY CONSISTENT";
        else if (range <= 30) consistency = "CONSISTENT";
        else consistency = "INCONSISTENT";

        // Build result string
        StringBuilder sb = new StringBuilder();
        sb.append("Team: ").append(teamName).append("\n");
        sb.append(String.format("Average: %.2f%n", average));
        sb.append(String.format("Highest score: %.2f%n", max));
        sb.append(String.format("Lowest score: %.2f%n", min));
        sb.append("Performance status: ").append(performanceStatus).append("\n");
        sb.append(String.format("Range: %.2f (%s)%n", range, consistency));

        return sb.toString();
    }

    // Overloaded displayStats methods (method overloading requirement)
    public static void displayStats(Team team) {
        String stats = calculateTeamStats(team.name, team.scores);
        displayStats(team.name, stats); // call the other overloaded method
    }

    public static void displayStats(String teamName, String stats) {
        System.out.println("=== Stats ===");
        System.out.println(stats);
    }

    // =========================
    // C. PENENTUAN PEMENANG & RANKING
    // =========================
    public static void determineWinners() {
        // Recompute aggregates to be safe
        for (Team t : teams) t.computeAggregates();

        // Sort teams by total descending
        Collections.sort(teams, new Comparator<Team>() {
            @Override
            public int compare(Team a, Team b) {
                // descending by total
                return Double.compare(b.total, a.total);
            }
        });

        System.out.println("\n=== TOP 3 ===");
        String[] medal = {"🥇 Champion: ", "🥈 Runner Up: ", "🥉 Third Place: "};
        for (int i = 0; i < Math.min(3, teams.size()); i++) {
            Team t = teams.get(i);
            System.out.printf("%s%s - Total: %.2f - Average: %.2f%n",
                    medal[i], t.name, t.total, t.average);
        }
    }

    // =========================
    // D. PENGHARGAAN KHUSUS
    // =========================
    public static void specialAwards() {
        System.out.println("\n--- Penghargaan Khusus ---");

        // Most Improved Team: largest (last - first) positive
        String mostImprovedName = null;
        double bestImprovement = 0.0;
        for (Team t : teams) {
            double diff = t.scores[t.scores.length - 1] - t.scores[0];
            // conditional: only consider positive increase
            if (diff > bestImprovement) {
                bestImprovement = diff;
                mostImprovedName = t.name;
            }
        }
        if (mostImprovedName != null) {
            System.out.printf("Most Improved Team: %s (Improvement: %.2f)%n", mostImprovedName, bestImprovement);
        } else {
            System.out.println("Most Improved Team: Tidak ada peningkatan positif pada tim manapun.");
        }

        // Comeback King:
        // A team that has the lowest score among first 3 matches, but highest among last 2 matches.
        // We'll interpret "lowest in 3 first matches" meaning: the team's average of first 3 is the lowest among all teams' first-3 averages,
        // AND the team's average of last 2 is the highest among all teams' last-2 averages.
        // Another interpretation is "had the single lowest score in first 3 matches but highest in last 2" -> we'll use averages for robustness.
        double minFirst3Avg = Double.POSITIVE_INFINITY;
        double maxLast2Avg = Double.NEGATIVE_INFINITY;
        for (Team t : teams) {
            double sumFirst3 = 0;
            for (int i = 0; i < 3; i++) sumFirst3 += t.scores[i];
            double avgFirst3 = sumFirst3 / 3.0;
            double sumLast2 = t.scores[3] + t.scores[4];
            double avgLast2 = sumLast2 / 2.0;
            if (avgFirst3 < minFirst3Avg) minFirst3Avg = avgFirst3;
            if (avgLast2 > maxLast2Avg) maxLast2Avg = avgLast2;
        }

        ArrayList<String> comebackCandidates = new ArrayList<>();
        for (Team t : teams) {
            double sumFirst3 = 0;
            for (int i = 0; i < 3; i++) sumFirst3 += t.scores[i];
            double avgFirst3 = sumFirst3 / 3.0;
            double sumLast2 = t.scores[3] + t.scores[4];
            double avgLast2 = sumLast2 / 2.0;
            // short-circuit example: check both conditions (==) but ensure both comparisons are meaningful
            if (avgFirst3 == minFirst3Avg && avgLast2 == maxLast2Avg) {
                comebackCandidates.add(t.name);
            }
        }

        if (!comebackCandidates.isEmpty()) {
            System.out.print("Comeback King: ");
            System.out.println(String.join(", ", comebackCandidates));
        } else {
            System.out.println("Comeback King: Tidak ditemukan tim yang memenuhi kriteria comeback.");
        }

        // Consistency Master: smallest range
        String consistencyMaster = null;
        double bestRange = Double.POSITIVE_INFINITY;
        for (Team t : teams) {
            if (t.range < bestRange) {
                bestRange = t.range;
                consistencyMaster = t.name;
            }
        }
        if (consistencyMaster != null) {
            System.out.printf("Consistency Master: %s (Range: %.2f)%n", consistencyMaster, bestRange);
        } else {
            System.out.println("Consistency Master: Tidak ada data.");
        }
    }

    // =========================
    // E. BONUS: PREDIKSI SKOR BERIKUTNYA
    // =========================
    /**
     * Predict next score using average change between consecutive matches.
     * If prediction < 0 => 0; if >100 => 100. Return with 2 decimals rounding.
     */
    public static double predictNextScore(double[] scores) {
        if (scores == null || scores.length < 2) return scores == null ? 0.0 : scores[scores.length - 1];

        double sumChanges = 0.0;
        for (int i = 1; i < scores.length; i++) {
            sumChanges += (scores[i] - scores[i - 1]); // augmented assignment style earlier
        }
        double avgChange = sumChanges / (double) (scores.length - 1); // type casting

        double prediction = scores[scores.length - 1] + avgChange;

        // clamp
        if (prediction < 0) prediction = 0;
        if (prediction > 100) prediction = 100;

        // Round to 2 decimals using casting (as required)
        prediction = (double) Math.round(prediction * 100.0) / 100.0; // type casting + math

        return prediction;
    }

    // ================
    // Additional helper (if needed) - demonstrates nested loop usage
    // ================
    /**
     * Example nested loop method to demonstrate nested loop requirement:
     * prints a small matrix of all teams' scores (teams x matches)
     */
    public static void printScoreMatrix() {
        System.out.println("\n--- Score Matrix (teams x matches) ---");
        for (int i = 0; i < teams.size(); i++) {
            Team t = teams.get(i);
            System.out.printf("%s: ", t.name);
            for (int j = 0; j < t.scores.length; j++) {
                System.out.printf("%.2f ", t.scores[j]);
            }
            System.out.println();
        }
    }
}
