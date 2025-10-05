package brcomkassin.dungeonsDungeon.dungeon;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.*;

@Data
@Builder
@AllArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public class Dungeon {

    private final String name;
    private final Map<Integer, Round> rounds;
    private final List<UUID> players;
    private int minPlayers;
    private int maxPlayers;
    private int currentRound = 0;

    public void addRound(int roundNumber, Round round) {
        this.rounds.put(roundNumber, round);
    }

    public Optional<Round> nextRound() {
        currentRound++;
        return Optional.ofNullable(rounds.get(currentRound));
    }

    public Optional<Round> getCurrentRound() {
        return Optional.ofNullable(rounds.get(currentRound));
    }

}