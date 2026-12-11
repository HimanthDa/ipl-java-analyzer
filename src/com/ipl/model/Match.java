package com.ipl.model;

import java.util.Map;

/**
 * One row of {@code ipl_matches_data.csv} - a single IPL match.
 * Only the columns the analyzer needs are stored; the rest are ignored.
 */
public class Match {

    private final long matchId;
    private final int season;
    private final String matchDate; // ISO date, e.g. "2026-05-31"
    private final String city;
    private final String venue;
    private final String team1;
    private final String team2;
    private final String tossWinner;
    private final String tossDecision;
    private final String matchWinner; // blank for tied / no-result matches
    private final String stage; // e.g. "Final", "Qualifier 1", or blank

    public Match(long matchId, int season, String matchDate, String city,
                 String venue, String team1, String team2, String tossWinner,
                 String tossDecision, String matchWinner, String stage) {
        this.matchId = matchId;
        this.season = season;
        this.matchDate = matchDate;
        this.city = city;
        this.venue = venue;
        this.team1 = team1;
        this.team2 = team2;
        this.tossWinner = tossWinner;
        this.tossDecision = tossDecision;
        this.matchWinner = matchWinner;
        this.stage = stage;
    }

    /** Builds a Match from one CSV row. Columns are looked up by header name. */
    public static Match fromRow(Map<String, Integer> header, String[] row) {
        return new Match(
                parseLong(value(header, row, "match_id")),
                parseInt(value(header, row, "season")),
                value(header, row, "match_date"),
                value(header, row, "city"),
                value(header, row, "venue"),
                value(header, row, "team1"),
                value(header, row, "team2"),
                value(header, row, "toss_winner"),
                value(header, row, "toss_decision"),
                value(header, row, "match_winner"),
                value(header, row, "stage"));
    }

    /** Reads a column by name; returns "" when the column or value is missing. */
    static String value(Map<String, Integer> header, String[] row, String column) {
        Integer index = header.get(column);
        if (index == null || index >= row.length) {
            return "";
        }
        return row[index] == null ? "" : row[index].trim();
    }

    /** Parses an integer, treating a blank value as 0. */
    static int parseInt(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Parses a long, treating a blank value as 0. */
    static long parseLong(String text) {
        if (text == null || text.isBlank()) {
            return 0L;
        }
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    public long getMatchId() {
        return matchId;
    }

    public int getSeason() {
        return season;
    }

    public String getMatchDate() {
        return matchDate;
    }

    public String getCity() {
        return city;
    }

    public String getVenue() {
        return venue;
    }

    public String getTeam1() {
        return team1;
    }

    public String getTeam2() {
        return team2;
    }

    public String getTossWinner() {
        return tossWinner;
    }

    public String getTossDecision() {
        return tossDecision;
    }

    public String getMatchWinner() {
        return matchWinner;
    }

    public String getStage() {
        return stage;
    }

    /** True when the match produced a winner (not a tie or no-result). */
    public boolean hasWinner() {
        return matchWinner != null && !matchWinner.isBlank();
    }
}
