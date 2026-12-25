# palaeogadus

> A bitboard chess engine for an asymmetric 5x8 variant, with alpha-beta search, a transposition table, a Swing GUI to play against, and a genetic algorithm framework for tuning the evaluation weights.

The engine represents the board as bitboards and searches with NegaMax and its alpha-beta, transposition-table and quiescence variants.
The evaluation is a weighted sum of positional features. The weights are hand-set, or taken from a chromosome that a genetic algorithm tunes through self-play.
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

The board has only 40 squares, so every piece set fits in a single 64-bit long.
A position is stored as a set of bitboards, one per piece type, where bit `i` is set when that piece occupies square `i`.
Move generation for the sliding pieces (rook and bishop) uses magic bitboards: a per-square mask and a magic multiplier index into a pre-computed attack table.
The engine code lives in `Engine/`, with move generation in `Engine/MoveGeneration/`.
All source paths in this README are relative to `src/`.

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
The transposition table (`Engine/TranspositionTable/`) caches positions by a Zobrist hash, so a position reached by different move orders is only searched once. The hash is computed from the full board each time it is needed.

## Evaluation

An evaluation maps a position to an integer score, implemented behind the `AEvaluate` interface in `Search/Heuristics/`.
Four hand-crafted heuristics are provided, and `Agg` sums a chosen set of them into a single evaluation.
The weights in these heuristics were suggested by an LLM (GPT), not tuned on games:

| Heuristic | Scores |
| :--- | :--- |
| `MaterialEval` | material — a weight per piece type |
| `MobilityEval` | mobility — the number of own pawns that stand on a square their own side attacks |
| `PieceSquareEval` | position — a per-square value for each piece |
| `ERandom` | a small random term, to break ties and add variety |

The piece-square tables carry most of the positional knowledge.
Each table gives every square a value for a given piece, so the evaluation rewards good placement without any search.
The tables below (rendered by `Experiments/Results/piece_square_tables.py`) show this intuition directly: pawns are rewarded for advancing toward the far rank, the knight and bishop for centralisation, the rook for sitting on a full rank, and the king for staying safe.

![Piece-square tables](src/Experiments/Results/figures/PieceSquareTables.png)

`GeneticEval` replaces these hand-set weights with weights taken from a chromosome, which is what the genetic algorithm optimises.

## Genetic algorithm

The genetic algorithm searches for evaluation weights through self-play, as an alternative to setting them by hand.
The framework in `GA/` is generic: `AGA` (`GA/AGA.java`) runs the loop against pluggable operators declared in `GA/GeneticOperators/` — `ISelection`, `ICrossover`, `IMutate` and `IFitness` — and the chess-specific parts live in `GA/Core/`.
`GA/Test/NumGA.java` applies the same framework to a simple numeric problem.

The pieces fit together as follows:

- `GA` (`GA/Core/GA.java`) — wires the operators together and defines a chromosome as a vector of 14 integers: 6 material weights, 6 mobility weights and 2 bounds for the random term.
- `Fitness` (`GA/Core/Fitness.java`) — scores a chromosome by self-play: it is turned into a `GeneticEval`, and its agent plays a batch of games against a benchmark agent, half as White and half as Black. The first benchmark is the original evaluation (`e1` in `Main.java`). Fewer points lost means a better score. The benchmark stays frozen until the best chromosome scores at least 55% against it in a separate match of 1,000 games. That chromosome then becomes the new frozen benchmark.
- `Mutate` (`GA/Core/Mutate.java`) — mutates a gene by nudging it a bounded step and clamping it to its range, rather than replacing it outright.
- `RouletteSelector` and `DoublePointCrossover` (`GA/GeneticOperators/Operators/`) — fitness-proportional selection and double-point crossover.

Each generation scores the population, keeps the best few as elites (re-scored so their score cannot go stale), and fills the rest by selection, crossover and mutation.
The run is configured and launched from `Main.runGA` (`java -cp out:src Main ga`), and reports its best chromosome and fitness each generation.

The GA improves its own players, but they do not beat the original evaluation yet (see Results).

## GUI

`java Main` opens a Swing window to play against the search bot.
The board is drawn by `GUI/Board/`, and the side panels let you pick the bot's search variant (each has a fixed depth), step through the move history, and read the evaluation breakdown.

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
    Core/                  # chess-specific GA: fitness, mutation, GA
    Test/                  # numeric test problem for the GA framework
  GUI/                     # Swing interface to play against the bot
  Experiments/             # arena, statistics and results
    Results/               # analysis scripts and figures
  Main.java                # entry point: play / ga / arena
