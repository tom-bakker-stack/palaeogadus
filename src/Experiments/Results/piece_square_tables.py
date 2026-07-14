import numpy as np
import matplotlib.pyplot as plt


black_pawn = np.array([
    0, 0, 0, 0, 0,
    9, 9, 9, 9, 9,
    7, 7, 7, 7, 7,
    4, 4, 4, 4, 4,
    1, 1, 1, 1, 1,
    0, 0, 0, 0, 0,
    -1, -1, -1, -1, -1,
    -3, -3, -3, -3, -3,
]).reshape((8, 5))


white_pawns = np.array([
    0, 0, 0, 0, 0,
    0, 0, 0, 0, 0,
    0, 1, 1, 1, 0,
    0, 1, 1, 1, 0,
    1, 2, 3, 2, 1,
    2, 3, 4, 3, 2,
    3, 4, 5, 4, 3,
    10, 10, 10, 10, 10,
]).reshape((8, 5))

white_king = np.array([
    0, 0, 0, 0, 0,
    0, 1, 1, 1, 0,
    0, 2, 2, 2, 0,
    0, 1, 3, 1, 0,
    0, 1, 3, 1, 0,
    0, 1, 2, 1, 0,
    0, 0, 1, 0, 0,
    0, 0, 0, 0, 0,
]).reshape((8, 5))

white_knight = np.array([
    -5, -5, -5, -5, -5,
    0, 1, 2, 1, 0,
    1, 2, 3, 2, 1,
    1, 2, 3, 2, 1,
    1, 2, 3, 2, 1,
    1, 1, 2, 1, 1,
    0, 1, 2, 1, 0,
    -1, 0, 1, 0, -1,
]).reshape((8, 5))

white_bishop = np.array([
    -1, -1, -1, -1, -1,
    -1, 1, 0, 1, -1,
    -1, 2, 2, 2, -1,
    -1, 2, 3, 2, -1,
    -1, 2, 3, 2, -1,
    -1, 2, 3, 2, -1,
    -1, 1, 2, 1, -1,
    0, 1, 1, 1, 0
]).reshape((8, 5))

white_rook = np.array([
    0, 0, 0, 0, 0,
    5, 5, 5, 5, 5,
    0, 0, 0, 0, 0,
    0, 0, 0, 0, 0,
    0, 0, 0, 0, 0,
    1, 1, 1, 1, 1,
    2, 2, 2, 2, 2,
    5, 5, 5, 5, 5
]).reshape((8, 5))


def plot_piece_square_table(arr: np.ndarray, title: str, ax: plt.Axes) -> None:
    im = ax.imshow(arr, cmap='RdYlGn', origin='lower')
    ax.set_title(title)
    
    # Draw values
    vmin, vmax = np.nanmin(arr), np.nanmax(arr)
    norm = plt.Normalize(vmin=vmin, vmax=vmax)
    cmap = plt.get_cmap('RdYlGn')
    
    for i in range(arr.shape[0]):
        for j in range(arr.shape[1]):
            val = arr[i, j]
            rgba = cmap(norm(val))
            lum = 0.299*rgba[0] + 0.587*rgba[1] + 0.114*rgba[2]
            color = 'black' if lum > 0.5 else 'white'
            ax.text(j, i, f'{val:.2f}', ha='center', va='center', color=color, fontsize=9)

    ax.axis('off')
    return im 

fig, ax = plt.subplots(2, 3, figsize=(12, 8))
plot_piece_square_table(black_pawn, 'Black Pawn', ax[0, 0])
plot_piece_square_table(white_pawns, 'White Pawn', ax[0, 1])
plot_piece_square_table(white_king, 'White King', ax[0, 2])
plot_piece_square_table(white_knight, 'White Knight', ax[1, 0])
plot_piece_square_table(white_bishop, 'White Bishop', ax[1, 1])
plot_piece_square_table(white_rook, 'White Rook', ax[1, 2])

plt.tight_layout()
plt.show()