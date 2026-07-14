# palaeogadus

> A bitboard chess engine for an asymmetric 5x8 variant, with alpha-beta search, a transposition table, a Swing GUI to play against, and a genetic algorithm that evolves the board evaluation.

The engine represents the board as bitboards and searches with NegaMax and its alpha-beta, transposition-table and quiescence variants.
The evaluation is a weighted sum of positional features, either hand-set or evolved by a genetic algorithm through self-play.
A Swing interface lets a human play against the search bot, and a headless arena plays agents against each other for benchmarking.

## The game

This is an asymmetric chess variant played on a 5x8 board.
White owns a small army — a knight, a bishop, a rook, a king and a row of pawns.
Black owns a swarm of pawns filling its three home rows, and nothing else.

The two sides have opposite objectives:

1. White wins by destroying the black pawn swarm.
2. Black wins by marching a single pawn to the far rank, or by capturing every white piece.

This asymmetry is the whole game: White must break the swarm before it breaks through.

## Engine

The board has only 40 squares, so every piece set fits in a single 64-bit word.
A position is stored as a set of bitboards, one per piece type, where bit `i` is set when that piece occupies square `i`.
Move generation for the sliding pieces (rook and bishop) uses magic bitboards: a per-square mask and a magic multiplier index into a pre-computed attack table.
The engine code lives in `Engine/`, with move generation in `Engine/MoveGeneration/`.

## Search

The search is NegaMax, which scores a node from the side-to-move's perspective by negating its children's scores.
Several refinements are layered on top of the base search, each in `Search/Search/`:

| Class | Adds |
| :--- | :--- |
| `NegaMax` | plain NegaMax |
| `NegaMaxAB` | alpha-beta pruning |
| `NegaMaxABQS` | quiescence search on captures |
| `NegaMaxABTT` | a transposition table |
| `NegaMaxABTTQS` | transposition table and quiescence |
| `ID` | iterative deepening |

Alpha-beta pruning discards a branch as soon as it is proven worse than one already found, so the effective branching factor drops and the search reaches deeper.
The transposition table (`Engine/TranspositionTable/`) caches positions by a Zobrist hash, so a position reached by different move orders is only searched once, and the hash is updated incrementally as moves are made and unmade.

## Evaluation

An evaluation maps a position to an integer score, implemented behind the `AEvaluate` interface in `Search/Heuristics/`.
Four hand-crafted heuristics are provided, and `Agg` sums a chosen set of them into a single evaluation:

| Heuristic | Scores |
| :--- | :--- |
| `MaterialEval` | material — a weight per piece type |
| `MobilityEval` | mobility — the number of legal moves available |
| `PieceSquareEval` | position — a per-square value for each piece |
| `ERandom` | a small random term, to break ties and add variety |

The piece-square tables carry most of the positional knowledge.
Each table gives every square a value for a given piece, so the evaluation rewards good placement without any search.
The tables below (rendered by `Experiments/Results/piece_square_tables.py`) show this intuition directly: pawns are rewarded for advancing toward the far rank, the knight and bishop for centralisation, the rook for sitting on a full rank, and the king for staying safe.

![Piece-square tables](src/Experiments/Results/figures/PieceSquareTables.png)

`GeneticEval` replaces these hand-set weights with weights taken from a chromosome, which is what the genetic algorithm optimises.

## Genetic algorithm

The genetic algorithm evolves the evaluation weights so the engine learns to play rather than being tuned by hand.
The framework in `GA/` is deliberately generic: `AGA` (`GA/AGA.java`) runs the loop against pluggable operators declared in `GA/GeneticOperators/` — `ISelection`, `ICrossOver`, `IMutate` and `IFitness` — and the chess-specific parts live in `GA/GA/`.

The pieces fit together as follows:

- `GA` (`GA/Core/GA.java`) — wires the operators together and defines a chromosome as a vector of integer weights.
- `Fitness` (`GA/Core/Fitness.java`) — scores a chromosome by self-play: it is turned into a `GeneticEval`, and its agent plays a batch of games against a benchmark agent. Fewer games lost means a better score, and once a chromosome wins every game it becomes the new benchmark, so the population co-evolves against a steadily stronger opponent.
- `Mutate` (`GA/Core/Mutate.java`) — mutates a gene by nudging it a bounded step and clamping it to its range, rather than replacing it outright.
- `RouletteSelector` and `DoublePointCrossover` (`GA/GeneticOperators/Operators/`) — fitness-proportional selection and double-point crossover.

Each generation scores the population, keeps the best few as elites (re-scored so their score cannot go stale), and fills the rest by selection, crossover and mutation.
The run is configured and launched from `Main.runGA`, and reports its best chromosome and fitness each generation.

## GUI

`java Main` opens a Swing window to play against the search bot.
The board is drawn by `GUI/Board/`, and the side panels let you pick the bot's search variant and depth, step through the move history, and read the evaluation breakdown.

| Key | Action |
| :--- | :--- |
| Left / Right | step backward / forward through the move history |
| S | reset to the start position |

## Project structure

```
src/
  Engine/                  # board state, bitboards, move generation, transposition table
    MoveGeneration/        # magic bitboards and the move generator
    TranspositionTable/    # Zobrist hashing and the table
    Support/               # bit tables, counters, tuples
  Search/                  # agents, evaluations and search
    Search/                # NegaMax and its AB / TT / QS variants
    Heuristics/            # material, mobility, piece-square, random, aggregate, genetic
  GA/                      # the genetic algorithm
    GeneticOperators/      # selection / crossover / mutation interfaces + operators
    Core/                # chess-specific GA: fitness, mutation, Core
  GUI/                     # Swing interface to play against the bot
  Experiments/             # arena, statistics and results
  Main.java                # entry point: play / ga / arena
```

## Pipeline

```
Main
   ├─ play  ──► GUI ─────────────────► human vs search bot
   ├─ ga    ──► Core ─► self-play fitness ─► evolved GeneticEval
   └─ arena ──► Arena ──► agent vs agent ────► JSON results + statistics
```
# Running the Engine

The engine is a pure Java application with no build system (Maven/Gradle). To run it:

How to Run
Compile and run with:
```bash
javac src/Main.java src/Engine/**/*.java src/Search/**/*.java src/GA/**/*.java src/GUI/**/*.java src/Experiments/**/*.java
java Main
```
Modes:
- play — Open the GUI to play against the bot
- ga — Run the genetic algorithm to evolve evaluation weights
- arena — Run headless agent-vs-agent games (results saved to src/Experiments/Results)
  Do not use Main.java — use Main (the class name).
  To change settings:
  Edit Main.java directly:

### Configuration

All runtime behavior is defined in `Main.java`. To modify settings:
- Search depth: Change the integer in new NegaMaxAB(3, e2) and new NegaMaxAB(3, e1)
- Evaluation function: Swap e1 and e2 to change which evaluation is used
- Arena games: Adjust the value of noGames in runArena()
- Results path: Modify resultsPath to change where arena results are saved
  The file is located at src/Main.java. No external configuration is used.

## References

1. Genetic algorithm loop — [CMU AI GA FAQ](https://www.cs.cmu.edu/Groups/AI/html/faqs/ai/genetic/part2/faq-doc-2.html).
2. Magic bitboards and move encoding — [Chess Programming Wiki](https://www.chessprogramming.org/Magic_Bitboards).
