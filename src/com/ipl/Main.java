package com.ipl;

import com.ipl.service.IplAnalyzer;
import com.ipl.service.IplAnalyzer.SeasonSummary;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Menu-driven command line interface for the IPL Stats Analyzer.
 *
 * <p>Run it with no arguments for the interactive menu, or with
 * {@code --all} to print every report at once (useful for checking the
 * numbers or saving the output to a file).</p>
 */
public class Main {

    private static final int DEFAULT_SEASON = 2026;

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("  IPL Stats Analyzer  (2008 - 2026)");
        System.out.println("==============================================");

        IplAnalyzer analyzer;
        try {
            analyzer = new IplAnalyzer();
        } catch (IOException e) {
            System.out.println("Could not load the data files from ./data");
            System.out.println("Make sure you run this from the project folder.");
            System.out.println("Error: " + e.getMessage());
            return;
        }

        System.out.println("Loaded: " + analyzer.getMatchCount() + " matches, "
                + analyzer.getDeliveryCount() + " deliveries, "
                + analyzer.getPlayerCount() + " players, "
                + analyzer.getTeamCount() + " teams.");
        System.out.println("Seasons: " + analyzer.getSeasons().get(0)
                + " - " + analyzer.getSeasons().get(analyzer.getSeasons().size() - 1));
        System.out.println();

        // Non-interactive mode: print every report and exit.
        if (args.length > 0 && "--all".equals(args[0])) {
            runAll(analyzer);
            return;
        }

        runMenu(analyzer);
    }

    // ------------------------------------------------------------------
    // Interactive menu
    // ------------------------------------------------------------------

    private static void runMenu(IplAnalyzer analyzer) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("---- Menu ----");
            System.out.println("1. Top 10 run scorers (all seasons)");
            System.out.println("2. Orange Cap - top run scorer by season");
            System.out.println("3. Most fours (top 10)");
            System.out.println("4. Most sixes (top 10)");
            System.out.println("5. Top 10 wicket takers (Purple Cap, all seasons)");
            System.out.println("6. Most wins by team (top 10)");
            System.out.println("7. Season summary");
            System.out.println("8. Run all reports");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            System.out.println();

            switch (choice) {
                case "1":
                    printRankedTable("Top 10 Run Scorers (All Seasons)",
                            analyzer.topRunScorers(10), "Runs");
                    break;
                case "2": {
                    int season = askSeason(scanner);
                    printRankedTable("Orange Cap " + season + " - Top 10 Run Scorers",
                            analyzer.topRunScorers(season, 10), "Runs");
                    break;
                }
                case "3": {
                    int season = askSeasonOrAll(scanner, "fours");
                    String title = season == 0
                            ? "Most Fours (All Seasons)"
                            : "Most Fours " + season;
                    printRankedTable(title,
                            analyzer.topBoundaryScorers(season, 4, 10), "Fours");
                    break;
                }
                case "4": {
                    int season = askSeasonOrAll(scanner, "sixes");
                    String title = season == 0
                            ? "Most Sixes (All Seasons)"
                            : "Most Sixes " + season;
                    printRankedTable(title,
                            analyzer.topBoundaryScorers(season, 6, 10), "Sixes");
                    break;
                }
                case "5":
                    printRankedTable("Top 10 Wicket Takers (All Seasons)",
                            analyzer.topWicketTakers(10), "Wickets");
                    break;
                case "6":
                    printRankedTable("Most Wins by Team (All Seasons)",
                            analyzer.mostWinsByTeam(10), "Wins");
                    break;
                case "7": {
                    int season = askSeason(scanner);
                    printSeasonSummary(analyzer.seasonSummary(season));
                    break;
                }
                case "8":
                    runAll(analyzer);
                    break;
                case "0":
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please choose 0-8.");
                    System.out.println();
                    break;
            }
        }
        scanner.close();
    }

    /** Asks for a season year; Enter gives the default (2026). */
    private static int askSeason(Scanner scanner) {
        System.out.print("Season year [" + DEFAULT_SEASON + "]: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return DEFAULT_SEASON;
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Not a number - using " + DEFAULT_SEASON + ".");
            return DEFAULT_SEASON;
        }
    }

    /** Asks for a season year; Enter means all seasons (returns 0). */
    private static int askSeasonOrAll(Scanner scanner, String what) {
        System.out.print("Season year for " + what + " (Enter = all seasons): ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Not a number - using all seasons.");
            return 0;
        }
    }

    // ------------------------------------------------------------------
    // "Run all" report
    // ------------------------------------------------------------------

    private static void runAll(IplAnalyzer analyzer) {
        printRankedTable("Top 10 Run Scorers (All Seasons)",
                analyzer.topRunScorers(10), "Runs");
        printRankedTable("Top 10 Wicket Takers (All Seasons)",
                analyzer.topWicketTakers(10), "Wickets");
        printRankedTable("Most Fours (All Seasons)",
                analyzer.topBoundaryScorers(0, 4, 10), "Fours");
        printRankedTable("Most Sixes (All Seasons)",
                analyzer.topBoundaryScorers(0, 6, 10), "Sixes");
        printRankedTable("Most Wins by Team (All Seasons)",
                analyzer.mostWinsByTeam(10), "Wins");
        printRankedTable("Most Fours 2026",
                analyzer.topBoundaryScorers(2026, 4, 5), "Fours");
        printRankedTable("Most Sixes 2026",
                analyzer.topBoundaryScorers(2026, 6, 5), "Sixes");
        printSeasonSummary(analyzer.seasonSummary(2026));
        printSeasonSummary(analyzer.seasonSummary(2025));
        printSeasonSummary(analyzer.seasonSummary(2024));
    }

    // ------------------------------------------------------------------
    // Printing
    // ------------------------------------------------------------------

    /** Prints a ranked list as a neat table. */
    private static void printRankedTable(
            String title, List<Map.Entry<String, Long>> entries, String valueHeader) {
        System.out.println("--- " + title + " ---");
        System.out.printf("%-5s %-30s %s%n", "Rank", "Player / Team", valueHeader);
        System.out.println("------------------------------------------------");
        int rank = 1;
        for (Map.Entry<String, Long> entry : entries) {
            System.out.printf("%-5d %-30s %d%n", rank, entry.getKey(), entry.getValue());
            rank++;
        }
        System.out.println();
    }

    /** Prints one season's headline numbers. */
    private static void printSeasonSummary(SeasonSummary summary) {
        System.out.println("--- Season Summary " + summary.getSeason() + " ---");
        System.out.println("Matches played : " + summary.getMatchesPlayed());
        System.out.println("Champion       : " + summary.getChampion());
        System.out.println("Runner-up      : " + summary.getRunnerUp());
        System.out.println("Orange Cap     : " + summary.getOrangeCap()
                + " (" + summary.getOrangeCapRuns() + " runs)");
        System.out.println("Purple Cap     : " + summary.getPurpleCap()
                + " (" + summary.getPurpleCapWickets() + " wickets)");
        System.out.println();
    }
}
