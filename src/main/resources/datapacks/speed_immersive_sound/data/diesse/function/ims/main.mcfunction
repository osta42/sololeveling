# Solo Leveling pack override of diesse:ims/main (Immersive Sound 0.2), QC 2026-12-21.
# Only change: the player's height. The original read it with "data get entity @s Pos[1]", which writes out the whole
# player (inventory, every unlocked recipe) every tick for every player. The sounds only compare the height with 30, 56,
# 60 and 65, so the score is set to the band the player stands in, which gives every one of those tests the same answer.
execute as @a[tag=!ims.listening] at @s as @s run function diesse:ims/biome_check
function diesse:ims/sub_check
function diesse:ims/reset_sounds/all
scoreboard players set @a ims.Y 0
scoreboard players set @a[predicate=solo_leveling:speed/y_from_30] ims.Y 30
scoreboard players set @a[predicate=solo_leveling:speed/y_from_57] ims.Y 57
scoreboard players set @a[predicate=solo_leveling:speed/y_from_60] ims.Y 60
scoreboard players set @a[predicate=solo_leveling:speed/y_from_65] ims.Y 65
scoreboard players set @a[predicate=solo_leveling:speed/y_from_66] ims.Y 66
execute store result score &time ims.daytime run time query daytime
