execute store result score #cur forgeownfate.consts run resource get @s forgeownfate:race/human/v2/resolve
execute if score #cur forgeownfate.consts < @s forgeownfate.resolve_max run resource change @s forgeownfate:race/human/v2/resolve 1
