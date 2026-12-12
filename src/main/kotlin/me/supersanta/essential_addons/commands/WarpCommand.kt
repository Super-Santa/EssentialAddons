package me.supersanta.essential_addons.commands

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.SuggestionProvider
import com.mojang.brigadier.suggestion.Suggestions
import me.supersanta.essential_addons.EssentialSettings
import me.supersanta.essential_addons.feature.extensions.PlayerWarpsExtension.Companion.addWarp
import me.supersanta.essential_addons.feature.extensions.PlayerWarpsExtension.Companion.getWarp
import me.supersanta.essential_addons.feature.extensions.PlayerWarpsExtension.Companion.getWarpNames
import me.supersanta.essential_addons.feature.extensions.PlayerWarpsExtension.Companion.removeWrap
import me.supersanta.essential_addons.utils.requires
import net.casual.arcade.commands.CommandTree
import net.casual.arcade.commands.utils.*
import net.casual.arcade.utils.component.lime
import net.casual.arcade.utils.entity.teleportTo
import net.casual.arcade.utils.math.location.locationWithLevel
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.ServerPlayerSuggestionContext
import net.minecraft.commands.arguments.StringArgument
import net.minecraft.commands.suggestions.SuggestionContext
import net.minecraft.commands.suggestions.SuggestionProviders
import net.minecraft.network.chat.Component

object WarpCommand: CommandTree<CommandSourceStack> {
    override fun create(buildContext: CommandBuildContext): LiteralArgumentBuilder<CommandSourceStack> {
        return CommandTree.buildLiteral("warp") {
            requires(EssentialSettings::commandWarp, "command.warp")
            literal("add") {
                argument("name", StringArgument.word()) {
                    executes(::addNewWarp)
                }
            }
            literal("remove") {
                argument("name", StringArgument.word()) {
                    suggests(suggestWarpNames())
                    executes(::removeWarp)
                }
            }
            literal("to") {
                argument("name", StringArgument.word()) {
                    suggests(suggestWarpNames())
                    executes(::teleportToWarp)
                }
            }
        }
    }

    private fun addNewWarp(context: CommandContext<CommandSourceStack>): Int {
        val name = StringArgument.getString(context, "name")
        val player = context.source.playerOrException
        player.addWarp(name, player.locationWithLevel)
        return context.source.success(Component.literal("Successfully set warp $name").lime())
    }

    private fun removeWarp(context: CommandContext<CommandSourceStack>): Int {
        val name = StringArgument.getString(context, "name")
        val player = context.source.playerOrException
        if (player.removeWrap(name)) {
            return context.source.success(Component.literal("Successfully removed warp $name").lime())
        }
        return context.source.fail("No such warp $name")
    }

    private fun teleportToWarp(context: CommandContext<CommandSourceStack>): Int {
        val name = StringArgument.getString(context, "name")
        val player = context.source.playerOrException
        val warp = player.getWarp(name)
            ?: return context.source.fail("No such warp with name $name")
        val location = warp.resolve(context.source.server)
            ?: return context.source.fail("Warp $name is no longer valid!")
        player.teleportTo(location)
        return context.source.success(Component.literal("Successfully warped to $name").lime())
    }

    private fun suggestWarpNames(): SuggestionProvider<CommandSourceStack> {
        return SuggestionProviders.serverOnly { _, context, builder ->
            val source = context.source
            if (source is ServerPlayerSuggestionContext) {
                SuggestionContext.suggest(source.player.getWarpNames(), builder)
            } else {
                Suggestions.empty()
            }
        }
    }
}