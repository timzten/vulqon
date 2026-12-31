# Diagram layout

A human must be able to follow the process at a glance. These rules are mandatory.

## Grid

- Place elements by their **center** on a grid: columns 250px apart (x = 400 is the main column), rows 140px apart (y = 80, 220, 360, ...).
- `x = centerX - width / 2`, `y = centerY - height / 2`.
- Sizes: Start and End 50×50, Decision 80×80, Task and Process 130×70. Widen a Task (up to 180) rather than letting its label overflow.
- One element per grid cell.

## Flow

- The main path (the normal run, or the loop body) goes straight down the main column.
- Alternative branches go one column to the right and rejoin the main column further down.
- Loop-backs run in a free channel left of all elements; exits to a distant End run in a free channel on the right.
- Nested loops use separate channels, at least 40px apart, with the inner loop closest to the elements.
- Start is at the top, End at the bottom. Several End elements are fine if that avoids a long or crossing line.

## Connections

- Always set the ports in the style: `exitX`, `exitY`, `entryX`, `entryY` (top `0.5,0`, bottom `0.5,1`, left `0,0.5`, right `1,0.5`).
- Downward connections leave at the bottom and enter at the top, without waypoints.
- Every connection that is not a straight line gets explicit waypoints; do not rely on automatic routing.
- Each branch of a Decision leaves from a different side.
- Only connections entering the same element may share their final segment. No other lines overlap.

## Never

- Lines crossing each other.
- Lines passing through or touching an element other than their source and target (keep 30px distance).
- Connections passing over or through any node, including Start, End, Task, Decision and Process elements, except at that connection's source or target ports.
- Any node whose label space is obscured or overlapped by a connection, another element or another label.
- Elements overlapping or touching.
- Labels covering a line junction, an element or another label.

If a crossing seems unavoidable, rearrange the branches, add an End element, or move part of the flow into a sub-process.

## Labels

- Tasks: short verb phrase ("Add term to sum").
- Decisions: short question ("Limit reached?"), at most about 20 characters so it fits; branches labelled "Yes" / "No".
- Keep MVEL in `condition`, not in labels.
- Every node and connection label must remain free-standing and readable: reserve enough empty space around labels for automated or visual label checks.
- A connection label must not lie on a node, another connection, a junction or another label.

## Geometry check

You usually cannot see the rendered diagram, so verify it from the coordinates:

1. List every element's bounding box (left, right, top, bottom).
2. List every connection as line segments: exit port, waypoints, entry port.
3. Check each segment is horizontal or vertical.
4. Check no segment enters the 30px margin of an unrelated element.
5. Check each horizontal segment against each vertical segment for crossings, and parallel segments for overlaps.
6. Check that no connection segment crosses the bounding box of an unrelated node.
7. Check that every node and connection label has at least a 10px clear margin from nodes, connection segments and other labels.

Fix any violation and repeat. When editing an existing diagram, apply these rules to what you add, and move existing elements only as far as needed to avoid violations.
