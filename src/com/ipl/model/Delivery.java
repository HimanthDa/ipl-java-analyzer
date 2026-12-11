package com.ipl.model;

import java.util.Map;

/**
 * One row of {@code ball_by_ball_data.csv} - a single delivery.
 * Only the columns the analyzer needs are stored.
 */
public class Delivery {

    private final int season;
    private final long matchId;
    private final String batter;
    private final String bowler;
    private final String teamBatting;
    private final String teamBowling;
    private final int batterRuns;
    private final int totalRuns;
    private final boolean wicket;
    private final String wicketKind; // e.g. "caught", "bowled", "run out", or blank
    private final boolean superOver;
    private final int innings;

    public Delivery(int season, long matchId, String batter, String bowler,
                    String teamBatting, String teamBowling, int batterRuns,
                    int totalRuns, boolean wicket, String wicketKind,
                    boolean superOver, int innings) {
        this.season = season;
        this.matchId = matchId;
        this.batter = batter;
        this.bowler = bowler;
        this.teamBatting = teamBatting;
        this.teamBowling = teamBowling;
        this.batterRuns = batterRuns;
        this.totalRuns = totalRuns;
        this.wicket = wicket;
        this.wicketKind = wicketKind;
        this.superOver = superOver;
        this.innings = innings;
    }

    /** Builds a Delivery from one CSV row. Columns are looked up by header name. */
    public static Delivery fromRow(Map<String, Integer> header, String[] row) {
        return new Delivery(
                Match.parseInt(Match.value(header, row, "season_id")),
                Match.parseLong(Match.value(header, row, "match_id")),
                Match.value(header, row, "batter"),
                Match.value(header, row, "bowler"),
                Match.value(header, row, "team_batting"),
                Match.value(header, row, "team_bowling"),
                Match.parseInt(Match.value(header, row, "batter_runs")),
                Match.parseInt(Match.value(header, row, "total_runs")),
                "1".equals(Match.value(header, row, "is_wicket")),
                Match.value(header, row, "wicket_kind"),
                "1".equals(Match.value(header, row, "is_super_over")),
                Match.parseInt(Match.value(header, row, "innings")));
    }

    public int getSeason() {
        return season;
    }

    public long getMatchId() {
        return matchId;
    }

    public String getBatter() {
        return batter;
    }

    public String getBowler() {
        return bowler;
    }

    public String getTeamBatting() {
        return teamBatting;
    }

    public String getTeamBowling() {
        return teamBowling;
    }

    public int getBatterRuns() {
        return batterRuns;
    }

    public int getTotalRuns() {
        return totalRuns;
    }

    public boolean isWicket() {
        return wicket;
    }

    public String getWicketKind() {
        return wicketKind;
    }

    public boolean isSuperOver() {
        return superOver;
    }

    public int getInnings() {
        return innings;
    }
}