```

## Pipeline

```
Main
   ├─ play  ──► GUI ─────────────────► human vs search bot
   ├─ ga    ──► Core ─► self-play fitness ─► GeneticEval weights
   └─ arena ──► Arena ──► agent vs agent ────► JSON results + statistics
```
## Results

The figures below are made by `Experiments/Results/analysis.py` from arena and search runs.
The raw JSON results are not committed (`src/Experiments/Results/*` is in `.gitignore`); only the figures are.

**Search depth.** Each search method was run on 100 positions with `MaterialEval`, using iterative deepening (`Search/Search/ID.java`), which deepens until a time budget in milliseconds runs out.
The code that ran this experiment is not in the repository, so the exact budget is not documented here.
Alpha-beta reaches a median depth of 12 plies, against 7 for plain NegaMax.
Adding the transposition table cuts the median number of visited nodes from about 3.3M to about 1.0M at the same median depth of 12.

![Search depth](src/Experiments/Results/figures/search_depth.png)

**Head-to-head games.** Each cell shows the White win rate of the row agent against the column agent, over the games where the row agent played White.
With equal search (alpha-beta, depth 5) White wins 93% of the decisive games.
Adding quiescence search lowered this: alpha-beta with quiescence as White won 32% of decisive games against plain alpha-beta at depth 5, and alpha-beta with a transposition table and quiescence won 23%.
In these runs quiescence search made the engine weaker, not stronger.

These games were played before four fixes: the sign of Black's evaluation, the colours of the piece-square tables, an overflow in the alpha-beta bounds, and the rook's mobility.
They do not describe the current code. At depth 3, White now scores 77% of the points when the original evaluation plays itself.

![Win matrix](src/Experiments/Results/figures/win_matrix.png)

**Genetic algorithm.** A run with the settings in `Main.runGA` was stopped early, after 66 of the 100 generations.
Its best player still loses to the hand weights (the original evaluation `e1`, depth 3, 2,000 games each, half with each colour):

| Match | As White (wins / draws / losses) | As Black (wins / draws / losses) |
| :--- | :--- | :--- |
| GA generation 1 vs hand weights | 151 / 225 / 624 | 9 / 223 / 768 |
| GA generation 66 vs hand weights | 491 / 291 / 218 | 66 / 143 / 791 |
| Hand weights vs hand weights (equal players) | 682 / 175 / 143 | 137 / 183 / 680 |

No player reached the 55% of the points (win 1, draw ½) that is needed to replace the benchmark.
The best chromosome is `[15, 99, 87, 45, 100, 81, 37, 19, 25, 28, 31, 59, 75, 45]`.

# Running the Engine

The engine is a pure Java application with no build system (Maven/Gradle).
Compile and run from the repository root:

```bash
javac -d out $(find src -name '*.java')
java -cp out:src Main
```

`src` is on the class path because the GUI loads its piece sprites from `src/GUI/Board/Support/Pieces.png`.
If you prefer the `**` glob form (`javac -d out src/**/*.java`), bash needs `shopt -s globstar` first; zsh supports it by default.

The first argument selects the mode:
- `play` (default) — open the GUI to play against the bot
- `ga` — run the genetic algorithm to tune evaluation weights
- `arena` — run headless agent-vs-agent games (results saved to `src/Experiments/Results`)

Use the class name `Main`, not the file name `Main.java`.

### Configuration

All runtime behaviour is defined in `src/Main.java`. No external configuration is used. To change settings:
- Search depth: change the integer in `new NegaMaxAB(3, e2)` and `new NegaMaxAB(3, e1)`
- Evaluation function: swap `e1` and `e2` to change which evaluation is used
- Arena games: adjust `noGames`
- Results path: modify `resultsPath` to change where arena results are saved
- GA settings: change the arguments of `new GA(...)` in `runGA()`

## References

1. Genetic algorithm loop — [CMU AI GA FAQ](https://www.cs.cmu.edu/Groups/AI/html/faqs/ai/genetic/part2/faq-doc-2.html).
2. Magic bitboards and move encoding — [Chess Programming Wiki](https://www.chessprogramming.org/Magic_Bitboards).
