# Run as a marker just summoned at a player: hands its position to Spawn Animations and removes itself.
data modify storage spawnanimations:temp Pos set from entity @s Pos
kill @s
