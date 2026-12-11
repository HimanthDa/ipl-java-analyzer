package com.ipl.model;

import java.util.Map;

/**
 * One row of {@code players_data.csv} - a single player.
 * Only the columns the analyzer needs are stored.
 */
public class Player {

    private final int playerId;
    private final String playerName; // short name used in the data, e.g. "V Kohli"
    private final String batStyle;
    private final String bowlStyle;
    private final String fullName;

    public Player(int playerId, String playerName, String batStyle,
                  String bowlStyle, String fullName) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.batStyle = batStyle;
        this.bowlStyle = bowlStyle;
        this.fullName = fullName;
    }

    /** Builds a Player from one CSV row. Columns are looked up by header name. */
    public static Player fromRow(Map<String, Integer> header, String[] row) {
        return new Player(
                Match.parseInt(Match.value(header, row, "player_id")),
                Match.value(header, row, "player_name"),
                Match.value(header, row, "bat_style"),
                Match.value(header, row, "bowl_style"),
                Match.value(header, row, "player_full_name"));
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getBatStyle() {
        return batStyle;
    }

    public String getBowlStyle() {
        return bowlStyle;
    }

    public String getFullName() {
        return fullName;
    }
}
