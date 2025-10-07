package App;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class LeagueApp {
    public static void main(String[] args) {
        LeagueManager manager = new LeagueManager();
        manager.start();
    }
}
class Player {
    private static int nextId = 1;
    private final int id;
    private String name;
    private int age;
    private String position;
    private Team team; 

    public Player(String name, int age, String position, Team team) {
        this.id = nextId++;
        this.name = name;
        this.age = age;
        this.position = position;
        this.team = team;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getPosition() { return position; }
    public Team getTeam() { return team; }

    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setPosition(String position) { this.position = position; }

    @Override
    public String toString() {
        return String.format("[%d] %s (%s) - Team: %s", id, name, position, team.getName());
    }
}
class Captain extends Player {
    private String captainSince;

    public Captain(String name, int age, String position, Team team, String captainSince) {
        super(name, age, position, team);
        this.captainSince = captainSince;
    }

    public String getCaptainSince() { return captainSince; }
    public void setCaptainSince(String captainSince) { this.captainSince = captainSince; }

    @Override
    public String toString() {
        return String.format("%s [Captain since: %s]", super.toString(), captainSince);
    }
}

class Team {
    private static int nextId = 1;
    private final int id;
    private String name;
    private List<Player> players = new ArrayList<>();
    private DisciplinaryRecord disciplinaryRecord = new DisciplinaryRecord();

    public Team(String name) {
        this.id = nextId++;
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public List<Player> getPlayers() { return players; }
    public DisciplinaryRecord getDisciplinaryRecord() { return disciplinaryRecord; }

    public void setName(String name) { this.name = name; }

    public void addPlayer(Player p) {
        players.add(p);
    }

    public Player findPlayerById(int playerId) {
        for (Player p : players) if (p.getId() == playerId) return p;
        return null;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s (Players: %d)", id, name, players.size());
    }
}
class Fixture {
    private static int nextId = 1;
    private final int id;
    private Team home;
    private Team away;
    private LocalDateTime scheduledAt;
    private Match match; 
    public Fixture(Team home, Team away, LocalDateTime scheduledAt) {
        this.id = nextId++;
        this.home = home;
        this.away = away;
        this.scheduledAt = scheduledAt;
    }

    public int getId() { return id; }
    public Team getHome() { return home; }
    public Team getAway() { return away; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }

    public boolean involvesTeam(Team t) {
        return home.equals(t) || away.equals(t);
    }

    public boolean isPlayed() { return match != null && match.hasResult(); }

    public void setMatch(Match m) { this.match = m; }
    public Match getMatch() { return match; }

    @Override
    public String toString() {
        String played = isPlayed() ? " [Played]" : "";
        return String.format("Fixture %d: %s vs %s at %s%s",
            id, home.getName(), away.getName(), scheduledAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), played);
    }
}
class Match {
    private Fixture fixture;
    private Result result;

    public Match(Fixture fixture) {
        this.fixture = fixture;
    }

    public Fixture getFixture() { return fixture; }
    public Result getResult() { return result; }

    public void setResult(Result result) { this.result = result; }

    public boolean hasResult() { return result != null; }
}
class Result {
    private int homeGoals;
    private int awayGoals;
    private List<String> disciplinaryNotes; // textual notes (cards, penalties)
    private LocalDateTime recordedAt;

    public Result(int homeGoals, int awayGoals, List<String> disciplinaryNotes) {
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
        this.disciplinaryNotes = disciplinaryNotes == null ? new ArrayList<>() : disciplinaryNotes;
        this.recordedAt = LocalDateTime.now();
    }

    public int getHomeGoals() { return homeGoals; }
    public int getAwayGoals() { return awayGoals; }
    public List<String> getDisciplinaryNotes() { return disciplinaryNotes; }
    public LocalDateTime getRecordedAt() { return recordedAt; }

    @Override
    public String toString() {
        return String.format("%d - %d (Recorded: %s) Notes: %s",
            homeGoals, awayGoals, recordedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), disciplinaryNotes);
    }
}
class Standing {
    private Team team;
    private int played = 0;
    private int wins = 0;
    private int draws = 0;
    private int losses = 0;
    private int goalsFor = 0;
    private int goalsAgainst = 0;
    private int points = 0;

    public Standing(Team team) {
        this.team = team;
    }

    public Team getTeam() { return team; }
    public int getPlayed() { return played; }
    public int getWins() { return wins; }
    public int getDraws() { return draws; }
    public int getLosses() { return losses; }
    public int getGoalsFor() { return goalsFor; }
    public int getGoalsAgainst() { return goalsAgainst; }
    public int getGoalDifference() { return goalsFor - goalsAgainst; }
    public int getPoints() { return points; }

    public void recordMatch(int gf, int ga) {
        played++;
        goalsFor += gf;
        goalsAgainst += ga;
        if (gf > ga) {
            wins++;
            points += 3;
        } else if (gf == ga) {
            draws++;
            points += 1;
        } else {
            losses++;
        }
    }

    @Override
    public String toString() {
        return String.format("%s | P:%d W:%d D:%d L:%d GF:%d GA:%d GD:%d Pts:%d",
            team.getName(), played, wins, draws, losses, goalsFor, goalsAgainst, getGoalDifference(), points);
    }
}
class DisciplinaryRecord {
    private List<String> records = new ArrayList<>();

    public void addRecord(String note) {
        records.add(String.format("[%s] %s", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), note));
    }

    public List<String> getRecords() { return Collections.unmodifiableList(records); }

    public boolean isEmpty() { return records.isEmpty(); }
}

