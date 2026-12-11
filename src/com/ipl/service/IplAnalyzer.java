package com.ipl.service;

import com.ipl.model.Delivery;
import com.ipl.model.Match;
import com.ipl.model.Player;
import com.ipl.model.Team;
import com.ipl.util.CsvReader;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Loads the four IPL CSV files and computes batting, bowling and team
 * statistics from them with Java Streams. Every number here comes from
 * actually reading and aggregating the data - nothing is hardcoded.
 *
 * <p>Two data quirks are handled explicitly (both are documented in the
 * code where they are used):</p>
 * <ul>
 *   <li><b>Franchise renames.</b> The raw files use a team's name as it was
 *       in that season, so Royal Challengers appear as both "Royal
 *       Challengers Bangalore" (2008-2025) and "Royal Challengers
 *       Bengaluru" (2026). The names are normalised to the current
 *       franchise name so one team is not split into two rows.</li>
 *   <li><b>Missing stage values.</b> The 2024 rows have no {@code stage}
 *       value at all, so the season's Final cannot be found by stage.
 *       The champion is therefore the winner of the season's last match
 *       by date (the Final is always the last match), preferring a row
 *       whose stage is "Final" when one exists.</li>
 * </ul>
 */
public class IplAnalyzer {

    /** Wicket kinds that are NOT credited to the bowler (Purple Cap rule). */
    private static final Set<String> NON_BOWLER_WICKETS = Set.of(
            "run out", "retired hurt", "retired out", "obstructing the field");

    /**
     * Franchise renames over the years. The raw data keeps the name a team
     * played under in that season; for display and counting we use the
     * current name, exactly as the Power BI dashboard's cleaning step did.
     *
     * <p>Note: the source data itself merged the defunct Deccan Chargers
     * (2008-2012) into Sunrisers Hyderabad - there is no "Deccan
     * Chargers" row anywhere in the files, and SRH's 2008-2012 wins are
     * really the Chargers' 29 wins. That is a quirk of the source data,
     * not of this program: the totals below faithfully reproduce what
     * the files say.</p>
     */
    private static final Map<String, String> TEAM_RENAMES = Map.of(
            "Royal Challengers Bangalore", "Royal Challengers Bengaluru",
            "Kings XI Punjab", "Punjab Kings",
            "Delhi Daredevils", "Delhi Capitals",
            "Rising Pune Supergiants", "Rising Pune Supergiant");

    private final List<Match> matches;
    private final List<Delivery> deliveries;
    private final List<Player> players;
    private final List<Team> teams;

    /** Loads all four CSV files from the {@code data} folder. */
    public IplAnalyzer(Path dataFolder) throws IOException {
        this.matches = loadMatches(dataFolder.resolve("ipl_matches_data.csv"));
        this.deliveries = loadDeliveries(dataFolder.resolve("ball_by_ball_data.csv"));
        this.players = loadPlayers(dataFolder.resolve("players_data.csv"));
        this.teams = loadTeams(dataFolder.resolve("teams_data.csv"));
    }

    /** Convenience constructor: data lives in {@code ./data} next to the run. */
    public IplAnalyzer() throws IOException {
        this(Paths.get("data"));
    }

    // ------------------------------------------------------------------
    // Loading
    // ------------------------------------------------------------------

    private static Map<String, Integer> headerIndex(String[] headerRow) {
        Map<String, Integer> header = new HashMap<>();
        for (int i = 0; i < headerRow.length; i++) {
            header.put(headerRow[i].trim(), i);
        }
        return header;
    }

