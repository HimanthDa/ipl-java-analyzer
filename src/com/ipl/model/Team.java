package com.ipl.model;

import java.util.Map;

/**
 * One row of {@code teams_data.csv} - a single team.
 */
public class Team {

    private final int teamId;
    private final String teamName;
    private final String teamNameShort;

    public Team(int teamId, String teamName, String teamNameShort) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.teamNameShort = teamNameShort;
    }

    /** Builds a Team from one CSV row. Columns are looked up by header name. */
    public static Team fromRow(Map<String, Integer> header, String[] row) {
        return new Team(
                Match.parseInt(Match.value(header, row, "team_id")),
                Match.value(header, row, "team_name"),
                Match.value(header, row, "team_name_short"));
    }

    public int getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public String getTeamNameShort() {
        return teamNameShort;
    }
}
