# DnD Puzzles

This is the repo where I put the code for the little puzzles I make for my wonderful friends (they see me as an evil being, they are right).

## Beam maze

This is one of my favorite puzzle, inspired by some quests in DDO.

The maze is composed of an input, tiles, and one or multiple outputs. The source fires a laser and the laser must travel through tiles to light all outputs. The player can click on a tile to rotate it (except start, end and switches).

There are multiple types of tiles: basic and advanced. Basic tiles is used to create a maze that has to be solved quite quickly (depending on its size). Advanced tiles are here to add difficulty and interesting mechanics.

Here are all basic tiles with their identifiers:

- Start tile (start_tile), the maze input
- End tile (end_tile1, end_tile2, end_tile3, end_tile4), the maze output. Each number corresponds to a different rune, purely aesthetic.
- Wall tile (empty_tile), an empty tile
- One-output tile (1tile), just a deadend
- Straight two-output tile (2tile), makes the beam travel forward
- L-shaped two-output tile (2tile_L), takes a turn in the maze
- Three-output tile (3tile), the T shaped tile
- Four-output tile (4tile), goes everywhere

Here are all advanced tiles with their identifiers:

- Switch tiles (switch1, switch2), allow beam travel through switched tiles when lit. There are two types of switches that are independent, meaning that it is possible to create quite a complex structure.
- Switched L-shaped two-output tile (2tile_L_switch1, 2tile_L_switch2), like basic L tiles but that allow beam travel only when the corresponding switch is lit.
- Forward tiles (3tile_forward, 4tile_forward), tiles that won't change the direction of the beam: the beam won't go to the sides. 
- Side tiles (3tile_side, 4tile_side), tiles that change the direction of the beam: the beam won't go forward. 

The maze file must be a `.pzl` file with the following grammar:

```
file_structure: line_number ',' col_number '\n' tiles

tiles: tile '\n' tiles
	 | tile '\n'
	 | tile
	 
tile: tile_id ',' rotation

tile_id: <str>
rotation: <int>
line_number: <int>
col_number: <int>
```

When placing a tile, you can choose the initial rotation, it is better between 0 and 3, but it can be all number since it will be scaled.

When launching, a folder selection will appear. All puzzle files in the selected folder will be played one by one (switching after completion), ordered by ascending name.

There are a lot to redo for this project (but it works at least). It would be cool to:

- Redo the parsing
- Refactor the code
- Add modifiers to all normal tiles (forward and side modifiers)
- Add portals

## Flip tiles

Puzzle inspired by the flipping tile puzzle in Super Mario Bros DS. As frustrating but at least no limited attempts. 

The objective is to light all tiles. Clicking on a tile will change the state of all surrounding tiles.

The flip tile file is a `.sav` file with the following grammar:

```
file_structure: line_number ',' col_number '\n' rows

rows: row '\n' rows
	 | row '\n'
	 | row
	 
row: state ' ' states
   | state

state: '0' | '1'
line_number: <int>
col_number: <int>
```

## Tic tac toe

Just a tic tac toe but with 2 players (+ a server). The catch is that each mark lasts only 3 turns...
