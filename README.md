# IPL Stats Analyzer

A menu-driven Java program that analyses 19 seasons of Indian Premier League
data (2008–2026) and prints batting, bowling and team leaderboards — Orange
Cap, Purple Cap, most fours and sixes, most wins by team, and a season
summary with the champion and runner-up.

Everything is computed by actually reading and aggregating the CSV files.
No numbers are hardcoded.

## What it does

| Report | What it computes |
| --- | --- |
| Top 10 run scorers (all seasons) | Total `batter_runs` grouped by batter |
| Orange Cap by season | Top run scorer in a season you choose (default 2026) |
| Most fours / most sixes | Deliveries where `batter_runs` is 4 or 6, top 10 |
| Top 10 wicket takers (Purple Cap) | Bowler wickets only — run outs, retired hurt, retired out and obstructing the field are **not** counted as bowler wickets |
| Most wins by team | Matches won, grouped by `match_winner` |
| Season summary | Matches played, champion, runner-up, Orange Cap and Purple Cap |

## Skills shown

- **OOP** — model classes (`Match`, `Delivery`, `Player`, `Team`) with
  constructors, getters and factory methods that build objects from CSV rows.
- **Collections & Streams** — `groupingBy`, `summingLong`, `counting`,
  sorted top-N lists.
- **File I/O** — reading ~46 MB of CSV with `java.nio.file`.
- **CSV parsing** — a hand-written RFC 4180 parser that correctly handles
  quoted fields containing commas and doubled quotes (venues like
  `"Rajiv Gandhi International Stadium, Uppal"` and the `fielders_involved`
  JSON lists). A naive `split(",")` would break these rows.

## Data

Four CSV files in `data/`, covering IPL seasons 2008–2026:

| File | Rows | Contents |
| --- | --- | --- |
| `ball_by_ball_data.csv` | 295,669 | One row per delivery |
| `ipl_matches_data.csv` | 1,243 | One row per match |
| `players_data.csv` | 811 | Player details |
| `teams_data.csv` | 16 | Team details |

The 2008–2025 data comes from the IPL analysis dataset on GitHub; the 2026
season (74 matches, 17,527 deliveries) comes from Cricsheet.

## How to run

Requires **Java 17** or newer. No Maven or Gradle — just `javac` and `java`.

```bash
# Interactive menu
./run.sh

# Print every report at once (no prompts)
./run.sh --all
```

On Windows, use `run.bat` instead of `run.sh`. Or compile and run by hand:

```bash
javac -d out $(find src -name "*.java")   # Linux / Mac
java -cp out com.ipl.Main --all
```

Run from the project folder so the program can find the `data/` directory.

## Project structure

```
ipl-java-analyzer/
├── README.md
├── run.sh                  # compile + run (Linux / Mac)
├── run.bat                 # compile + run (Windows)
├── data/                   # the four CSV files
├── outputs/
│   └── sample-output.txt   # verified output of `./run.sh --all`
└── src/com/ipl/
    ├── Main.java           # menu-driven CLI
    ├── model/
    │   ├── Match.java      # one match
    │   ├── Delivery.java   # one ball
    │   ├── Player.java     # one player
    │   └── Team.java       # one team
    ├── util/
    │   └── CsvReader.java  # RFC 4180 CSV parser
    └── service/
        └── IplAnalyzer.java  # loads the CSVs, computes every stat
```

## Sample output

```
--- Top 10 Run Scorers (All Seasons) ---
Rank  Player / Team                  Runs
------------------------------------------------
1     V Kohli                        9346
2     RG Sharma                      7331
3     S Dhawan                       6769
4     DA Warner                      6567
5     KL Rahul                       5828

--- Season Summary 2026 ---
Matches played : 74
Champion       : Royal Challengers Bengaluru
Runner-up      : Gujarat Titans
Orange Cap     : V Suryavanshi (776 runs)
Purple Cap     : K Rabada (29 wickets)

--- Season Summary 2025 ---
Matches played : 74
Champion       : Royal Challengers Bengaluru
Runner-up      : Punjab Kings
Orange Cap     : B Sai Sudharsan (759 runs)
Purple Cap     : M Prasidh Krishna (25 wickets)

--- Season Summary 2024 ---
Matches played : 71
Champion       : Kolkata Knight Riders
Runner-up      : Sunrisers Hyderabad
Orange Cap     : V Kohli (741 runs)
Purple Cap     : HV Patel (24 wickets)
```

The full output is in [`outputs/sample-output.txt`](outputs/sample-output.txt).
All figures were cross-checked against the Power BI dashboard built from the
same data.

## Notes on the data

- **Franchise renames.** The raw files use the name a team played under in
  that season, so Royal Challengers appear as both "Royal Challengers
  Bangalore" (2008–2025) and "Royal Challengers Bengaluru" (2026). The
  program normalises these to the current franchise name so one team is not
  split into two rows.
- **2024 has no stage values.** Every 2024 match has a blank `stage`, so the
  Final cannot be found by stage. The champion is therefore the winner of
  the season's last match by date — the Final is always the last match.
- **Deccan Chargers / Sunrisers Hyderabad.** The source data records the
  defunct Deccan Chargers (2008–2012) as Sunrisers Hyderabad: there is no
  "Deccan Chargers" row anywhere in the files, so SRH's all-time win total
  (132) includes the Chargers' 29 wins from 2008–2012. That is a quirk of
  the source data, not of this program.
