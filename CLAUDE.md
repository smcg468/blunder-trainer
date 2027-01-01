# Blunder trainer

Turns a player's recent Chess.com blunders into puzzles. Java 25, Maven multi-module.

## Current scope
Phase 1: a command-line program in `engine` that reads a PGN, scores positions with Stockfish and prints blunders. Don't add Spring, a database, RabbitMQ or a frontend yet.

## Commands
- All tests: `mvn -q test`
- One test class: `mvn -q -pl engine test -Dtest=GameReaderTest`

## Conventions
- No comments in code, by preference. Use clear names, and explain unusual decisions in the commit message
- Method and variable names must make sense without opening the code: say what a method does and what it acts on or returns, and spell out abbreviations. `formatBlunder` not `describe`, `findPlayerSide` not `playerSide`, `toStandardNotation` not `toSan`
- Package names are lowercase
- Put hidden assumptions in names and types, such as units and whose side a score is for: `timeoutMillis`, `playerWinChance`
- Simple data records go in `model`; classes that do work go in `engine`
- A test sits in the same package as the class it tests
- Do the simplest thing that works. No interfaces, factories or config options with only one use
- Ask before adding a dependency, and check that the version exists first

## Workflow
- Write failing tests first, then stop so I can review them. A wrong test would let wrong code pass
- Don't change, disable or skip a reviewed test to get a pass; explain the problem instead
- Do what I asked. List other improvements at the end and leave them alone
- Say what you checked and what you didn't
- Ask before pushing, deleting files or doing anything that can't be undone

## Testing
- Test behaviour, not lines: the main path plus the edge cases that would really hurt
- Run the tests for what you changed once, and the full suite once at the end. Don't re-run passing tests
- Check more thoroughly when changing the Stockfish process handling or score conversion, where mistakes are easy to miss

## Gotchas
- Stockfish scores are from the side to move. Convert to the player's side before comparing two positions
- A blunder is measured in win chance, not a fixed loss of centipawns. The quick search flags drops of 20 or more points, then a longer search of every move removes any within 10 points of the best move
- Stockfish returns `bestmove (none)` when the game is already over
- Tag tests that need a real Stockfish with `@Tag("stockfish")`
- `games/` and `tools/` are gitignored, so tests must not depend on them