    private static List<Match> loadMatches(Path path) throws IOException {
        List<String[]> rows = CsvReader.read(path);
        Map<String, Integer> header = headerIndex(rows.get(0));
        List<Match> out = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            if (rows.get(i).length == 0) {
                continue;
            }
            out.add(Match.fromRow(header, rows.get(i)));
        }
        return out;
    }

    private static List<Delivery> loadDeliveries(Path path) throws IOException {
        List<String[]> rows = CsvReader.read(path);
        Map<String, Integer> header = headerIndex(rows.get(0));
        List<Delivery> out = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            if (rows.get(i).length == 0) {
                continue;
            }
            out.add(Delivery.fromRow(header, rows.get(i)));
        }
        return out;
    }

    private static List<Player> loadPlayers(Path path) throws IOException {
        List<String[]> rows = CsvReader.read(path);
        Map<String, Integer> header = headerIndex(rows.get(0));
        List<Player> out = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            if (rows.get(i).length == 0) {
                continue;
            }
            out.add(Player.fromRow(header, rows.get(i)));
        }
        return out;
    }

    private static List<Team> loadTeams(Path path) throws IOException {
        List<String[]> rows = CsvReader.read(path);
        Map<String, Integer> header = headerIndex(rows.get(0));
        List<Team> out = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            if (rows.get(i).length == 0) {
                continue;
            }
            out.add(Team.fromRow(header, rows.get(i)));
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Counts
    // ------------------------------------------------------------------

    public int getMatchCount() {
        return matches.size();
    }

    public int getDeliveryCount() {
        return deliveries.size();
    }

    public int getPlayerCount() {
        return players.size();
    }

    public int getTeamCount() {
        return teams.size();
    }

    /** Seasons present in the data, e.g. 2008..2026. */
    public List<Integer> getSeasons() {
        return matches.stream()
                .map(Match::getSeason)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Current franchise name for a team (old names are renamed). */
    public static String normalizeTeamName(String name) {
        if (name == null) {
            return "";
        }
        return TEAM_RENAMES.getOrDefault(name.trim(), name.trim());
    }

    /** Sorts (name, value) pairs by value descending, then name ascending. */
    private static List<Map.Entry<String, Long>> topEntries(
            Map<String, Long> counts, int limit) {
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /** True when this dismissal counts as a bowler's wicket. */
    private static boolean isBowlerWicket(Delivery delivery) {
        if (!delivery.isWicket()) {
            return false;
        }
        String kind = delivery.getWicketKind() == null
                ? "" : delivery.getWicketKind().trim().toLowerCase();
        return !NON_BOWLER_WICKETS.contains(kind);
    }

    // ------------------------------------------------------------------
    // Batting
    // ------------------------------------------------------------------

    /** Top run scorers across all seasons. */
    public List<Map.Entry<String, Long>> topRunScorers(int limit) {
        Map<String, Long> runs = deliveries.stream()
                .collect(Collectors.groupingBy(
                        Delivery::getBatter,
                        Collectors.summingLong(Delivery::getBatterRuns)));
        return topEntries(runs, limit);
    }

    /** Top run scorers in one season (the Orange Cap race). */
    public List<Map.Entry<String, Long>> topRunScorers(int season, int limit) {
        Map<String, Long> runs = deliveries.stream()
                .filter(d -> d.getSeason() == season)
                .collect(Collectors.groupingBy(
                        Delivery::getBatter,
                        Collectors.summingLong(Delivery::getBatterRuns)));
        return topEntries(runs, limit);
    }

    /**
     * Top boundary hitters: how many times a batter scored exactly
     * {@code boundaryRuns} (4 for fours, 6 for sixes) off one ball.
     * Pass {@code season = 0} for all seasons.
     */
    public List<Map.Entry<String, Long>> topBoundaryScorers(
            int season, int boundaryRuns, int limit) {
        Map<String, Long> counts = deliveries.stream()
                .filter(d -> season == 0 || d.getSeason() == season)
                .filter(d -> d.getBatterRuns() == boundaryRuns)
                .collect(Collectors.groupingBy(
                        Delivery::getBatter, Collectors.counting()));
        return topEntries(counts, limit);
    }

    // ------------------------------------------------------------------
    // Bowling
    // ------------------------------------------------------------------

    /** Top wicket takers across all seasons (the Purple Cap race). */
    public List<Map.Entry<String, Long>> topWicketTakers(int limit) {
        Map<String, Long> wickets = deliveries.stream()
                .filter(IplAnalyzer::isBowlerWicket)
                .collect(Collectors.groupingBy(
                        Delivery::getBowler, Collectors.counting()));
        return topEntries(wickets, limit);
    }

    /** Top wicket takers in one season. */
    public List<Map.Entry<String, Long>> topWicketTakers(int season, int limit) {
        Map<String, Long> wickets = deliveries.stream()
                .filter(d -> d.getSeason() == season)
                .filter(IplAnalyzer::isBowlerWicket)
                .collect(Collectors.groupingBy(
                        Delivery::getBowler, Collectors.counting()));
        return topEntries(wickets, limit);
    }

    // ------------------------------------------------------------------
    // Teams
    // ------------------------------------------------------------------

    /** Most wins by team across all seasons. */
    public List<Map.Entry<String, Long>> mostWinsByTeam(int limit) {
        Map<String, Long> wins = matches.stream()
                .filter(Match::hasWinner)
                .collect(Collectors.groupingBy(
                        m -> normalizeTeamName(m.getMatchWinner()),
                        Collectors.counting()));
        return topEntries(wins, limit);
    }

    // ------------------------------------------------------------------
    // Season summary
    // ------------------------------------------------------------------

    /** One season's headline numbers. */
    public static class SeasonSummary {
        private final int season;
        private final int matchesPlayed;
        private final String champion;
        private final String runnerUp;
        private final String orangeCap;
        private final long orangeCapRuns;
        private final String purpleCap;
        private final long purpleCapWickets;

        public SeasonSummary(int season, int matchesPlayed, String champion,
                             String runnerUp, String orangeCap, long orangeCapRuns,
                             String purpleCap, long purpleCapWickets) {
            this.season = season;
            this.matchesPlayed = matchesPlayed;
            this.champion = champion;
            this.runnerUp = runnerUp;
            this.orangeCap = orangeCap;
            this.orangeCapRuns = orangeCapRuns;
            this.purpleCap = purpleCap;
            this.purpleCapWickets = purpleCapWickets;
        }

        public int getSeason() {
            return season;
        }

        public int getMatchesPlayed() {
            return matchesPlayed;
        }

        public String getChampion() {
            return champion;
        }

        public String getRunnerUp() {
            return runnerUp;
        }

        public String getOrangeCap() {
            return orangeCap;
        }

        public long getOrangeCapRuns() {
            return orangeCapRuns;
        }

        public String getPurpleCap() {
            return purpleCap;
        }

        public long getPurpleCapWickets() {
            return purpleCapWickets;
        }
    }

    /** The Final of a season: the match whose stage is "Final", or - when a
     * season has no stage values at all (2024) - the season's last match by
     * date, which is always the Final. */
    private Match findFinal(int season) {
        List<Match> seasonMatches = matches.stream()
                .filter(m -> m.getSeason() == season)
                .collect(Collectors.toList());
        if (seasonMatches.isEmpty()) {
            return null;
        }
        return seasonMatches.stream()
                .filter(m -> "final".equalsIgnoreCase(m.getStage()))
                .findFirst()
                .orElseGet(() -> seasonMatches.stream()
                        .max(Comparator.comparing(Match::getMatchDate)
                                .thenComparingLong(Match::getMatchId))
                        .orElse(null));
    }

    /** Headline numbers for one season: matches, champion, runner-up,
     * Orange Cap and Purple Cap. */
    public SeasonSummary seasonSummary(int season) {
        List<Match> seasonMatches = matches.stream()
                .filter(m -> m.getSeason() == season)
                .collect(Collectors.toList());

        String champion = "";
        String runnerUp = "";
        Match finalMatch = findFinal(season);
        if (finalMatch != null && finalMatch.hasWinner()) {
            champion = normalizeTeamName(finalMatch.getMatchWinner());
            String team1 = normalizeTeamName(finalMatch.getTeam1());
            String team2 = normalizeTeamName(finalMatch.getTeam2());
            runnerUp = team1.equals(champion) ? team2 : team1;
        }

        List<Map.Entry<String, Long>> orange = topRunScorers(season, 1);
        List<Map.Entry<String, Long>> purple = topWicketTakers(season, 1);

        return new SeasonSummary(
                season,
                seasonMatches.size(),
                champion,
                runnerUp,
                orange.isEmpty() ? "" : orange.get(0).getKey(),
                orange.isEmpty() ? 0 : orange.get(0).getValue(),
                purple.isEmpty() ? "" : purple.get(0).getKey(),
                purple.isEmpty() ? 0 : purple.get(0).getValue());
    }
}
