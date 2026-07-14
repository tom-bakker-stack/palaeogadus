"""Quick analysis of the arena results.

Produces two figures under figures/:
  1. search_depth.png  -- how deep each search method reaches, and at what node cost
  2. win_matrix.png    -- head-to-head win rates (colour-controlled), green = wins more

Run from this directory:  python analysis.py
"""

import json
import glob
import os
import collections

import numpy as np
import matplotlib.pyplot as plt

HERE = os.path.dirname(os.path.abspath(__file__))
FIG = os.path.join(HERE, "figures")
os.makedirs(FIG, exist_ok=True)


# --------------------------------------------------------------------------- #
# 1. Search depth reached per method
# --------------------------------------------------------------------------- #
SEARCH_LABELS = {
    "NegaMax-D1-EMaterialEval": "NegaMax",
    "NegaMaxAB-D1-EMaterialEval": "AB",
    "NegaMaxABTT-D1-EMaterialEval": "AB+TT",
    "NegaMaxABTTQS-D1-EMaterialEval": "AB+TT+QS",
}
order = ["NegaMax", "AB", "AB+TT", "AB+TT+QS"]

depths, nodes = {}, {}
for f in glob.glob(os.path.join(HERE, "Searches", "*.json")):
    key = os.path.basename(f)[:-5]
    if key not in SEARCH_LABELS:
        continue
    runs = json.load(open(f))
    label = SEARCH_LABELS[key]
    depths[label] = [r["maxDepth"] for r in runs]
    nodes[label] = [r["visited"] for r in runs]

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(12, 5))
ax1.boxplot([depths[m] for m in order], tick_labels=order, showmeans=True)
ax1.set_title("Search depth reached (100 positions)")
ax1.set_ylabel("max depth [plies]")
ax1.grid(axis="y", alpha=0.3)

ax2.boxplot([nodes[m] for m in order], tick_labels=order, showmeans=True)
ax2.set_yscale("log")
ax2.set_title("Nodes visited per search")
ax2.set_ylabel("nodes [log scale]")
ax2.grid(axis="y", alpha=0.3)

fig.suptitle("Pruning and the transposition table search deeper for fewer nodes")
fig.tight_layout()
fig.savefig(os.path.join(FIG, "search_depth.png"), dpi=140)
print("== median max depth per method ==")
for m in order:
    print(f"  {m:10s} depth {np.median(depths[m]):.0f}  nodes {np.median(nodes[m]):,.0f}")


# --------------------------------------------------------------------------- #
# 2. Head-to-head win matrix (colour-controlled by playing both orientations)
# --------------------------------------------------------------------------- #
def short(cfg):
    # NegaMaxAB-D5-EAgg -> AB-D5 ; NegaMaxABTTQS-D5-EAgg -> ABTTQS-D5
    method, depth, _ = cfg.split("-")
    return f"{method.replace('NegaMax', '')}-{depth}"


# NOTE: only the 'default' games have a valid winner. Arena.play() records every
# decisive 'flipped' game as "Win" (the "Loss" branch requires !flipped), so the
# flipped games are excluded. In default games the first agent (A) plays White.
records = collections.defaultdict(lambda: [0, 0, 0])  # (A,B) -> [A wins, B wins, draws]
for d in sorted(glob.glob(os.path.join(HERE, "*_*"))):
    if not os.path.isdir(d) or not os.path.isdir(os.path.join(d, "default")):
        continue
    a, b = os.path.basename(d).split("_")
    A, B = short(a), short(b)
    for f in glob.glob(os.path.join(d, "default", "*.json")):
        w = json.load(open(f))["winner"]
        if w == "Draw":
            records[(A, B)][2] += 1
        elif w == "Win":       # A (White) won
            records[(A, B)][0] += 1
        else:                  # "Loss" -> B (Black) won
            records[(A, B)][1] += 1

labels = ["AB-D2", "AB-D3", "AB-D4", "AB-D5", "AB-D7", "ABQS-D5", "ABTTQS-D5"]
idx = {l: i for i, l in enumerate(labels)}
n = len(labels)
mat = np.full((n, n), np.nan)
ann = [["" for _ in range(n)] for _ in range(n)]

print("\n== head-to-head (A vs B), colour-controlled ==")
for (A, B), (aw, bw, dr) in records.items():
    if A not in idx or B not in idx:
        continue
    dec = aw + bw
    if dec == 0:
        continue
    wr = aw / dec
    mat[idx[A], idx[B]] = wr   # only A-as-White vs B-as-Black is valid
    ann[idx[A]][idx[B]] = f"{wr*100:.0f}%\n{aw}-{bw}-{dr}"
    print(f"  {A:9s}(W) vs {B:9s}(B)  {aw}-{bw}-{dr}  -> {A} win {wr*100:.0f}%")

fig, ax = plt.subplots(figsize=(8, 6.5))
im = ax.imshow(mat, cmap="RdYlGn", vmin=0.0, vmax=1.0)
ax.set_xticks(range(n), labels, rotation=45, ha="right")
ax.set_yticks(range(n), labels)
ax.set_xlabel("Black agent")
ax.set_ylabel("White agent")
for i in range(n):
    for j in range(n):
        if ann[i][j]:
            ax.text(j, i, ann[i][j], ha="center", va="center", fontsize=8)
ax.set_title("Win rate: White agent (row) vs Black agent (column)\ngreen = White wins more  (default games; cells show W-L-D)")
fig.colorbar(im, ax=ax, label="win rate")
fig.tight_layout()
fig.savefig(os.path.join(FIG, "win_matrix.png"), dpi=140)
print("\nsaved search_depth.png and win_matrix.png")
